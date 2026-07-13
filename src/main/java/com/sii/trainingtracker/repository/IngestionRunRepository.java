package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.IngestionRun;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface IngestionRunRepository extends MongoRepository<IngestionRun, String> {
}
