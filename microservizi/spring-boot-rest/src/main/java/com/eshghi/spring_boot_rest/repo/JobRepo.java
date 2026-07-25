package com.eshghi.spring_boot_rest.repo;


import com.eshghi.spring_boot_rest.model.JobPost;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;


public interface JobRepo extends JpaRepository<JobPost, Integer> {

    // due condizioni (profilo OR descrizione) -> due parametri; IgnoreCase = ricerca case-insensitive
    List<JobPost> findByPostProfileContainingIgnoreCaseOrPostDescContainingIgnoreCase(String postProfile, String postDesc);

}
