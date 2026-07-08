package com.sii.trainingtracker.dto;

import com.sii.trainingtracker.model.Employee;
import com.sii.trainingtracker.model.Timesheet;

public record TimesheetOverviewRowDto(
        Employee employee,
        Timesheet timesheet
) {
}