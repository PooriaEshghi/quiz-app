package com.eshghi.spring_boot_rest.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.eshghi.spring_boot_rest.model.Student;
import com.eshghi.spring_boot_rest.service.StudentService;

@RestController
@RequestMapping("/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @PostMapping("/create")
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        // rollNo non arriva dal client: lo genera il DB (@GeneratedValue IDENTITY)
        Student created = studentService.createStudentRepo(student);
        return ResponseEntity.status(org.springframework.http.HttpStatus.CREATED).body(created);
    }

    @GetMapping("/all")
    public Page<Student> getAllStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        return studentService.getAllStudents(page, size);
    }

    /** Dati per grafico marks in UI: [{ rollNo, name, marks }, ...] */
    @GetMapping("/chart")
    public List<Map<String, Object>> marksForChart() {
        return studentService.marksForChart();
    }

    /**
     * Ricerca semantica (embedding Ollama + cosine).
     * Esempio: ?q=studenti eccellenti&topK=10
     * Se non ci sono embedding: POST /students/semantic/reindex
     */
    @GetMapping("/semantic")
    public List<Student> searchSemantic(
            @RequestParam String q,
            @RequestParam(defaultValue = "10") int topK) {
        return studentService.semanticSearch(q, topK);
    }

    @PostMapping("/semantic/reindex")
    public Map<String, Object> reindexEmbeddings() {
        int indexed = studentService.reindexEmbeddings();
        return Map.of(
                "indexed", indexed,
                "embeddingCount", studentService.embeddingCount(),
                "backend", studentService.vectorBackend());
    }

    @GetMapping("/{rollNo}")
    public ResponseEntity<Student> getStudent(@PathVariable int rollNo) {
        Optional<Student> studentOpt = studentService.getStudent(rollNo);
        if (!studentOpt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(studentOpt.get());
    }

    @PatchMapping("/{rollNo}")
    public ResponseEntity<Student> patchStudent(@PathVariable int rollNo, @RequestBody Student changes) {
        Student updated = studentService.patchStudent(rollNo, changes);
        if (updated == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<Student> getStudentByName(@PathVariable String name) {
        Student student = studentService.FindByname(name);
        if (student == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(student);
    }

    @DeleteMapping("/{rollNo}")
    public ResponseEntity<String> deleteStudent(@PathVariable int rollNo) {
        String result = studentService.deleteStudent(rollNo);
        if (result.equals("Student deleted successfully")) {
            return ResponseEntity.ok(result);
        } else {
            return ResponseEntity.status(org.springframework.http.HttpStatus.NOT_FOUND).body(result);
        }
    }
}
