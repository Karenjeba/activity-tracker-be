package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

@Document(collection = "courses")
public record Course(
        @Id String id,
        @NotBlank String title,
        List<String> moduleOrder,
        String team
) {
}
