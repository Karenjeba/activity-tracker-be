package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.model.Training;
import com.sii.trainingtracker.service.TrainingService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trainings")
public class TrainingController {

    private final TrainingService trainingService;

    public TrainingController(TrainingService trainingService) {
        this.trainingService = trainingService;
    }

    @GetMapping
    public List<Training> getAll(@RequestParam(required = false) Training.Category category) {
        return trainingService.getAll(category);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Training> getById(@PathVariable String id) {
        return trainingService.getById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Training create(@Valid @RequestBody Training training) {
        return trainingService.create(training);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Training> update(@PathVariable String id, @Valid @RequestBody Training training) {
        return trainingService.update(id, training)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        trainingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}