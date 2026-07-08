package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.Training;
import com.sii.trainingtracker.repository.TrainingRepository;
import com.sii.trainingtracker.service.TrainingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TrainingServiceImpl implements TrainingService {

    private static final Logger log = LoggerFactory.getLogger(TrainingServiceImpl.class);

    private final TrainingRepository trainingRepository;

    public TrainingServiceImpl(TrainingRepository trainingRepository) {
        this.trainingRepository = trainingRepository;
    }

    @Override
    public List<Training> getAll(Training.Category category) {
        log.debug("Fetching trainings: category={}", category);
        return category == null
                ? trainingRepository.findAll()
                : trainingRepository.findByCategory(category);
    }

    @Override
    public Optional<Training> getById(String id) {
        log.debug("Fetching training: id={}", id);
        return trainingRepository.findById(id);
    }

    @Override
    public Training create(Training training) {
        log.info("Creating training: heading={}", training.heading());
        Training saved = trainingRepository.save(training);
        log.info("Training created: id={}", saved.id());
        return saved;
    }

    @Override
    public Optional<Training> update(String id, Training training) {
        log.info("Updating training: id={}", id);
        if (!trainingRepository.existsById(id)) {
            log.warn("Training not found for update: id={}", id);
            return Optional.empty();
        }
        Training updated = new Training(id, training.heading(), training.url(),
                training.category(), training.tags());
        Training saved = trainingRepository.save(updated);
        log.info("Training updated: id={}", id);
        return Optional.of(saved);
    }

    @Override
    public boolean existsById(String id) {
        return trainingRepository.existsById(id);
    }

    @Override
    public void delete(String id) {
        log.info("Deleting training: id={}", id);
        trainingRepository.deleteById(id);
        log.info("Training deleted: id={}", id);
    }
}