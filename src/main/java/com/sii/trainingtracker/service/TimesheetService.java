package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.TimesheetOverviewRowDto;
import com.sii.trainingtracker.model.Timesheet;

import java.util.List;
import java.util.Optional;

public interface TimesheetService {
    Optional<Timesheet> getByEmployeeAndMonth(String employeeId, int year, int month);
    Timesheet save(Timesheet timesheet);
    List<TimesheetOverviewRowDto> getOverview(int year, int month);
    List<TimesheetOverviewRowDto> getOverviewByTeam(int year, int month, String team);
}