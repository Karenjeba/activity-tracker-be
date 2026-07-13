package com.sii.trainingtracker.model;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "teams")
public record Team(
        @Id String id,
        @NotBlank String name
) {
}
