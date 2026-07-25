package com.eshghi.spring_boot_rest.service;

/**
 * Speech-to-Text: audio bytes → testo.
 * Implementazione locale: Whisper ASR webservice (Docker).
 */
public interface SpeechTranscriptionService {

    /**
     * @param audioBytes contenuto file audio
     * @param filename   nome file (estensione utile a Whisper)
     * @param contentType es. audio/webm, audio/wav
     * @param language   es. "it" (opzionale, null → default config)
     */
    String transcribe(byte[] audioBytes, String filename, String contentType, String language);
}
