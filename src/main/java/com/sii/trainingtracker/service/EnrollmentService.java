package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.Enrollment;

import java.util.List;
import java.util.Optional;

public interface EnrollmentService {
    List<Enrollment> getAll(String employeeId, String trainingId);
    Optional<Enrollment> getById(String id);
    Enrollment create(Enrollment enrollment);
    Optional<Enrollment> updateStatus(String id, Enrollment.Status status);
}