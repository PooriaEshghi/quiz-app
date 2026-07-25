package com.eshghi.spring_boot_rest.oauth;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import com.eshghi.spring_boot_rest.model.AppUser;
import com.eshghi.spring_boot_rest.security.JwtService;
import com.eshghi.spring_boot_rest.service.AppUserService;

/**
 * Flusso OAuth 2.0 Authorization Code (Google) implementato a mano:
 * <ol>
 *   <li>costruisce l'URL di autorizzazione (+ state)</li>
 *   <li>scambia {@code code} con access_token (client_secret solo qui)</li>
 *   <li>chiama userinfo</li>
 *   <li>find-or-create AppUser e emette il JWT dell'app</li>
 * </ol>
 */
@Service
public class GoogleOAuthService {

    private static final Logger log = LoggerFactory.getLogger(GoogleOAuthService.class);
    private static final String PROVIDER = "GOOGLE";

    private final GoogleOAuthProperties props;
    private final OAuthStateStore stateStore;
    private final AppUserService appUserService;
    private final JwtService jwtService;
    private final RestClient restClient;

    public GoogleOAuthService(GoogleOAuthProperties props,
                              OAuthStateStore stateStore,
                              AppUserService appUserService,
                              JwtService jwtService) {
        this.props = props;
        this.stateStore = stateStore;
        this.appUserService = appUserService;
        this.jwtService = jwtService;
        this.restClient = RestClient.create();
    }

    /** URL completo su cui reindirizzare il browser verso Google. */
    public String buildAuthorizationUrl() {
        requireConfigured();
        String state = stateStore.create();
        log.info("OAuth Google start: redirect_uri={}, state={}", props.getRedirectUri(), state);

        return props.getAuthUri()
                + "?client_id=" + enc(props.getClientId())
                + "&redirect_uri=" + enc(props.getRedirectUri())
                + "&response_type=code"
                + "&scope=" + enc(props.getScope())
                + "&state=" + enc(state)
                + "&access_type=online"
                + "&prompt=select_account";
    }

    /**
     * Completa il login: valida state, scambia code, userinfo, JWT app.
     *
     * @return mappa con chiave {@code token} (JWT interno)
     */
    public Map<String, String> loginWithCode(String code, String state) {
        requireConfigured();

        if (!stateStore.consume(state)) {
            log.warn("OAuth state non valido/scaduto/riusato: {}", state);
            throw new IllegalArgumentException(
                    "State OAuth non valido o scaduto (riprova il login da capo; "
                            + "non ricaricare la pagina callback)");
        }
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Code OAuth mancante");
        }

        Map<String, Object> tokenResponse = exchangeCode(code);
        String accessToken = (String) tokenResponse.get("access_token");
        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalStateException("Google non ha restituito access_token: " + tokenResponse);
        }

        Map<String, Object> userInfo = fetchUserInfo(accessToken);
        String sub = stringClaim(userInfo.get("sub"));
        if (sub == null || sub.isBlank()) {
            throw new IllegalStateException("userinfo senza sub: " + userInfo);
        }

        String email = stringClaim(userInfo.get("email"));
        String name = stringClaim(userInfo.get("name"));

        AppUser user = appUserService.findOrCreateOAuthUser(PROVIDER, sub, email, name);
        UserDetails details = appUserService.loadUserByUsername(user.getUsername());
        List<String> roles = details.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        String jwt = jwtService.generateToken(user.getUsername(), roles);
        log.info("OAuth Google OK: username={}, roles={}", user.getUsername(), roles);
        return Map.of("token", jwt);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> exchangeCode(String code) {
        // Body form esplicito: evita problemi di serializzazione MultiValueMap con RestClient.
        String form = "code=" + enc(code)
                + "&client_id=" + enc(props.getClientId())
                + "&client_secret=" + enc(props.getClientSecret())
                + "&redirect_uri=" + enc(props.getRedirectUri())
                + "&grant_type=authorization_code";

        try {
            Map<String, Object> body = restClient.post()
                    .uri(props.getTokenUri())
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .body(form)
                    .retrieve()
                    .body(Map.class);
            if (body == null) {
                throw new IllegalStateException("Risposta token Google vuota");
            }
            return body;
        } catch (RestClientResponseException e) {
            log.error("Scambio code Google fallito: status={} body={}",
                    e.getStatusCode().value(), e.getResponseBodyAsString());
            throw new IllegalStateException(
                    "Google token endpoint: " + e.getStatusCode().value()
                            + " " + e.getResponseBodyAsString(),
                    e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchUserInfo(String accessToken) {
        try {
            Map<String, Object> body = restClient.get()
                    .uri(props.getUserInfoUri())
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .body(Map.class);
            if (body == null) {
                throw new IllegalStateException("userinfo Google vuoto");
            }
            return body;
        } catch (RestClientResponseException e) {
            log.error("userinfo Google fallito: status={} body={}",
                    e.getStatusCode().value(), e.getResponseBodyAsString());
            throw new IllegalStateException(
                    "Google userinfo: " + e.getStatusCode().value()
                            + " " + e.getResponseBodyAsString(),
                    e);
        }
    }

    private void requireConfigured() {
        if (isBlank(props.getClientId()) || isBlank(props.getClientSecret())
                || isBlank(props.getRedirectUri())) {
            throw new IllegalStateException(
                    "OAuth Google non configurato: imposta oauth.google.client-id/secret/redirect-uri "
                            + "(es. profile 'local' o env GOOGLE_CLIENT_SECRET). "
                            + "clientIdSet=" + !isBlank(props.getClientId())
                            + " secretSet=" + !isBlank(props.getClientSecret())
                            + " redirectUri=" + props.getRedirectUri());
        }
    }

    private static String stringClaim(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }

    private static String enc(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
