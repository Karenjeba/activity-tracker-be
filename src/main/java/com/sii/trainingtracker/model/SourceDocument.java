package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "source_documents")
public record SourceDocument(
        @Id String id,
        String fileName,
        String filePath,
        String contentHash,
        long sizeBytes,
        String status
) {
}
