package com.sii.trainingtracker.model;

import jakarta.validation.constraints.NotBlank;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;

@Document(collection = "enrollments")
public record Enrollment(
        @Id String id,
        @NotBlank String employeeId,
        @NotBlank String trainingId,
        Status status,        // nullable: service defaults to ENROLLED
        LocalDate enrolledAt, // nullable: service defaults to now
        LocalDate completedAt // nullable: set on completion
) {
    public enum Status {
        ENROLLED, IN_PROGRESS, COMPLETED, DROPPED
    }
}