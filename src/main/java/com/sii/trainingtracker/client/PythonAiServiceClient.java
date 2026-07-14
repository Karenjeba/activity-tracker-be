package com.sii.trainingtracker.client;

import java.util.List;

public interface PythonAiServiceClient {

    IngestionJobHandle triggerIngestion(boolean forceReingest, List<String> filenames, String team, String courseTitle,
                                         String createdBy, String styleInstruction);

    IngestionJobStatus getIngestionStatus(String jobId);

    ExtractedTemplateStyle extractTemplateStyle(String filename);

    ChatAnswer chat(String question, String lessonContextId, int topK);

    GradedAnswer gradeAnswer(String question, String modelAnswer, String learnerAnswer);

    RegeneratedLesson regenerateLesson(String heading, String text, String instruction);

    RegeneratedQuizQuestion regenerateQuizQuestion(String moduleTitle, List<String> lessonSummaries,
                                                     String currentQuestion, String instruction);

    /** Deletes Qdrant vectors and source_documents/document_chunks Mongo records for the
     * given source document ids. Caller must ensure no surviving lesson still references
     * a chunk from these ids — this does not re-check that. Returns the ids actually purged. */
    List<String> purgeSourceDocuments(List<String> sourceDocumentIds);
}
