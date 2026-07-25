package com.eshghi.spring_boot_rest.service;

import org.springframework.stereotype.Component;

import com.eshghi.spring_boot_rest.model.Student;

/** Testo canonico da embeddare (condiviso tra pgvector e Redis). */
@Component
public class StudentSemanticTextSupport {

    public String buildSourceText(Student s) {
        return """
                Nome studente: %s
                Voto (marks): %d
                Livello: %s
                Bio: %s
                """.formatted(
                nullToEmpty(s.getName()),
                s.getMarks(),
                levelFromMarks(s.getMarks()),
                nullToEmpty(s.getBio()));
    }

    public String levelFromMarks(int m) {
        if (m >= 90) {
            return "eccellente";
        }
        if (m >= 70) {
            return "buono";
        }
        if (m >= 50) {
            return "sufficiente";
        }
        return "insufficiente";
    }

    public String truncate(String s, int max) {
        if (s == null) {
            return "";
        }
        return s.length() <= max ? s : s.substring(0, max);
    }

    private static String nullToEmpty(String s) {
        return s == null ? "" : s;
    }
}
