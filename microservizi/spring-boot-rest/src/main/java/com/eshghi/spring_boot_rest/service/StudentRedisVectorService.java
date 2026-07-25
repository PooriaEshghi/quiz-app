package com.eshghi.spring_boot_rest.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

import com.eshghi.spring_boot_rest.model.Student;
import com.eshghi.spring_boot_rest.repo.StudentRepo;

/**
 * Indicizzazione / ricerca semantica studenti su <strong>Redis Stack</strong>
 * tramite Spring AI {@link VectorStore} (HNSW + COSINE).
 *
 * <p>Chiave documento = {@code rollNo}; content = testo embeddato (nome/marks/bio).
 */
@Service
public class StudentRedisVectorService {

    private static final Logger log = LoggerFactory.getLogger(StudentRedisVectorService.class);

    public static final String META_ROLL_NO = "rollNo";
    public static final String META_NAME = "name";
    public static final String META_MARKS = "marks";

    private final ObjectProvider<VectorStore> vectorStoreProvider;
    private final StudentRepo studentRepo;
    private final StudentSemanticTextSupport textSupport;

    public StudentRedisVectorService(
            ObjectProvider<VectorStore> vectorStoreProvider,
            StudentRepo studentRepo,
            StudentSemanticTextSupport textSupport) {
        this.vectorStoreProvider = vectorStoreProvider;
        this.studentRepo = studentRepo;
        this.textSupport = textSupport;
    }

    public Optional<VectorStore> vectorStore() {
        return Optional.ofNullable(vectorStoreProvider.getIfAvailable());
    }

    public boolean isAvailable() {
        return vectorStore().isPresent();
    }

    public void indexStudent(Student student) {
        if (student == null || student.getRollNo() == null) {
            return;
        }
        VectorStore store = vectorStore().orElse(null);
        if (store == null) {
            log.debug("Redis VectorStore non disponibile: skip index student {}", student.getRollNo());
            return;
        }
        try {
            String source = textSupport.buildSourceText(student);
            String id = String.valueOf(student.getRollNo());
            // delete-then-add = upsert (RedisVectorStore non ha update atomico standard)
            try {
                store.delete(List.of(id));
            } catch (Exception ignored) {
                // ok se non esisteva
            }
            Map<String, Object> meta = new HashMap<>();
            meta.put(META_ROLL_NO, student.getRollNo());
            meta.put(META_NAME, student.getName() == null ? "" : student.getName());
            meta.put(META_MARKS, student.getMarks());

            Document doc = new Document(id, source, meta);
            store.add(List.of(doc));
            log.debug("Indexed student {} on Redis VectorStore", student.getRollNo());
        } catch (Exception e) {
            log.warn("Redis index fallito per student {}: {}", student.getRollNo(), e.getMessage());
        }
    }

    public void removeStudent(int rollNo) {
        VectorStore store = vectorStore().orElse(null);
        if (store == null) {
            return;
        }
        try {
            store.delete(List.of(String.valueOf(rollNo)));
        } catch (Exception e) {
            log.warn("Redis delete fallito per student {}: {}", rollNo, e.getMessage());
        }
    }

    public List<Student> search(String query, int topK) {
        VectorStore store = vectorStore().orElse(null);
        if (store == null || query == null || query.isBlank()) {
            return List.of();
        }
        int k = Math.max(1, Math.min(topK, 50));
        try {
            List<Document> hits = store.similaritySearch(
                    SearchRequest.builder().query(query.trim()).topK(k).build());
            if (hits == null || hits.isEmpty()) {
                return List.of();
            }

            List<Integer> ids = hits.stream()
                    .map(this::rollNoFromDoc)
                    .filter(Objects::nonNull)
                    .toList();

            var byId = studentRepo.findAllById(ids).stream()
                    .collect(Collectors.toMap(Student::getRollNo, s -> s, (a, b) -> a));

            return ids.stream()
                    .map(byId::get)
                    .filter(Objects::nonNull)
                    .toList();
        } catch (Exception e) {
            log.warn("Redis semantic search fallita: {}", e.getMessage());
            return List.of();
        }
    }

    public int reindexAll(List<Student> students) {
        int ok = 0;
        for (Student s : students) {
            try {
                indexStudent(s);
                if (s.getRollNo() != null) {
                    ok++;
                }
            } catch (Exception e) {
                log.warn("Redis reindex fallito per {}: {}", s.getRollNo(), e.getMessage());
            }
        }
        return ok;
    }

    private Integer rollNoFromDoc(Document doc) {
        if (doc == null) {
            return null;
        }
        Object meta = doc.getMetadata() != null ? doc.getMetadata().get(META_ROLL_NO) : null;
        if (meta instanceof Number n) {
            return n.intValue();
        }
        if (meta != null) {
            try {
                return Integer.parseInt(meta.toString());
            } catch (NumberFormatException ignored) {
                // fall through
            }
        }
        try {
            return Integer.parseInt(doc.getId());
        } catch (Exception e) {
            return null;
        }
    }
}
