package com.eshghi.spring_boot_rest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Dove memorizzare/cercare gli embedding studenti.
 *
 * <ul>
 *   <li>{@code pgvector} — solo PostgreSQL (default, non richiede Redis)</li>
 *   <li>{@code redis} — solo Redis Stack (RediSearch vector KNN)</li>
 *   <li>{@code both} — dual-write; search preferisce Redis con fallback pgvector</li>
 * </ul>
 */
@ConfigurationProperties(prefix = "app.student-vector")
public class StudentVectorProperties {

    public enum Backend {
        PGVECTOR,
        REDIS,
        BOTH
    }

    /** Backend attivo. Default: pgvector. */
    private Backend backend = Backend.PGVECTOR;

    public Backend getBackend() {
        return backend;
    }

    public void setBackend(Backend backend) {
        this.backend = backend == null ? Backend.PGVECTOR : backend;
    }

    public boolean usePgVector() {
        return backend == Backend.PGVECTOR || backend == Backend.BOTH;
    }

    public boolean useRedis() {
        return backend == Backend.REDIS || backend == Backend.BOTH;
    }

    /** Search: Redis se abilitato, altrimenti pgvector. */
    public boolean searchOnRedis() {
        return useRedis();
    }
}
