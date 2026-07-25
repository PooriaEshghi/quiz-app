package com.eshghi.spring_boot_rest.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.eshghi.spring_boot_rest.security.JwtAuthenticationFilter;

/**
 * Configurazione di Spring Security — autenticazione HTTP Basic con utenti
 * in-memory. Punto di partenza didattico: password cifrate con BCrypt, regole
 * di autorizzazione per metodo HTTP e ruolo.
 *
 * <p>
 * @EnableWebSecurity attiva la web security e permette di personalizzarla
 * definendo i bean qui sotto (invece di usare i default di Spring Boot, che
 * proteggono tutto con un utente "user" e password random nei log).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * BEAN 1 — La "SecurityFilterChain": la catena di filtri che intercetta
     * OGNI richiesta HTTP prima che arrivi ai controller. Qui si decide:
     * cosa è pubblico, cosa richiede login, e come si fa il login.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtAuthenticationFilter jwtFilter) throws Exception {
        http
                // CORS: riusa la configurazione di CorsConfig (WebMvcConfigurer).
                // Senza questa riga, Security bloccherebbe le richieste dal frontend.
                .cors(Customizer.withDefaults())

                // CSRF: si disabilita per una REST API stateless con HTTP Basic.
                // La protezione CSRF serve alle app con sessioni+cookie e form HTML;
                // qui il client manda le credenziali ad ogni richiesta, quindi non
                // c'è il rischio che un sito terzo "riusi" un cookie di sessione.
                .csrf(csrf -> csrf.disable())

                // Niente sessioni HTTP: ogni richiesta si autentica da sola col token.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // REGOLE DI AUTORIZZAZIONE — valutate DALL'ALTO IN BASSO:
                // la prima che matcha vince, quindi le più specifiche vanno prima.
                .authorizeHttpRequests(auth -> auth
                        // 1) Preflight CORS del browser: sempre permesso.
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // 2) Swagger UI e OpenAPI JSON: pubblici (comodo in sviluppo).
                        .requestMatchers(
                                "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**")
                        .permitAll()

                        // 3) Demo SOAP: pubblica. IMPORTANTE: /ws/** deve restare aperto
                        // perché il client SOAP chiama il finto server sulla STESSA
                        // app senza credenziali (self-call). Proteggerlo romperebbe
                        // la demo con un 401.
                        .requestMatchers("/ws/**", "/soap-test/**").permitAll()

                        // 4) Letture (GET) su jobs e students: pubbliche (include /students/semantic e /chart).
                        .requestMatchers(HttpMethod.GET, "/jobs/**", "/students/**", "/ai/**").permitAll()

                        // 4.1) Registrazione (POST /signup): pubblica.
                        // POST /ai/** e reindex embedding aperti in dev (in prod autenticare).
                        .requestMatchers(HttpMethod.POST, "/signup", "/login", "/ai/**",
                                "/jobs/semantic/reindex", "/students/semantic/reindex")
                        .permitAll()

                        // 4.2) OAuth Google (start + callback code exchange): pubblici.
                        .requestMatchers("/oauth/**").permitAll()

                        // 5) Cancellazioni (DELETE): solo ADMIN.
                        // ATTENZIONE: hasRole("ADMIN") cerca l'authority ROLE_ADMIN.
                        // I ruoli sono CASE-SENSITIVE: "admin" qui darebbe ROLE_admin
                        // e non combacerebbe con ROLE_ADMIN → 403.
                        .requestMatchers(HttpMethod.DELETE, "/**").hasRole("ADMIN")

                        // 6) Ogni altra richiesta (POST, PUT, PATCH, ...): autenticata.
                        .anyRequest().authenticated()

                )

                // Meccanismo di login: HTTP Basic (utente:password in ogni richiesta).
                .httpBasic(Customizer.withDefaults())
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    /**
     * BEAN 3 — L'encoder delle password. BCrypt è lo standard consigliato
     * (lento e con salt integrato) contro OWASP #2. Serve sia per cifrare le
     * password degli utenti sopra, sia a Spring per confrontarle al login.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
