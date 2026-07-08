package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.HotAssessment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface HotAssessmentRepository extends MongoRepository<HotAssessment, String> {
    Optional<HotAssessment> findByEnrollmentId(String enrollmentId);
}
