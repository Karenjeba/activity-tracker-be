package com.sii.trainingtracker.dto;

import com.sii.trainingtracker.model.ColdAssessment;
import com.sii.trainingtracker.model.Employee;
import com.sii.trainingtracker.model.Enrollment;
import com.sii.trainingtracker.model.HotAssessment;
import com.sii.trainingtracker.model.Training;

public record AdminOverviewRowDto(
        Enrollment enrollment,
        Employee employee,
        Training training,
        HotAssessment hotAssessment,
        ColdAssessment coldAssessment
) {}
