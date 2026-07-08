package com.sii.trainingtracker.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "projects")
public record Project(
        @Id String id,
        @NotBlank String name,
        @NotBlank String team,
        String description,
        @NotBlank @Pattern(regexp = "ACTIVE|COMPLETED|ON_HOLD",
                message = "must be one of: ACTIVE, COMPLETED, ON_HOLD") String status,
        @NotEmpty List<String> memberIds
) {
}