package com.eshghi.spring_boot_rest.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import com.eshghi.spring_boot_rest.model.JobPost;

@Service
public class AiService {
    private final ChatClient chatClient;
    private final JobService jobService;

    public AiService(ChatClient.Builder builder, JobService jobService) {
        this.chatClient = builder.build();
        this.jobService = jobService;
    }


    /** Genera una job description a partire da profilo + tech stack. */
    public String generateJobDescription(String profile, String techStack, int years) {
        return chatClient.prompt()
                .system("""
                    Sei un HR tecnico. Scrivi descrizioni lavoro chiare, in italiano,
                    max 800 caratteri, tono professionale.
                    """)
                .user(u -> u.text("""
                    Ruolo: {profile}
                    Esperienza richiesta: {years} anni
                    Tech stack: {stack}
                    """)
                        .param("profile", profile)
                        .param("years", years)
                        .param("stack", techStack))
                .call()
                .content();
    }

    /** Riassume un job esistente (utile in UI). */
    public String summarizeJob(int jobId) {
        JobPost job = jobService.getJob(jobId);
        if (job == null) {
            return null;
        }
        return chatClient.prompt()
                .user("""
                    Riassumi in 3 bullet points questo annuncio:
                    Titolo: %s
                    Descrizione: %s
                    Stack: %s
                    Esperienza: %s
                    """.formatted(
                        job.getPostProfile(),
                        job.getPostDesc(),
                        job.getPostTechStack(),
                        job.getReqExperience()))
                .call()
                .content();
    }
}