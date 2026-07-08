package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.EmployeeTrainingHistoryDto;
import com.sii.trainingtracker.dto.TrainingSummaryDto;
import com.sii.trainingtracker.service.ReportingService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportingController {

    private final ReportingService reportingService;

    public ReportingController(ReportingService reportingService) {
        this.reportingService = reportingService;
    }

    @GetMapping("/training/{trainingId}/summary")
    public TrainingSummaryDto getTrainingSummary(@PathVariable String trainingId) {
        return reportingService.getTrainingSummary(trainingId);
    }

    @GetMapping("/employee/{employeeId}/history")
    public List<EmployeeTrainingHistoryDto> getEmployeeHistory(@PathVariable String employeeId) {
        return reportingService.getEmployeeHistory(employeeId);
    }

    @GetMapping("/overview")
    public List<com.sii.trainingtracker.dto.AdminOverviewRowDto> getOverview() {
        return reportingService.getFullOverview();
    }
}
