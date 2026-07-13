package com.sii.trainingtracker.dto;

import java.time.Instant;
import java.util.List;

public record IngestionRunSummaryDto(
        String jobId,
        String status,
        int filesScanned,
        int filesSkipped,
        int chunksCreated,
        int lessonsGenerated,
        int modulesGenerated,
        List<String> failures,
        Instant startedAt,
        Instant finishedAt
) {
}
