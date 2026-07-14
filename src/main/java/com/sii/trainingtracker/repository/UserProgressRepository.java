package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.UserProgress;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserProgressRepository extends MongoRepository<UserProgress, String> {
    Optional<UserProgress> findByUserIdAndCourseId(String userId, String courseId);

    List<UserProgress> findByUserId(String userId);

    List<UserProgress> findByCourseId(String courseId);

    void deleteByCourseId(String courseId);
}
