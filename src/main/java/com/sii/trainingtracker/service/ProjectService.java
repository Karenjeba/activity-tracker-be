package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.ProjectOverviewDto;
import com.sii.trainingtracker.model.Project;
import com.sii.trainingtracker.model.Sprint;

import java.util.List;
import java.util.Optional;

public interface ProjectService {
    List<Project> getAll(String team);
    List<ProjectOverviewDto> getOverview(String team);
    Optional<Project> getById(String id);
    Optional<Project> updateProject(String id, Project patch);
    List<Sprint> getSprintsForProject(String id);
}