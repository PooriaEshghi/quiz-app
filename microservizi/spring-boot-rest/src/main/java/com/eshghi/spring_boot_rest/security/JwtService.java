package com.eshghi.spring_boot_rest.security;

import java.util.List;

import javax.crypto.SecretKey;

import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

@Service
public class JwtService {

    private final SecretKey key;          // la chiave HMAC costruita dal segreto
    private final long expirationMs;

    // Spring inietta i valori dal application.yaml.
    public JwtService(@Value("${jwt.secret}") String secret,
                      @Value("${jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expirationMs = expirationMs;
    }

    /** Crea un token firmato per l'utente + i suoi ruoli. */
    public String generateToken(String username, List<String> roles) {
        return Jwts.builder()
               .subject(username)
               .claim("roles", roles)
               .issuedAt(new Date())
               .expiration(new Date(System.currentTimeMillis() + expirationMs))
               .signWith(key)
               .compact();
    }

    /** Estrae lo username (subject) dal token. Lancia JwtException se invalido. */
    public String extractUsername(String token) {
        return parseClaims(token).getSubject();
    }

    /** Estrae i ruoli dal claim "roles". */
    @SuppressWarnings("unchecked")
    public List<String> extractRoles(String token) {
        return parseClaims(token).get("roles", List.class);
        
    }

    /** true se firma valida e non scaduto; false altrimenti. */
    public boolean isTokenValid(String token) {
         try {
            parseClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            return false;
        }
    }

    /** Helper privato: verifica la firma e ritorna i Claims. */
    private Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}