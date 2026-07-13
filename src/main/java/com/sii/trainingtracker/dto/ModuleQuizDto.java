package com.sii.trainingtracker.dto;

import java.util.List;

public record ModuleQuizDto(String moduleId, String moduleTitle, List<QuizQuestionPublicDto> quiz) {
}
