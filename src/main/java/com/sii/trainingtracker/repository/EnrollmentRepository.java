package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Enrollment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface EnrollmentRepository extends MongoRepository<Enrollment, String> {
    List<Enrollment> findByEmployeeId(String employeeId);
    List<Enrollment> findByTrainingId(String trainingId);
}
