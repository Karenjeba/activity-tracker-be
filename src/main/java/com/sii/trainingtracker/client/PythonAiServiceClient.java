package com.sii.trainingtracker.client;

import java.util.List;

public interface PythonAiServiceClient {

    IngestionJobHandle triggerIngestion(boolean forceReingest, List<String> filenames, String team, String courseTitle);

    IngestionJobStatus getIngestionStatus(String jobId);

    ChatAnswer chat(String question, String lessonContextId, int topK);

    GradedAnswer gradeAnswer(String question, String modelAnswer, String learnerAnswer);
}
