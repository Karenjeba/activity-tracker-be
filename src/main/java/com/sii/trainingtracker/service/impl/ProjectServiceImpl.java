package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.ProjectOverviewDto;
import com.sii.trainingtracker.model.Employee;
import com.sii.trainingtracker.model.Project;
import com.sii.trainingtracker.model.Sprint;
import com.sii.trainingtracker.repository.EmployeeRepository;
import com.sii.trainingtracker.repository.ProjectRepository;
import com.sii.trainingtracker.repository.SprintRepository;
import com.sii.trainingtracker.service.ProjectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProjectServiceImpl implements ProjectService {

    private static final Logger log = LoggerFactory.getLogger(ProjectServiceImpl.class);

    private final ProjectRepository projectRepository;
    private final SprintRepository sprintRepository;
    private final EmployeeRepository employeeRepository;

    public ProjectServiceImpl(ProjectRepository projectRepository,
                              SprintRepository sprintRepository,
                              EmployeeRepository employeeRepository) {
        this.projectRepository = projectRepository;
        this.sprintRepository = sprintRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public List<Project> getAll(String team) {
        log.debug("Fetching projects: team={}", team);
        return team != null ? projectRepository.findByTeam(team) : projectRepository.findAll();
    }

    @Override
    public List<ProjectOverviewDto> getOverview(String team) {
        log.debug("Fetching project overview: team={}", team);
        List<Project> projects = team != null
                ? projectRepository.findByTeam(team)
                : projectRepository.findAll();

        return projects.stream().map(p -> {
            List<Employee> members = employeeRepository.findAllById(p.memberIds());
            List<Sprint> sprints = sprintRepository.findByProjectIdOrderBySprintNumberAsc(p.id());

            Sprint currentSprint = sprints.stream()
                    .filter(s -> "ACTIVE".equals(s.status()))
                    .findFirst()
                    .orElse(sprints.isEmpty() ? null : sprints.get(sprints.size() - 1));

            int completedSprints = (int) sprints.stream()
                    .filter(s -> "COMPLETED".equals(s.status()))
                    .count();

            return new ProjectOverviewDto(p, members, currentSprint, sprints.size(), completedSprints);
        }).toList();
    }

    @Override
    public Optional<Project> getById(String id) {
        log.debug("Fetching project: id={}", id);
        return projectRepository.findById(id);
    }

    @Override
    public Optional<Project> updateProject(String id, Project patch) {
        log.info("Updating project: id={}", id);
        return projectRepository.findById(id).map(existing -> {
            Project updated = new Project(
                    existing.id(),
                    patch.name() != null ? patch.name() : existing.name(),
                    existing.team(),
                    patch.description() != null ? patch.description() : existing.description(),
                    patch.status() != null ? patch.status() : existing.status(),
                    existing.memberIds()
            );
            return projectRepository.save(updated);
        });
    }

    @Override
    public List<Sprint> getSprintsForProject(String id) {
        log.debug("Fetching sprints for project: id={}", id);
        return sprintRepository.findByProjectIdOrderBySprintNumberAsc(id);
    }
}