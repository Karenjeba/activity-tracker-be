package com.sii.trainingtracker.dto;

/**
 * A learner's answer to one quiz question. For MCQ questions, selectedIndex is set and
 * text is null. For SHORT_ANSWER questions, text is set and selectedIndex is null.
 */
public record QuizAnswerDto(Integer selectedIndex, String text) {
}
