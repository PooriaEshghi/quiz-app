package com.eshghi.spring_boot_rest.controller;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

import com.eshghi.spring_boot_rest.model.AppUser;
import com.eshghi.spring_boot_rest.security.JwtService;
import com.eshghi.spring_boot_rest.service.AppUserService;

/**
 * Controller di autenticazione.
 *
 * <p>ATTENZIONE al concetto: con HTTP Basic NON c'è un endpoint che "fa il
 * login" e restituisce un token (quello è il modello JWT). Qui le credenziali
 * viaggiano in ogni richiesta e Spring Security le valida PRIMA che la
 * richiesta arrivi a questo metodo.
 *
 * <p>Quindi /whoami serve solo a due cose:
 * <ol>
 *   <li>far verificare al frontend che le credenziali sono valide
 *       (se sono sbagliate, Spring risponde 401 e questo metodo NON parte);</li>
 *   <li>dire al frontend CHI è l'utente loggato e con quali ruoli,
 *       così l'UI può mostrare/nascondere pulsanti (es. il DELETE solo ADMIN).</li>
 * </ol>
 *
 * <p>Non serve toccare SecurityConfig: /whoami ricade già sotto
 * {@code anyRequest().authenticated()}, quindi è protetto di default.
 */
@RestController
public class AuthController {

    private final AppUserService appUserService;
    private final JwtService jwtService;

    public AuthController(AppUserService appUserService, JwtService jwtService) {
        this.appUserService = appUserService;
        this.jwtService = jwtService;
    }

    /**
     * Ritorna l'utente autenticato. Spring inietta l'oggetto {@link Authentication}
     * (già popolato dal filtro di sicurezza) come parametro del metodo.
     *
     * @param authentication l'identità dell'utente corrente, mai null qui
     *                       perché l'endpoint è protetto
     * @return { "username": "...", "roles": ["ROLE_USER", ...] }
     */
    @GetMapping("/whoami")
    public Map<String, Object> whoami(Authentication authentication) {
        // authentication.getName() -> lo username con cui si è autenticato
        String username = authentication.getName();

        // Le "authorities" sono i ruoli/permessi (es. ROLE_USER, ROLE_ADMIN).
        List<String> roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        return Map.of(
                "username", username,
                "roles", roles
        );
    }

    @PostMapping("/signup")
    public AppUser signup(@RequestBody AppUser user) {
        return appUserService.createUser(user);
    }

    @PostMapping("/login")
    public Map<String, String> login(@RequestBody LoginRequest request) {

        Authentication auth = appUserService.authenticate(request.username(), request.password());

        String username = auth.getName();
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .toList();

        String token = jwtService.generateToken(username, roles);

        return Map.of("token", token);
    }


}
