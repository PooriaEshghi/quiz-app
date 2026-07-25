package com.eshghi.spring_boot_rest.config;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Map;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.hibernate.autoconfigure.HibernatePropertiesCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Abilita l'estensione PostgreSQL {@code vector} (pgvector) <strong>prima</strong>
 * che Hibernate esegua lo schema export, altrimenti {@code vector(768)} fallisce.
 *
 * <p>Requisito: PostgreSQL con estensione pgvector installata
 * (immagine Docker {@code pgvector/pgvector:pg16}, oppure installazione manuale).
 */
@Configuration
public class PgVectorConfig {

    private static final Logger log = LoggerFactory.getLogger(PgVectorConfig.class);

    /** Dimensioni del modello Ollama {@code nomic-embed-text}. */
    public static final int NOMIC_EMBED_DIMENSIONS = 768;

    @Bean
    public HibernatePropertiesCustomizer pgvectorExtensionInstaller(DataSource dataSource) {
        return (Map<String, Object> hibernateProperties) -> {
            try (Connection connection = dataSource.getConnection();
                    Statement statement = connection.createStatement()) {
                statement.execute("CREATE EXTENSION IF NOT EXISTS vector");
                // Schema legacy: embedding salvato come JSON TEXT → ricrea tabella pgvector
                statement.execute("""
                        DO $$
                        BEGIN
                          IF EXISTS (
                            SELECT 1 FROM information_schema.columns
                            WHERE table_schema = 'public'
                              AND table_name = 'student_embedding'
                              AND column_name = 'embedding_json'
                          ) THEN
                            DROP TABLE student_embedding;
                          END IF;
                        END $$;
                        """);
                log.info("pgvector: estensione vector pronta (dim embedding={})", NOMIC_EMBED_DIMENSIONS);
            } catch (SQLException e) {
                throw new IllegalStateException(
                        "Impossibile abilitare pgvector. Usa PostgreSQL con estensione vector "
                                + "(es. docker run -p 5433:5432 -e POSTGRES_PASSWORD=pooria84 "
                                + "-e POSTGRES_DB=hibproject pgvector/pgvector:pg16). "
                                + "Dettaglio: " + e.getMessage(),
                        e);
            }
        };
    }
}
