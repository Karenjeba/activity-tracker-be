package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.HotAssessment;

import java.util.List;
import java.util.Optional;

public interface HotAssessmentService {
    List<HotAssessment> getAll();
    Optional<HotAssessment> getByEnrollmentId(String enrollmentId);
    HotAssessment submit(HotAssessment assessment);
}