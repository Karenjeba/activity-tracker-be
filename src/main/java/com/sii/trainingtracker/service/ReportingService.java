package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.AdminOverviewRowDto;
import com.sii.trainingtracker.dto.EmployeeTrainingHistoryDto;
import com.sii.trainingtracker.dto.TrainingSummaryDto;

import java.util.List;

public interface ReportingService {
    TrainingSummaryDto getTrainingSummary(String trainingId);
    List<EmployeeTrainingHistoryDto> getEmployeeHistory(String employeeId);
    List<AdminOverviewRowDto> getFullOverview();
}