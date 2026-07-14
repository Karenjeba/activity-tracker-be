package com.sii.trainingtracker.client;

import java.util.List;

public record RegeneratedQuizQuestion(
        String question,
        String type,
        List<String> options,
        int correctIndex,
        String modelAnswer,
        String explanation
) {
}
