package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.DocumentChunk;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DocumentChunkRepository extends MongoRepository<DocumentChunk, String> {
}
