package com.eshghi.spring_boot_rest.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.eshghi.spring_boot_rest.model.Student;
import com.eshghi.spring_boot_rest.repo.StudentRepo;

@Service
public class StudentService {

    private final StudentRepo studentRepo;
    private final StudentSemanticService semanticService;

    public StudentService(StudentRepo studentRepo, StudentSemanticService semanticService) {
        this.studentRepo = studentRepo;
        this.semanticService = semanticService;
    }

    public Student createStudentRepo(Student student) {
        Student saved = studentRepo.save(student);
        semanticService.indexStudent(saved);
        return saved;
    }

    public Page<Student> getAllStudents(int page, int size) {
        return studentRepo.findAll(PageRequest.of(page, size));
    }

    public Optional<Student> getStudent(int rollNo) {
        return studentRepo.findById(rollNo);
    }

    /** Dati grezzi per grafico marks (tutti gli studenti). */
    public List<Map<String, Object>> marksForChart() {
        return studentRepo.findAll().stream()
                .map(s -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("rollNo", s.getRollNo());
                    row.put("name", s.getName());
                    row.put("marks", s.getMarks());
                    return row;
                })
                .toList();
    }

    public Student patchStudent(int rollNo, Student changes) {
        Student existing = studentRepo.findById(rollNo).orElse(null);
        if (existing == null) {
            return null;
        }
        if (changes.getName() != null) {
            existing.setName(changes.getName());
        }
        if (changes.getMarks() >= 0) {
            existing.setMarks(changes.getMarks());
        }
        // bio: aggiorna se presente nel body (anche stringa vuota per azzerare)
        if (changes.getBio() != null) {
            existing.setBio(changes.getBio());
        }
        Student saved = studentRepo.save(existing);
        semanticService.indexStudent(saved);
        return saved;
    }

    public Student FindByname(String name) {
        return studentRepo.FindByName(name);
    }

    public String deleteStudent(int rollNo) {
        if (studentRepo.existsById(rollNo)) {
            semanticService.removeStudent(rollNo);
            studentRepo.deleteById(rollNo);
            return "Student deleted successfully";
        }
        return "Student not found";
    }

    public List<Student> semanticSearch(String query, int topK) {
        return semanticService.search(query, topK);
    }

    public int reindexEmbeddings() {
        return semanticService.reindexAll();
    }

    public long embeddingCount() {
        return semanticService.embeddingCount();
    }

    public String vectorBackend() {
        return semanticService.activeBackend();
    }
}
