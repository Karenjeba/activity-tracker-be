package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import jakarta.validation.constraints.NotBlank;
import java.time.Instant;
import java.util.List;

@Document(collection = "courses")
public record Course(
        @Id String id,
        @NotBlank String title,
        List<String> moduleOrder,
        // primary/owning team; drives the course id and is where ingestion attaches new content
        String team,
        // userId of the creator; null for courses ingested before authoring was tracked
        String createdBy,
        String category,
        String difficulty,
        String description,
        Integer estimatedDurationMinutes,
        List<String> tags,
        String thumbnailUrl,
        // all teams with access to this course, including team; null/empty treated as [team] for back-compat
        List<String> teams,
        // when set, a background poller auto-publishes the course once this instant passes
        Instant scheduledPublishAt
) {
}
