package com.sii.trainingtracker.dto;

import com.sii.trainingtracker.model.ColdAssessment;
import com.sii.trainingtracker.model.Enrollment;
import com.sii.trainingtracker.model.HotAssessment;
import com.sii.trainingtracker.model.Training;

public record EmployeeTrainingHistoryDto(
        Enrollment enrollment,
        Training training,
        HotAssessment hotAssessment,     // null if not yet submitted
        ColdAssessment coldAssessment    // null if not yet submitted
) {}
