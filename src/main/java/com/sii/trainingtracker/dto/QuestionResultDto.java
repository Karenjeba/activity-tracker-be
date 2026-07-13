package com.sii.trainingtracker.dto;

public record QuestionResultDto(boolean correct, int correctIndex, String explanation, String feedback) {
}
