package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.ColdAssessment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.Optional;

public interface ColdAssessmentRepository extends MongoRepository<ColdAssessment, String> {
    Optional<ColdAssessment> findByEnrollmentId(String enrollmentId);
}
