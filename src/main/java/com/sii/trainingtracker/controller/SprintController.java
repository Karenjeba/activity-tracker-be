package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.model.Sprint;
import com.sii.trainingtracker.repository.SprintRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sprints")
public class SprintController {

    private final SprintRepository sprintRepository;

    public SprintController(SprintRepository sprintRepository) {
        this.sprintRepository = sprintRepository;
    }

    @PutMapping("/{id}")
    public ResponseEntity<Sprint> update(@PathVariable String id, @RequestBody Sprint sprint) {
        return sprintRepository.findById(id).map(existing -> {
            Sprint updated = new Sprint(
                    existing.id(),
                    existing.projectId(),
                    existing.sprintNumber(),
                    existing.name(),
                    existing.startDate(),
                    existing.endDate(),
                    sprint.totalStoryPoints(),
                    sprint.completedStoryPoints(),
                    sprint.status(),
                    sprint.tasks(),
                    existing.burndownActual()
            );
            return ResponseEntity.ok(sprintRepository.save(updated));
        }).orElse(ResponseEntity.notFound().build());
    }
}