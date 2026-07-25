package com.eshghi.spring_boot_rest.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.eshghi.spring_boot_rest.service.StudentSpeechParseService.StudentDraft;
import com.eshghi.spring_boot_rest.service.StudentSpeechService;

/**
 * Speech-to-Text locale (Whisper Docker) + parse studente (Ollama).
 * Nessuna OpenAI API key.
 */
@RestController
@RequestMapping("/ai/speech")
public class SpeechController {

    private final StudentSpeechService speechService;

    public SpeechController(StudentSpeechService speechService) {
        this.speechService = speechService;
    }

    public record ParseRequest(String text) {}

    /**
     * Solo trascrizione audio → testo.
     * multipart field: {@code file}
     */
    @PostMapping(value = "/transcribe", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> transcribe(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", required = false) String language) {
        try {
            String text = speechService.transcribeOnly(file, language);
            return ResponseEntity.ok(Map.of("text", text));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(503).body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Solo parse testo → bozza { name, marks, bio, transcript }.
     */
    @PostMapping(value = "/parse-student", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> parseStudent(@RequestBody ParseRequest req) {
        try {
            if (req == null || req.text() == null || req.text().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Campo text obbligatorio"));
            }
            return ResponseEntity.ok(toMap(speechService.parseOnly(req.text())));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Pipeline completa: audio → Whisper → Ollama parse → draft (NON crea ancora lo studente).
     * Il frontend mostra i campi, l'utente conferma con POST /students/create.
     */
    @PostMapping(value = "/from-audio", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> fromAudio(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "language", required = false) String language) {
        try {
            StudentDraft draft = speechService.fromAudio(file, language);
            return ResponseEntity.ok(toMap(draft));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (IllegalStateException e) {
            return ResponseEntity.status(503).body(Map.of("error", e.getMessage()));
        }
    }

    private static Map<String, Object> toMap(StudentDraft d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("name", d.name());
        m.put("marks", d.marks());
        m.put("bio", d.bio());
        m.put("transcript", d.transcript());
        return m;
    }
}
