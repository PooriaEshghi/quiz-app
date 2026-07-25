package com.eshghi.spring_boot_rest.controller;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.view.RedirectView;

import com.eshghi.spring_boot_rest.oauth.GoogleOAuthService;

/**
 * Endpoint OAuth Google (manuale).
 *
 * <ul>
 *   <li>{@code GET /oauth/google/start} — redirect browser verso Google</li>
 *   <li>{@code POST /oauth/google/callback} — body {code, state} → {token} JWT app</li>
 * </ul>
 *
 * Il redirect_uri registrato su Google punta al frontend
 * ({@code http://localhost:3000/oauth/callback}), che poi chiama il POST qui.
 */
@RestController
@RequestMapping("/oauth/google")
public class OAuthController {

    private static final Logger log = LoggerFactory.getLogger(OAuthController.class);

    private final GoogleOAuthService googleOAuthService;

    public OAuthController(GoogleOAuthService googleOAuthService) {
        this.googleOAuthService = googleOAuthService;
    }

    /** Avvio flusso: 302 verso la console Google. */
    @GetMapping("/start")
    public RedirectView start() {
        try {
            String url = googleOAuthService.buildAuthorizationUrl();
            return new RedirectView(url);
        } catch (IllegalStateException e) {
            log.error("OAuth start fallito: {}", e.getMessage());
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, e.getMessage());
        }
    }

    /**
     * Completamento: il React callback invia code+state ottenuti dalla query string.
     */
    @PostMapping("/callback")
    public ResponseEntity<?> callback(@RequestBody OAuthCallbackRequest body) {
        try {
            Map<String, String> result = googleOAuthService.loginWithCode(body.code(), body.state());
            return ResponseEntity.ok(result);
        } catch (IllegalArgumentException e) {
            log.warn("OAuth callback rifiutato: {}", e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            log.error("OAuth callback fallito", e);
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                    .body(Map.of("error", "Scambio OAuth fallito: " + e.getMessage()));
        }
    }

    public record OAuthCallbackRequest(String code, String state) {
    }
}
