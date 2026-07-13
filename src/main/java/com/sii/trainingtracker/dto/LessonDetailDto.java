package com.sii.trainingtracker.dto;

public record LessonDetailDto(
        String id,
        String moduleId,
        String title,
        String summary,
        String difficulty
) {
}
