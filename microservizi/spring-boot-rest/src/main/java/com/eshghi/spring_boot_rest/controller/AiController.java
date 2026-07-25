package com.eshghi.spring_boot_rest.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.eshghi.spring_boot_rest.model.Student;
import com.eshghi.spring_boot_rest.service.AiService;
import com.eshghi.spring_boot_rest.service.StudentService;

@RestController
@RequestMapping("/ai")
public class AiController {

    private final AiService aiService;
    private final StudentService studentService;

    public AiController(AiService aiService, StudentService studentService) {
        this.studentService = studentService;
        this.aiService = aiService;
    }

    public record JobDescribeRequest(String profile, String techStack, int years) {}

     @PostMapping("/jobs/describe")
    public Map<String, String> describe(@RequestBody JobDescribeRequest req) {
        String text = aiService.generateJobDescription(
                req.profile(), req.techStack(), req.years());
        return Map.of("description", text);
    }

    @GetMapping("/jobs/{id}/summary")
    public ResponseEntity<Map<String, String>> summary(@PathVariable int id) {
        String s = aiService.summarizeJob(id);
        if (s == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(Map.of("summary", s));
    }

    @GetMapping("/semantic")
public List<Student> semanticSearch(
        @RequestParam String q,
        @RequestParam(defaultValue = "10") int topK) {
    return studentService.semanticSearch(q, topK);
}

@PostMapping("/semantic/reindex")
public Map<String, Object> reindex() {
    int indexed = studentService.reindexEmbeddings();
    return Map.of("indexed", indexed, "embeddingCount", studentService.embeddingCount());
}
}
