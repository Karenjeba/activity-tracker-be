package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "ingestion_runs")
public record IngestionRun(@Id String id, String lastJobId) {
}
