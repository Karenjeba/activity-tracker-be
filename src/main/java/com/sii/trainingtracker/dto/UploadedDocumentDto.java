package com.sii.trainingtracker.dto;

import java.time.Instant;

public record UploadedDocumentDto(
        String filename,
        String contentType,
        long sizeBytes,
        String uploaderId,
        String uploaderRole,
        Instant uploadedAt
) {
}
