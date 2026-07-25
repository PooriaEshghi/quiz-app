package com.eshghi.spring_boot_rest.service;

import com.eshghi.spring_boot_rest.model.JobPost;
import com.eshghi.spring_boot_rest.repo.JobRepo;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    private final JobRepo repo;
    private final JobSemanticService semanticService;

    public JobService(JobRepo repo, JobSemanticService semanticService) {
        this.repo = repo;
        this.semanticService = semanticService;
    }

    /** Salva e indicizza embedding (best-effort). */
    public JobPost addJob(JobPost jobPost) {
        JobPost saved = repo.save(jobPost);
        semanticService.indexJob(saved);
        return saved;
    }

    public List<JobPost> getAllJobs() {
        return repo.findAll();
    }

    public JobPost getJob(int id) {
        return repo.findById(id).orElse(null);
    }

    public boolean deleteJob(int id) {
        if (repo.existsById(id)) {
            repo.deleteById(id);
            semanticService.removeJob(id);
            return true;
        }
        return false;
    }

    public JobPost updateJob(int id, JobPost jobUpdated) {
        JobPost existingJob = repo.findById(id).orElse(null);
        if (existingJob == null) {
            return null;
        }
        BeanUtils.copyProperties(jobUpdated, existingJob, "postId");
        JobPost saved = repo.save(existingJob);
        semanticService.indexJob(saved);
        return saved;
    }

    public List<JobPost> getJobsByKeyword(String keyword) {
        return repo.findByPostProfileContainingIgnoreCaseOrPostDescContainingIgnoreCase(keyword, keyword);
    }

    /** Ricerca semantica (embedding + cosine). */
    public List<JobPost> searchSemantic(String query, int topK) {
        return semanticService.search(query, topK);
    }

    public int reindexEmbeddings() {
        return semanticService.reindexAll();
    }

    public long embeddingCount() {
        return semanticService.embeddingCount();
    }
}
