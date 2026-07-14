package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.DriveDocumentLink;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface DriveDocumentLinkRepository extends MongoRepository<DriveDocumentLink, String> {
}
