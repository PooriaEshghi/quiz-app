package com.eshghi.spring_boot_rest.oauth;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

/**
 * Store in-memory per il parametro OAuth {@code state} (anti-CSRF).
 * <p>
 * Didattico / single-instance: in produzione useresti Redis o un cookie firmato.
 * Ogni state scade dopo {@link #TTL_SECONDS} e può essere consumato una sola volta.
 */
@Component
public class OAuthStateStore {

    private static final long TTL_SECONDS = 300; // 5 minuti

    private final Map<String, Instant> states = new ConcurrentHashMap<>();

    /** Genera e memorizza un nuovo state. */
    public String create() {
        purgeExpired();
        String state = UUID.randomUUID().toString();
        states.put(state, Instant.now().plusSeconds(TTL_SECONDS));
        return state;
    }

    /**
     * Valida e consuma lo state (one-time). Ritorna true solo se valido e non scaduto.
     */
    public boolean consume(String state) {
        if (state == null || state.isBlank()) {
            return false;
        }
        Instant expiry = states.remove(state);
        return expiry != null && Instant.now().isBefore(expiry);
    }

    private void purgeExpired() {
        Instant now = Instant.now();
        states.entrySet().removeIf(e -> now.isAfter(e.getValue()));
    }
}
