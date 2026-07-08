package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Training;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface TrainingRepository extends MongoRepository<Training, String> {
    List<Training> findByCategory(Training.Category category);
}
