package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "document_chunks")
public record DocumentChunk(
        @Id String id,
        String sourceDocumentId,
        String heading,
        String text,
        int order,
        int tokenCount
) {
}
