package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.SourceDocument;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SourceDocumentRepository extends MongoRepository<SourceDocument, String> {
}
