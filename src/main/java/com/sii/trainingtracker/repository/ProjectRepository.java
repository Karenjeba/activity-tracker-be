package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Project;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ProjectRepository extends MongoRepository<Project, String> {
    List<Project> findByTeam(String team);
}