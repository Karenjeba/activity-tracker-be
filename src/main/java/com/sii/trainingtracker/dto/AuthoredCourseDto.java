package com.sii.trainingtracker.dto;

import java.time.Instant;
import java.util.List;

public record AuthoredCourseDto(
        String id,
        String title,
        String team,
        String createdBy,
        String status, // DRAFT | PUBLISHED
        int moduleCount,
        int publishedModuleCount,
        int lessonCount,
        String category,
        String difficulty,
        String description,
        Integer estimatedDurationMinutes,
        List<String> tags,
        String thumbnailUrl,
        List<String> teams,
        Instant scheduledPublishAt
) {
}
