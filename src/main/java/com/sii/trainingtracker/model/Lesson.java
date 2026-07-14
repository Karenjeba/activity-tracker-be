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
        String difficulty,
        List<String> bulletPoints
) {
    public Lesson {
        // Lessons created before slide bullets existed have no "bulletPoints" key in Mongo
        // at all, which deserializes as null rather than an empty list.
        if (bulletPoints == null) {
            bulletPoints = List.of();
        }
    }
}
