package com.sii.trainingtracker.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.List;

public record CreateCourseRequest(
        @NotBlank String title,
        @NotBlank String team,
        String category,
        String difficulty,
        String description,
        Integer estimatedDurationMinutes,
        List<String> tags,
        String thumbnailUrl
) {
}
