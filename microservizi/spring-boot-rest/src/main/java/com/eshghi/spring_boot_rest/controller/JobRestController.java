package com.eshghi.spring_boot_rest.controller;

import com.eshghi.spring_boot_rest.model.JobPost;
import com.eshghi.spring_boot_rest.service.JobService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/jobs")
@Tag(name = "Jobs", description = "Gestione degli annunci di lavoro (JobPost)")
public class JobRestController {

    private final JobService jobService;

    public JobRestController(JobService jobService) {
        this.jobService = jobService;
    }

    @Operation(summary = "Elenca tutti gli annunci", description = "Ritorna la lista completa dei JobPost.")
    @GetMapping(produces = "application/json")
    public List<JobPost> getAllJobs(){
         return jobService.getAllJobs();
    }

    @Operation(summary = "Recupera un annuncio per ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Annuncio trovato"),
            @ApiResponse(responseCode = "404", description = "Nessun annuncio con l'ID indicato")
    })
    @GetMapping("/{id}")
    public ResponseEntity<JobPost> getJob(@PathVariable int id){
        JobPost job = jobService.getJob(id);
        return job != null ? ResponseEntity.ok(job) : ResponseEntity.notFound().build();
    }

    @Operation(summary = "Crea un nuovo annuncio", description = "L'ID (postId) è generato dal DB. Indicizza anche l'embedding per search semantica.")
    @PostMapping(path = "/insert", consumes = "application/json", produces = "application/json")
    public JobPost createJobPost(@RequestBody JobPost jobPost) {
        return jobService.addJob(jobPost);
    }

    @Operation(
            summary = "Ricerca semantica annunci",
            description = "Usa embedding Ollama (nomic-embed-text) e cosine similarity. "
                    + "Query in linguaggio naturale, es. \"remoto junior react\". "
                    + "Se non ci sono embedding, eseguire POST /jobs/semantic/reindex.")
    @GetMapping("/semantic")
    public List<JobPost> searchSemantic(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int topK) {
        return jobService.searchSemantic(q, topK);
    }

    @Operation(summary = "Reindicizza embedding di tutti i job", description = "Utile dopo il primo setup o se Ollama non era attivo.")
    @PostMapping("/semantic/reindex")
    public java.util.Map<String, Object> reindexEmbeddings() {
        int indexed = jobService.reindexEmbeddings();
        return java.util.Map.of(
                "indexed", indexed,
                "embeddingCount", jobService.embeddingCount());
    }

    @Operation(summary = "Elimina un annuncio per ID")
    @DeleteMapping("/delete/{id}")
    public String deleteJobPost(@PathVariable int id) {
        boolean deleted = jobService.deleteJob(id);
        if (deleted) {
            return "Job post with ID " + id + " has been deleted.";
        } else {
            return "Job post with ID " + id + " not found.";
        }
    }

    @PutMapping("/update/{id}")
    public JobPost modificaJob(@PathVariable int id,@RequestBody JobPost jobPost){
       return jobService.updateJob(id, jobPost);
    }

    @GetMapping("/keyword/{keyword}")
    public List<JobPost> getJobsByKeyword(@PathVariable String keyword) {
        return jobService.getJobsByKeyword(keyword);
    }
}
