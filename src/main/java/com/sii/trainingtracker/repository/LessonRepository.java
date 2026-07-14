package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Lesson;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface LessonRepository extends MongoRepository<Lesson, String> {
    List<Lesson> findByModuleIdIn(List<String> moduleIds);

    List<Lesson> findByModuleId(String moduleId);

    void deleteByModuleIdIn(List<String> moduleIds);
}
