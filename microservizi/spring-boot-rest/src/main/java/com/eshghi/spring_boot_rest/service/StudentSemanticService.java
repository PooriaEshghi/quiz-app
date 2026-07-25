package com.eshghi.spring_boot_rest.service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eshghi.spring_boot_rest.config.PgVectorConfig;
import com.eshghi.spring_boot_rest.config.StudentVectorProperties;
import com.eshghi.spring_boot_rest.model.Student;
import com.eshghi.spring_boot_rest.model.StudentEmbedding;
import com.eshghi.spring_boot_rest.repo.StudentEmbeddingRepo;
import com.eshghi.spring_boot_rest.repo.StudentRepo;

/**
 * Facade embedding studenti: <strong>pgvector</strong> e/o <strong>Redis Vector</strong>
 * a seconda di {@link StudentVectorProperties#getBackend()}.
 */
@Service
public class StudentSemanticService {

    private static final Logger log = LoggerFactory.getLogger(StudentSemanticService.class);

    private final EmbeddingModel embeddingModel;
    private final StudentEmbeddingRepo embeddingRepo;
    private final StudentRepo studentRepo;
    private final StudentRedisVectorService redisVectorService;
    private final StudentVectorProperties vectorProperties;
    private final StudentSemanticTextSupport textSupport;

    public StudentSemanticService(
            EmbeddingModel embeddingModel,
            StudentEmbeddingRepo embeddingRepo,
            StudentRepo studentRepo,
            StudentRedisVectorService redisVectorService,
            StudentVectorProperties vectorProperties,
            StudentSemanticTextSupport textSupport) {
        this.embeddingModel = embeddingModel;
        this.embeddingRepo = embeddingRepo;
        this.studentRepo = studentRepo;
        this.redisVectorService = redisVectorService;
        this.vectorProperties = vectorProperties;
        this.textSupport = textSupport;
    }

    public String buildSourceText(Student s) {
        return textSupport.buildSourceText(s);
    }

    @Transactional
    public void indexStudent(Student student) {
        if (student == null || student.getRollNo() == null) {
            return;
        }
        if (vectorProperties.usePgVector()) {
            indexOnPgVector(student);
        }
        if (vectorProperties.useRedis()) {
            redisVectorService.indexStudent(student);
        }
    }

    @Transactional
    public void removeStudent(int rollNo) {
        if (vectorProperties.usePgVector()) {
            try {
                embeddingRepo.deleteById(rollNo);
            } catch (Exception e) {
                log.warn("pgvector delete fallito {}: {}", rollNo, e.getMessage());
            }
        }
        if (vectorProperties.useRedis()) {
            redisVectorService.removeStudent(rollNo);
        }
    }

    /**
     * Ricerca semantica.
     * <ul>
     *   <li>{@code redis} / {@code both} → Redis KNN (fallback pgvector se vuoto)</li>
     *   <li>{@code pgvector} → cosine distance PostgreSQL {@code <=>}</li>
     * </ul>
     */
    @Transactional(readOnly = true)
    public List<Student> search(String query, int topK) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        int k = Math.max(1, Math.min(topK, 50));

        if (vectorProperties.searchOnRedis()) {
            List<Student> fromRedis = redisVectorService.search(query, k);
            if (!fromRedis.isEmpty()) {
                return fromRedis;
            }
            if (vectorProperties.usePgVector()) {
                log.info("Redis senza risultati: fallback pgvector");
                return searchOnPgVector(query, k);
            }
            log.info("Nessun risultato Redis. Esegui POST /students/semantic/reindex (Redis Stack avviato?)");
            return List.of();
        }

        return searchOnPgVector(query, k);
    }

    @Transactional
    public int reindexAll() {
        List<Student> students = studentRepo.findAll();
        int ok = 0;

        if (vectorProperties.usePgVector()) {
            for (Student student : students) {
                try {
                    indexOnPgVector(student);
                    ok++;
                } catch (Exception e) {
                    log.warn("pgvector reindex fallito {}: {}", student.getRollNo(), e.getMessage());
                }
            }
        }

        if (vectorProperties.useRedis()) {
            int redisOk = redisVectorService.reindexAll(students);
            if (!vectorProperties.usePgVector()) {
                ok = redisOk;
            }
            log.info("Redis reindex: {} / {}", redisOk, students.size());
        }

        return ok;
    }

    public long embeddingCount() {
        if (vectorProperties.usePgVector()) {
            return embeddingRepo.count();
        }
        // Redis non espone un count semplice via VectorStore: usiamo il n. studenti
        return studentRepo.count();
    }

    public String activeBackend() {
        return vectorProperties.getBackend().name().toLowerCase();
    }

    // --- pgvector ---

    private void indexOnPgVector(Student student) {
        try {
            String source = textSupport.buildSourceText(student);
            float[] vector = embeddingModel.embed(source);
            validateDimensions(vector, student.getRollNo());
            StudentEmbedding row = new StudentEmbedding(
                    student.getRollNo(),
                    textSupport.truncate(source, 4000),
                    vector);
            embeddingRepo.save(row);
            log.debug("Indexed student {} on pgvector (dim={})", student.getRollNo(), vector.length);
        } catch (Exception e) {
            log.warn("Impossibile indicizzare student {} su pgvector: {}", student.getRollNo(), e.getMessage());
        }
    }

    private List<Student> searchOnPgVector(String query, int k) {
        if (embeddingRepo.count() == 0) {
            log.info("Nessun embedding pgvector: esegui POST /students/semantic/reindex");
            return List.of();
        }

        float[] queryVec = embeddingModel.embed(query.trim());
        String literal = toPgVectorLiteral(queryVec);

        List<Integer> ids = embeddingRepo.findNearestRollNos(literal, k);
        if (ids.isEmpty()) {
            return List.of();
        }

        var byId = studentRepo.findAllById(ids).stream()
                .collect(Collectors.toMap(Student::getRollNo, s -> s, (a, b) -> a));

        return ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
    }

    static String toPgVectorLiteral(float[] vector) {
        StringBuilder sb = new StringBuilder(vector.length * 8);
        sb.append('[');
        for (int i = 0; i < vector.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(vector[i]);
        }
        sb.append(']');
        return sb.toString();
    }

    private static void validateDimensions(float[] vector, Integer rollNo) {
        if (vector == null || vector.length != PgVectorConfig.NOMIC_EMBED_DIMENSIONS) {
            throw new IllegalStateException(
                    "Embedding dim=" + (vector == null ? null : vector.length)
                            + " ma atteso " + PgVectorConfig.NOMIC_EMBED_DIMENSIONS
                            + " (nomic-embed-text) per student " + rollNo);
        }
    }
}
