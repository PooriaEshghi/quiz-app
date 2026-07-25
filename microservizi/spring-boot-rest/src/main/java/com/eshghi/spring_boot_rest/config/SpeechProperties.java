package com.eshghi.spring_boot_rest.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Config Speech-to-Text locale (Whisper) + parse LLM (Ollama).
 * Nessuna OpenAI API key richiesta.
 */
@ConfigurationProperties(prefix = "app.speech")
public class SpeechProperties {

    /** Base URL del servizio Whisper ASR (docker). */
    private String whisperBaseUrl = "http://localhost:9000";

    /** Lingua BCP-47 / ISO 639-1, es. it, en. */
    private String language = "it";

    /** Timeout HTTP verso Whisper (secondi). */
    private int timeoutSeconds = 120;

    /** Max dimensione audio (byte). Default 15 MB. */
    private long maxFileBytes = 15L * 1024 * 1024;

    public String getWhisperBaseUrl() {
        return whisperBaseUrl;
    }

    public void setWhisperBaseUrl(String whisperBaseUrl) {
        this.whisperBaseUrl = whisperBaseUrl;
    }

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public void setTimeoutSeconds(int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public long getMaxFileBytes() {
        return maxFileBytes;
    }

    public void setMaxFileBytes(long maxFileBytes) {
        this.maxFileBytes = maxFileBytes;
    }
}
