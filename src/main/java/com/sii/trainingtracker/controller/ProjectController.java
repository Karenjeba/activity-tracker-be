package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.ProjectOverviewDto;
import com.sii.trainingtracker.model.Project;
import com.sii.trainingtracker.model.Sprint;
import com.sii.trainingtracker.service.ProjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public List<Project> getAll(@RequestParam(required = false) String team) {
        return projectService.getAll(team);
    }

    @GetMapping("/overview")
    public List<ProjectOverviewDto> getOverview(@RequestParam(required = false) String team) {
        return projectService.getOverview(team);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Project> getById(@PathVariable String id) {
        return projectService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<Project> update(@PathVariable String id, @RequestBody Project patch) {
        return projectService.updateProject(id, patch)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/sprints")
    public List<Sprint> getSprintsForProject(@PathVariable String id) {
        return projectService.getSprintsForProject(id);
    }
}