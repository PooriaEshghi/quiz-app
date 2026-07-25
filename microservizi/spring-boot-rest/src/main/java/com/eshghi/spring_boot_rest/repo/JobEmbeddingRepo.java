package com.eshghi.spring_boot_rest.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eshghi.spring_boot_rest.model.JobEmbedding;

public interface JobEmbeddingRepo extends JpaRepository<JobEmbedding, Integer> {
}
