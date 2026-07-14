package com.sii.trainingtracker.client.impl;

import com.sii.trainingtracker.client.ChatAnswer;
import com.sii.trainingtracker.client.ExtractedTemplateStyle;
import com.sii.trainingtracker.client.GradedAnswer;
import com.sii.trainingtracker.client.IngestionJobHandle;
import com.sii.trainingtracker.client.IngestionJobStatus;
import com.sii.trainingtracker.client.PurgeSourceDocumentsResult;
import com.sii.trainingtracker.client.PythonAiServiceClient;
import com.sii.trainingtracker.client.RegeneratedLesson;
import com.sii.trainingtracker.client.RegeneratedQuizQuestion;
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
    public IngestionJobHandle triggerIngestion(boolean forceReingest, List<String> filenames, String team,
                                                String courseTitle, String createdBy, String styleInstruction) {
        log.info("Triggering ingestion run: forceReingest={}, filenames={}, team={}, courseTitle={}, createdBy={}",
                forceReingest, filenames, team, courseTitle, createdBy);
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
        if (createdBy != null && !createdBy.isBlank()) {
            body.put("createdBy", createdBy);
        }
        if (styleInstruction != null && !styleInstruction.isBlank()) {
            body.put("styleInstruction", styleInstruction);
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

    @Override
    public RegeneratedLesson regenerateLesson(String heading, String text, String instruction) {
        log.info("Requesting AI lesson regeneration: heading={}", heading);
        Map<String, Object> body = new HashMap<>();
        body.put("heading", heading);
        body.put("text", text);
        if (instruction != null && !instruction.isBlank()) {
            body.put("instruction", instruction);
        }
        try {
            return pythonAiServiceWebClient.post()
                    .uri("/generate/lesson")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(RegeneratedLesson.class)
                    .block();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to regenerate lesson", e);
        }
    }

    @Override
    public RegeneratedQuizQuestion regenerateQuizQuestion(String moduleTitle, List<String> lessonSummaries,
                                                            String currentQuestion, String instruction) {
        log.info("Requesting AI quiz question regeneration: moduleTitle={}", moduleTitle);
        Map<String, Object> body = new HashMap<>();
        body.put("moduleTitle", moduleTitle);
        body.put("lessonSummaries", lessonSummaries);
        body.put("currentQuestion", currentQuestion);
        if (instruction != null && !instruction.isBlank()) {
            body.put("instruction", instruction);
        }
        try {
            return pythonAiServiceWebClient.post()
                    .uri("/generate/quiz-question")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(RegeneratedQuizQuestion.class)
                    .block();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to regenerate quiz question", e);
        }
    }

    @Override
    public ExtractedTemplateStyle extractTemplateStyle(String filename) {
        log.info("Requesting template style extraction: filename={}", filename);
        Map<String, Object> body = new HashMap<>();
        body.put("filename", filename);
        try {
            return pythonAiServiceWebClient.post()
                    .uri("/template/extract-style")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(ExtractedTemplateStyle.class)
                    .block();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to extract template style", e);
        }
    }

    @Override
    public List<String> purgeSourceDocuments(List<String> sourceDocumentIds) {
        if (sourceDocumentIds == null || sourceDocumentIds.isEmpty()) {
            return List.of();
        }
        log.info("Purging source documents: {}", sourceDocumentIds);
        Map<String, Object> body = new HashMap<>();
        body.put("sourceDocumentIds", sourceDocumentIds);
        try {
            PurgeSourceDocumentsResult result = pythonAiServiceWebClient.post()
                    .uri("/documents/purge")
                    .bodyValue(body)
                    .retrieve()
                    .bodyToMono(PurgeSourceDocumentsResult.class)
                    .block();
            return result != null ? result.purged() : List.of();
        } catch (WebClientException e) {
            throw new PythonAiServiceException("Failed to purge source documents", e);
        }
    }
}
