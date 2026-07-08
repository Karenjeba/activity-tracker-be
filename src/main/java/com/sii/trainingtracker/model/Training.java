package com.sii.trainingtracker.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "trainings")
public record Training(
        @Id String id,
        @NotBlank String heading,
        @NotBlank String url,
        @NotNull Category category,
        List<String> tags
) {
    public enum Category {
        TECHNICAL, SOFT_SKILLS, PROJECT_MANAGEMENT
    }
}