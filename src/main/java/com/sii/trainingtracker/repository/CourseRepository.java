package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Course;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.time.Instant;
import java.util.List;

public interface CourseRepository extends MongoRepository<Course, String> {
    List<Course> findByTeam(String team);

    List<Course> findByTeamsContaining(String team);

    List<Course> findByScheduledPublishAtBefore(Instant instant);
}
