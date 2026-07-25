package com.eshghi.spring_boot_rest.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.eshghi.spring_boot_rest.service.StudentSpeechParseService.StudentDraft;

/**
 * Orchestrazione: audio → Whisper STT → parse Ollama → bozza studente.
 */
@Service
public class StudentSpeechService {

    private final SpeechTranscriptionService transcriptionService;
    private final StudentSpeechParseService parseService;

    public StudentSpeechService(
            SpeechTranscriptionService transcriptionService,
            StudentSpeechParseService parseService) {
        this.transcriptionService = transcriptionService;
        this.parseService = parseService;
    }

    public StudentDraft fromAudio(MultipartFile file, String language) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File audio mancante");
        }
        try {
            byte[] bytes = file.getBytes();
            String filename = file.getOriginalFilename();
            String contentType = file.getContentType();
            String transcript = transcriptionService.transcribe(bytes, filename, contentType, language);
            return parseService.parse(transcript);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Errore elaborazione audio: " + e.getMessage(), e);
        }
    }

    public String transcribeOnly(MultipartFile file, String language) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File audio mancante");
        }
        try {
            return transcriptionService.transcribe(
                    file.getBytes(),
                    file.getOriginalFilename(),
                    file.getContentType(),
                    language);
        } catch (IllegalArgumentException | IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalStateException("Errore trascrizione: " + e.getMessage(), e);
        }
    }

    public StudentDraft parseOnly(String text) {
        return parseService.parse(text);
    }
}
