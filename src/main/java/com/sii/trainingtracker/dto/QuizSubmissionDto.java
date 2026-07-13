package com.sii.trainingtracker.dto;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public record QuizSubmissionDto(@NotNull List<QuizAnswerDto> answers) {
}
