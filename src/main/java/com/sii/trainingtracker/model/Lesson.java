package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Document(collection = "lessons")
public record Lesson(
        @Id String id,
        @NotBlank String moduleId,
        @NotBlank String title,
        List<String> sourceChunkIds,
        String summary,
        String difficulty
) {
}
