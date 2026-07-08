package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.Training;

import java.util.List;
import java.util.Optional;

public interface TrainingService {
    List<Training> getAll(Training.Category category);
    Optional<Training> getById(String id);
    Training create(Training training);
    Optional<Training> update(String id, Training training);
    boolean existsById(String id);
    void delete(String id);
}