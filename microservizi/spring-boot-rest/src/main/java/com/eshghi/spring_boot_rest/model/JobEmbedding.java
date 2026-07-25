package com.eshghi.spring_boot_rest.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Embedding di un {@link JobPost} per ricerca semantica.
 * Il vettore è salvato come JSON (array di float) — non richiede pgvector.
 * Per produzione ad alto volume conviene migrare a PostgreSQL + pgvector.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "job_embedding")
public class JobEmbedding {

    /** Stesso ID del JobPost (1:1). */
    @Id
    private Integer postId;

    /** Testo effettivamente embeddato (debug / reindex). */
    @Column(length = 4000)
    private String sourceText;

    /** Vettore serializzato, es. [0.12,-0.03,...] */
    @Lob
    @Column(nullable = false, columnDefinition = "TEXT")
    private String embeddingJson;
}
