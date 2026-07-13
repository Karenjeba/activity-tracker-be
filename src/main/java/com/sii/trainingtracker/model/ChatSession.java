package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

@Document(collection = "chat_sessions")
public record ChatSession(
        @Id String id,
        @NotBlank String userId,
        Instant startedAt,
        String lessonContextId
) {
}
