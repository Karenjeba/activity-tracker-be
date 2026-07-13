package com.sii.trainingtracker.dto;

import java.util.List;

/**
 * Learner-facing quiz question shape with the answer key stripped
 * (no correctIndex/explanation) so it isn't visible before submission.
 */
public record QuizQuestionPublicDto(String question, String type, List<String> options) {
}
