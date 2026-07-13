package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

@Document(collection = "user_progress")
public record UserProgress(
        @Id String id,
        @NotBlank String userId,
        @NotBlank String courseId,
        List<ModuleProgress> moduleProgress,
        Instant lastActivityAt
) {
    public record ModuleProgress(String moduleId, Status status, double bestScore, int attempts) {
        public enum Status {
            LOCKED, IN_PROGRESS, PASSED
        }
    }
}
