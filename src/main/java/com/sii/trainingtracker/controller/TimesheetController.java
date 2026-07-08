package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.TimesheetOverviewRowDto;
import com.sii.trainingtracker.model.Timesheet;
import com.sii.trainingtracker.service.TimesheetService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/timesheets")
public class TimesheetController {

    private final TimesheetService timesheetService;

    public TimesheetController(TimesheetService timesheetService) {
        this.timesheetService = timesheetService;
    }

    @GetMapping
    public ResponseEntity<Timesheet> getByEmployeeAndMonth(
            @RequestParam String employeeId,
            @RequestParam int year,
            @RequestParam int month) {
        return timesheetService.getByEmployeeAndMonth(employeeId, year, month)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(null));
    }

    @PutMapping
    public Timesheet save(@Valid @RequestBody Timesheet timesheet) {
        return timesheetService.save(timesheet);
    }

    @GetMapping("/overview")
    public List<TimesheetOverviewRowDto> getOverview(
            @RequestParam int year,
            @RequestParam int month,
            @RequestParam(required = false) String team) {
        return team != null
                ? timesheetService.getOverviewByTeam(year, month, team)
                : timesheetService.getOverview(year, month);
    }
}