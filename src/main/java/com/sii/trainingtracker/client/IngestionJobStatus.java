package com.sii.trainingtracker.client;

import java.time.Instant;
import java.util.List;

public record IngestionJobStatus(
        String jobId,
        String status,
        int filesScanned,
        int filesSkipped,
        int chunksCreated,
        int lessonsGenerated,
        int modulesGenerated,
        List<Failure> failures,
        Instant startedAt,
        Instant finishedAt
) {
    public record Failure(String file, String error) {
    }
}
