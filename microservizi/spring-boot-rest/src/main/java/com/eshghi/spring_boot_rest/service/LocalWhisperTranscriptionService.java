package com.eshghi.spring_boot_rest.service;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.http.client.MultipartBodyBuilder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import com.eshghi.spring_boot_rest.config.SpeechProperties;

/**
 * Chiama il container Whisper ASR
 * ({@code onerahmet/openai-whisper-asr-webservice}):
 *
 * <pre>
 * POST {baseUrl}/asr?task=transcribe&amp;language=it&amp;output=txt
 * multipart field: audio_file
 * </pre>
 *
 * Avvio: {@code docker compose up -d whisper}
 */
@Service
public class LocalWhisperTranscriptionService implements SpeechTranscriptionService {

    private static final Logger log = LoggerFactory.getLogger(LocalWhisperTranscriptionService.class);

    private final SpeechProperties props;
    private final RestClient restClient;

    public LocalWhisperTranscriptionService(SpeechProperties props) {
        this.props = props;
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory();
        factory.setReadTimeout(Duration.ofSeconds(Math.max(30, props.getTimeoutSeconds())));
        this.restClient = RestClient.builder()
                .baseUrl(trimTrailingSlash(props.getWhisperBaseUrl()))
                .requestFactory(factory)
                .build();
    }

    @Override
    public String transcribe(byte[] audioBytes, String filename, String contentType, String language) {
        if (audioBytes == null || audioBytes.length == 0) {
            throw new IllegalArgumentException("Audio vuoto");
        }
        if (audioBytes.length > props.getMaxFileBytes()) {
            throw new IllegalArgumentException(
                    "Audio troppo grande (max " + (props.getMaxFileBytes() / (1024 * 1024)) + " MB)");
        }

        String lang = (language == null || language.isBlank()) ? props.getLanguage() : language.trim();
        String name = (filename == null || filename.isBlank()) ? "audio.webm" : filename;

        ByteArrayResource resource = new ByteArrayResource(audioBytes) {
            @Override
            public String getFilename() {
                return name;
            }
        };

        MultipartBodyBuilder body = new MultipartBodyBuilder();
        MediaType partType = resolveMediaType(contentType);
        body.part("audio_file", resource).contentType(partType);

        try {
            String text = restClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/asr")
                            .queryParam("task", "transcribe")
                            .queryParam("language", lang)
                            .queryParam("output", "txt")
                            .build())
                    .contentType(MediaType.MULTIPART_FORM_DATA)
                    .body(body.build())
                    .retrieve()
                    .body(String.class);

            if (text == null || text.isBlank()) {
                throw new IllegalStateException("Whisper ha restituito testo vuoto");
            }
            String cleaned = text.trim();
            log.info("Whisper STT ok: {} chars (lang={})", cleaned.length(), lang);
            return cleaned;
        } catch (RestClientException e) {
            log.error("Whisper ASR non raggiungibile a {}: {}", props.getWhisperBaseUrl(), e.getMessage());
            throw new IllegalStateException(
                    "Servizio Whisper non disponibile su " + props.getWhisperBaseUrl()
                            + ". Avvia: docker compose up -d whisper. Dettaglio: " + e.getMessage(),
                    e);
        }
    }

    private static MediaType resolveMediaType(String contentType) {
        if (contentType == null || contentType.isBlank()) {
            return MediaType.parseMediaType("audio/webm");
        }
        try {
            return MediaType.parseMediaType(contentType.split(";")[0].trim());
        } catch (Exception e) {
            return MediaType.APPLICATION_OCTET_STREAM;
        }
    }

    private static String trimTrailingSlash(String url) {
        if (url == null) {
            return "http://localhost:9000";
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
