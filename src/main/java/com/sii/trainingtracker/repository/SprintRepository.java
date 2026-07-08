package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Sprint;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface SprintRepository extends MongoRepository<Sprint, String> {
    List<Sprint> findByProjectIdOrderBySprintNumberAsc(String projectId);
}