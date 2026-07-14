package com.sii.trainingtracker.dto;

import java.util.List;

public record LessonDetailDto(
        String id,
        String moduleId,
        String title,
        String summary,
        String difficulty,
        List<String> bulletPoints,
        String sourceFileName,
        String driveViewLink
) {
}
