package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Team;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface TeamRepository extends MongoRepository<Team, String> {
}
