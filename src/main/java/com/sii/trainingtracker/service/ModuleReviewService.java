package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.ModuleReviewDto;
import com.sii.trainingtracker.model.Module;

import java.util.List;

public interface ModuleReviewService {

    List<Module> getPendingReview();

    ModuleReviewDto getReviewContent(String moduleId);

    void publish(String moduleId);

    void renameModule(String moduleId, String title);

    void reorderLessons(String moduleId, List<String> lessonIds);

    void updateQuiz(String moduleId, List<Module.QuizQuestion> quiz);

    void updateLesson(String lessonId, String title, String summary, String difficulty, List<String> bulletPoints);

    /** Regenerates a lesson's title/summary/difficulty from its original source text via AI, then saves it. */
    void regenerateLesson(String lessonId, String instruction);

    /** Regenerates a single quiz question (by index) via AI from the module's lesson summaries, then saves it. */
    void regenerateQuizQuestion(String moduleId, int questionIndex, String instruction);
}
