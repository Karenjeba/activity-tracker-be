package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

@Document(collection = "chat_messages")
public record ChatMessage(
        @Id String id,
        @NotBlank String sessionId,
        Role role,
        @NotBlank String text,
        List<Citation> citations,
        Instant createdAt
) {
    public enum Role {
        USER, ASSISTANT
    }

    public record Citation(String sourceFileName, String heading) {
    }
}
