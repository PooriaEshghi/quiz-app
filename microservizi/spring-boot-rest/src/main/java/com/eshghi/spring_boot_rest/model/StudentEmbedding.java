package com.eshghi.spring_boot_rest.model;

import org.hibernate.annotations.Array;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.eshghi.spring_boot_rest.config.PgVectorConfig;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Embedding di uno {@link Student} memorizzato come colonna PostgreSQL
 * {@code vector(768)} (estensione pgvector), non come JSON TEXT.
 *
 * <p>Dimensioni: modello Ollama {@code nomic-embed-text} → 768.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "student_embedding")
public class StudentEmbedding {

    /** Stesso ID dello Student (1:1). */
    @Id
    private Integer rollNo;

    /** Testo effettivamente embeddato (debug / reindex). */
    @Column(length = 4000)
    private String sourceText;

    /**
     * Vettore denso in pgvector.
     * Hibernate-vector mappa {@code float[]} ↔ {@code vector(N)}.
     */
    @JdbcTypeCode(SqlTypes.VECTOR)
    @Array(length = PgVectorConfig.NOMIC_EMBED_DIMENSIONS)
    @Column(name = "embedding", nullable = false, columnDefinition = "vector(768)")
    private float[] embedding;
}
