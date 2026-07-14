package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Module;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface ModuleRepository extends MongoRepository<Module, String> {
    List<Module> findByCourseIdOrderByOrder(String courseId);

    List<Module> findByPublishedFalse();

    void deleteByCourseId(String courseId);
}
