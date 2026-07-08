package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.ColdAssessment;

import java.util.List;
import java.util.Optional;

public interface ColdAssessmentService {
    List<ColdAssessment> getAll();
    Optional<ColdAssessment> getByEnrollmentId(String enrollmentId);
    ColdAssessment submit(ColdAssessment assessment);
}