package com.eshghi.spring_boot_rest.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eshghi.spring_boot_rest.model.JobEmbedding;
import com.eshghi.spring_boot_rest.model.JobPost;
import com.eshghi.spring_boot_rest.repo.JobEmbeddingRepo;
import com.eshghi.spring_boot_rest.repo.JobRepo;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Indicizzazione e ricerca semantica dei job tramite embedding Ollama.
 * Similarità: cosine similarity in-process (ok per centinaia/migliaia di job).
 */
@Service
public class JobSemanticService {

    private static final Logger log = LoggerFactory.getLogger(JobSemanticService.class);

    private final EmbeddingModel embeddingModel;
    private final JobEmbeddingRepo embeddingRepo;
    private final JobRepo jobRepo;
    /** Non iniettato: in Boot 4 non sempre c'è un bean ObjectMapper globale. */
    private final ObjectMapper objectMapper = new ObjectMapper();

    public JobSemanticService(
            EmbeddingModel embeddingModel,
            JobEmbeddingRepo embeddingRepo,
            JobRepo jobRepo) {
        this.embeddingModel = embeddingModel;
        this.embeddingRepo = embeddingRepo;
        this.jobRepo = jobRepo;
    }

    /** Testo canonico da embeddare per un job. */
    public String buildSourceText(JobPost job) {
        String stack = job.getPostTechStack() == null
                ? ""
                : String.join(", ", job.getPostTechStack());
        return """
                Profilo: %s
                Descrizione: %s
                Esperienza richiesta: %s anni
                Tech stack: %s
                """.formatted(
                nullToEmpty(job.getPostProfile()),
                nullToEmpty(job.getPostDesc()),
                job.getReqExperience() == null ? "?" : job.getReqExperience(),
                stack);
    }

    @Transactional
    public void indexJob(JobPost job) {
        if (job == null || job.getPostId() == null) {
            return;
        }
        try {
            String source = buildSourceText(job);
            float[] vector = embeddingModel.embed(source);
            JobEmbedding row = new JobEmbedding(
                    job.getPostId(),
                    truncate(source, 4000),
                    toJson(vector));
            embeddingRepo.save(row);
            log.debug("Indexed embedding for job {}", job.getPostId());
        } catch (Exception e) {
            // Non bloccare create/update job se Ollama embedding non è pronto
            log.warn("Impossibile indicizzare job {}: {}", job.getPostId(), e.getMessage());
        }
    }

    @Transactional
    public void removeJob(int postId) {
        embeddingRepo.deleteById(postId);
    }

    /**
     * Ricerca semantica: embed della query + topK job per cosine similarity.
     * Se non ci sono embedding, fallback vuoto (il controller può fare keyword).
     */
    @Transactional(readOnly = true)
    public List<JobPost> search(String query, int topK) {
        if (query == null || query.isBlank()) {
            return List.of();
        }
        int k = Math.max(1, Math.min(topK, 50));

        float[] queryVec = embeddingModel.embed(query.trim());
        List<JobEmbedding> all = embeddingRepo.findAll();
        if (all.isEmpty()) {
            log.info("Nessun embedding in DB: esegui POST /jobs/semantic/reindex");
            return List.of();
        }

        record Scored(int postId, double score) {}

        List<Scored> ranked = new ArrayList<>();
        for (JobEmbedding emb : all) {
            try {
                float[] vec = fromJson(emb.getEmbeddingJson());
                double score = cosineSimilarity(queryVec, vec);
                ranked.add(new Scored(emb.getPostId(), score));
            } catch (Exception e) {
                log.warn("Embedding corrotto per job {}: {}", emb.getPostId(), e.getMessage());
            }
        }

        ranked.sort(Comparator.comparingDouble(Scored::score).reversed());

        List<Integer> ids = ranked.stream()
                .limit(k)
                .map(Scored::postId)
                .toList();

        // preserve ranking order
        var byId = jobRepo.findAllById(ids).stream()
                .collect(Collectors.toMap(JobPost::getPostId, j -> j, (a, b) -> a));

        return ids.stream()
                .map(byId::get)
                .filter(Objects::nonNull)
                .toList();
    }

    /** Reindicizza tutti i job (dopo pull del modello embedding o job legacy). */
    @Transactional
    public int reindexAll() {
        List<JobPost> jobs = jobRepo.findAll();
        int ok = 0;
        for (JobPost job : jobs) {
            try {
                String source = buildSourceText(job);
                float[] vector = embeddingModel.embed(source);
                embeddingRepo.save(new JobEmbedding(
                        job.getPostId(),
                        truncate(source, 4000),
                        toJson(vector)));
                ok++;
            } catch (Exception e) {
                log.warn("Reindex fallito per job {}: {}", job.getPostId(), e.getMessage());
            }
        }
        return ok;
    }

    public long embeddingCount() {
        return embeddingRepo.count();
    }

    static double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length == 0 || a.length != b.length) {
            return -1.0;
        }
        double dot = 0, na = 0, nb = 0;
        for (int i = 0; i < a.length; i++) {
            dot += a[i] * b[i];
            na += a[i] * a[i];
            nb += b[i] * b[i];
        }
        if (na == 0 || nb == 0) {
            return -1.0;
        }
        return dot / (Math.sqrt(na) * Math.sqrt(nb));
    }

    private String toJson(float[] vector) throws JsonProcessingException {
        List<Float> list = new ArrayList<>(vector.length);
        for (float v : vector) {
            list.add(v);
        }
        return objectMapper.writeValueAsString(list);
    }

    private float[] fromJson(String json) throws JsonProcessingException {
        List<Float> list = objectMapper.readValue(json, new TypeReference<>() {});
        float[] arr = new float[list.size()];
        for (int i = 0; i < list.size(); i++) {
            arr[i] = list.get(i);
        }
        return arr;
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }

    private static String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max);
    }
}
