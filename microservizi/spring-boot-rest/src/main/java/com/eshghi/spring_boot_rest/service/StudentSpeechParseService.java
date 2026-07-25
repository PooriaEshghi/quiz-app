package com.eshghi.spring_boot_rest.service;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Da testo parlato/trascritto → bozza studente { name, marks, bio }.
 * 1) euristica leggera  2) se incompleta, LLM Ollama (JSON stretto).
 */
@Service
public class StudentSpeechParseService {

    private static final Logger log = LoggerFactory.getLogger(StudentSpeechParseService.class);
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private static final Pattern NAME_PATTERN = Pattern.compile(
            "(?:mi chiamo|sono|nome(?:\\s+[eè])?|studente)\\s+([A-Za-zÀ-ÿ'’\\-]+(?:\\s+[A-Za-zÀ-ÿ'’\\-]+){0,3})",
            Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);

    private static final Pattern MARKS_PATTERN = Pattern.compile(
            "(?:voto|marks|punteggio|con\\s+voto)\\s*(?:di\\s+|[=:]\\s*)?(\\d{1,3})",
            Pattern.CASE_INSENSITIVE);

    private static final Pattern BIO_PATTERN = Pattern.compile(
            "(?:bio|profilo|note)\\s*[:\\-]\\s*(.+)$",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

    private final ChatClient chatClient;

    public StudentSpeechParseService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    public StudentDraft parse(String transcript) {
        if (transcript == null || transcript.isBlank()) {
            return StudentDraft.empty(transcript);
        }
        String text = transcript.trim();

        StudentDraft heuristic = parseHeuristic(text);
        if (heuristic.isCompleteEnough()) {
            log.debug("Parse studente da euristica");
            return heuristic;
        }

        try {
            StudentDraft llm = parseWithLlm(text);
            // merge: preferisci campi LLM se presenti, altrimenti euristica
            return merge(heuristic, llm, text);
        } catch (Exception e) {
            log.warn("Parse LLM fallito, uso solo euristica: {}", e.getMessage());
            return heuristic.withTranscript(text);
        }
    }

    private StudentDraft parseHeuristic(String text) {
        String name = null;
        Integer marks = null;
        String bio = null;

        Matcher nm = NAME_PATTERN.matcher(text);
        if (nm.find()) {
            name = nm.group(1).trim();
        }

        Matcher mm = MARKS_PATTERN.matcher(text);
        if (mm.find()) {
            int v = Integer.parseInt(mm.group(1));
            if (v >= 0 && v <= 100) {
                marks = v;
            }
        }

        Matcher bm = BIO_PATTERN.matcher(text);
        if (bm.find()) {
            bio = bm.group(1).trim();
        } else if (name != null || marks != null) {
            // resto del testo come bio grezza
            bio = text;
        }

        return new StudentDraft(name, marks, bio, text);
    }

    private StudentDraft parseWithLlm(String text) {
        String raw = chatClient.prompt()
                .system("""
                        Estrai i dati di uno studente da un testo italiano (trascrizione vocale).
                        Rispondi SOLO con JSON valido, senza markdown, senza commenti, schema:
                        {"name": string|null, "marks": number|null, "bio": string|null}
                        - name: nome e cognome se presenti
                        - marks: voto intero 0-100 se presente
                        - bio: breve profilo / interessi; se non c'è un campo bio esplicito,
                          usa il resto del testo utile (max 500 caratteri)
                        Se un campo manca usa null.
                        """)
                .user(text)
                .call()
                .content();

        return parseJsonDraft(raw, text);
    }

    private StudentDraft parseJsonDraft(String raw, String transcript) {
        if (raw == null || raw.isBlank()) {
            return StudentDraft.empty(transcript);
        }
        String json = raw.trim();
        // togli eventuale fence ```json
        if (json.startsWith("```")) {
            int start = json.indexOf('{');
            int end = json.lastIndexOf('}');
            if (start >= 0 && end > start) {
                json = json.substring(start, end + 1);
            }
        }
        try {
            JsonNode node = MAPPER.readTree(json);
            String name = textOrNull(node.get("name"));
            Integer marks = null;
            if (node.has("marks") && !node.get("marks").isNull()) {
                int v = node.get("marks").asInt(-1);
                if (v >= 0 && v <= 100) {
                    marks = v;
                }
            }
            String bio = textOrNull(node.get("bio"));
            return new StudentDraft(name, marks, bio, transcript);
        } catch (Exception e) {
            log.warn("JSON parse non valido da LLM: {}", e.getMessage());
            return StudentDraft.empty(transcript);
        }
    }

    private static StudentDraft merge(StudentDraft a, StudentDraft b, String transcript) {
        String name = firstNonBlank(b.name(), a.name());
        Integer marks = b.marks() != null ? b.marks() : a.marks();
        String bio = firstNonBlank(b.bio(), a.bio());
        return new StudentDraft(name, marks, bio, transcript);
    }

    private static String firstNonBlank(String x, String y) {
        if (x != null && !x.isBlank()) {
            return x;
        }
        if (y != null && !y.isBlank()) {
            return y;
        }
        return null;
    }

    private static String textOrNull(JsonNode n) {
        if (n == null || n.isNull()) {
            return null;
        }
        String s = n.asText(null);
        return (s == null || s.isBlank() || "null".equalsIgnoreCase(s)) ? null : s.trim();
    }

    /** Bozza studente da speech (prima del create). */
    public record StudentDraft(String name, Integer marks, String bio, String transcript) {
        public static StudentDraft empty(String transcript) {
            return new StudentDraft(null, null, null, transcript);
        }

        public StudentDraft withTranscript(String t) {
            return new StudentDraft(name, marks, bio, t);
        }

        /** Almeno nome o marks: abbastanza per precompilare il form. */
        public boolean isCompleteEnough() {
            boolean hasName = name != null && !name.isBlank();
            boolean hasMarks = marks != null;
            return hasName && hasMarks;
        }
    }
}
