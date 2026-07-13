package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Document(collection = "modules")
public record Module(
        @Id String id,
        @NotBlank String courseId,
        @NotBlank String title,
        int order,
        UnlockRule unlockRule,
        List<String> lessonIds,
        List<QuizQuestion> quiz,
        boolean published
) {
    public Module {
        // Modules ingested before the module-level quiz feature (or before lessonIds
        // existed) have no "quiz"/"lessonIds" key in Mongo at all, which deserializes
        // as null rather than an empty list.
        if (lessonIds == null) {
            lessonIds = List.of();
        }
        if (quiz == null) {
            quiz = List.of();
        }
    }

    public record UnlockRule(Type type, double minScore) {
        public enum Type {
            PASS_PREVIOUS_MODULE, ALWAYS_UNLOCKED
        }
    }

    public record QuizQuestion(
            String question,
            QuestionType type,
            List<String> options,
            int correctIndex,
            String modelAnswer,
            String explanation
    ) {
        public enum QuestionType {
            MCQ, SHORT_ANSWER
        }
    }
}
