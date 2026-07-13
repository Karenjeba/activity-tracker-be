package com.sii.trainingtracker.client.impl;

import com.sii.trainingtracker.client.ChatAnswer;
import com.sii.trainingtracker.client.GradedAnswer;
import com.sii.trainingtracker.client.IngestionJobHandle;
import com.sii.trainingtracker.client.IngestionJobStatus;
import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.exception.PythonAiServiceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class PythonAiServiceClientImpl implements PythonAiServiceClient {

    private static final Logger log = LoggerFactory.getLogger(PythonAiServiceClientImpl.class);

    private final WebClient pythonAiServiceWebClient;

    public PythonAiServiceClientImpl(@Qualifier("pythonAiServiceWebClient") WebClient pythonAiServiceWebClient) {
        this.pythonAiServiceWebClient = pythonAiServiceWebClient;
    }

    @Override
    public IngestionJobHandle triggerIngestion(boolean forceReingest, List<String> filenames, String team, String courseTitle) {
        log.info("Triggering ingestion run: forceReingest={}, filenames={}, team={}, courseTitle={}",
                forceReingest, filenames, team, courseTitle);
        Map<String, Object> body = new HashMap<>();
        body.put("forceReingest", forceReingest);
        if (filenames != null && !filenames.isEmpty()) {
            body.put("filenames", filenames);
        }
        if (team != null && !team.isBlank()) {
            body.put("team", team);
        }
        if (courseTitle != null && !courseTitle.isBlank()) {
            body.put("courseTitle", courseTitle);
        }
        try {
            return pythonAiServiceWebClient.post()
                    .uri("/ingest")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(IngestionJobHandle.class)
                    .block();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to trigger ingestion run", e);
        }
    }

    @Override
    public IngestionJobStatus getIngestionStatus(String jobId) {
        log.debug("Polling ingestion status: jobId={}", jobId);
        try {
            return pythonAiServiceWebClient.get()
                    .uri("/ingest/status/{jobId}", jobId)
                    .retrieve()
                    .bodyToMono(IngestionJobStatus.class)
                    .block();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to fetch ingestion status for jobId=" + jobId, e);
        }
    }

    @Override
    public ChatAnswer chat(String question, String lessonContextId, int topK) {
        log.debug("Requesting RAG chat answer: topK={}", topK);
        Map<String, Object> body = new HashMap<>();
        body.put("question", question);
        body.put("topK", topK);
        if (lessonContextId != null) {
            body.put("lessonContextId", lessonContextId);
        }
        try {
            return pythonAiServiceWebClient.post()
                    .uri("/chat")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(ChatAnswer.class)
                    .block();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to get chat answer from AI service", e);
        }
    }

    @Override
    public GradedAnswer gradeAnswer(String question, String modelAnswer, String learnerAnswer) {
        log.debug("Requesting AI grading for short-answer question");
        Map<String, Object> body = new HashMap<>();
        body.put("question", question);
        body.put("modelAnswer", modelAnswer);
        body.put("learnerAnswer", learnerAnswer);
        try {
            return pythonAiServiceWebClient.post()
                    .uri("/grade-answer")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(GradedAnswer.class)
                    .block();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to grade short-answer response", e);
        }
    }
}
