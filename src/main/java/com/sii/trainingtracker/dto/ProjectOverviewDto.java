package com.sii.trainingtracker.dto;

import com.sii.trainingtracker.model.Employee;
import com.sii.trainingtracker.model.Project;
import com.sii.trainingtracker.model.Sprint;

import java.util.List;

public record ProjectOverviewDto(
        Project project,
        List<Employee> members,
        Sprint currentSprint,
        int totalSprints,
        int completedSprints
) {
}