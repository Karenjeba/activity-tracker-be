package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.TimesheetOverviewRowDto;
import com.sii.trainingtracker.model.Employee;
import com.sii.trainingtracker.model.Timesheet;
import com.sii.trainingtracker.repository.EmployeeRepository;
import com.sii.trainingtracker.repository.TimesheetRepository;
import com.sii.trainingtracker.service.TimesheetService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TimesheetServiceImpl implements TimesheetService {

    private static final Logger log = LoggerFactory.getLogger(TimesheetServiceImpl.class);

    private final TimesheetRepository timesheetRepository;
    private final EmployeeRepository employeeRepository;

    public TimesheetServiceImpl(TimesheetRepository timesheetRepository,
                                EmployeeRepository employeeRepository) {
        this.timesheetRepository = timesheetRepository;
        this.employeeRepository = employeeRepository;
    }

    @Override
    public Optional<Timesheet> getByEmployeeAndMonth(String employeeId, int year, int month) {
        log.debug("Fetching timesheet: employeeId={}, year={}, month={}", employeeId, year, month);
        return timesheetRepository.findByEmployeeIdAndYearAndMonth(employeeId, year, month);
    }

    @Override
    public Timesheet save(Timesheet timesheet) {
        log.info("Saving timesheet: employeeId={}, year={}, month={}",
                timesheet.employeeId(), timesheet.year(), timesheet.month());
        Optional<Timesheet> existing = timesheetRepository
                .findByEmployeeIdAndYearAndMonth(timesheet.employeeId(), timesheet.year(), timesheet.month());

        Timesheet toSave = new Timesheet(
                existing.map(Timesheet::id).orElse(timesheet.id()),
                timesheet.employeeId(),
                timesheet.year(),
                timesheet.month(),
                timesheet.dailyEntries()
        );
        Timesheet saved = timesheetRepository.save(toSave);
        log.info("Timesheet saved: id={}", saved.id());
        return saved;
    }

    @Override
    public List<TimesheetOverviewRowDto> getOverview(int year, int month) {
        log.debug("Fetching timesheet overview: year={}, month={}", year, month);
        List<Employee> employees = employeeRepository.findAll();
        return buildOverview(employees, year, month);
    }

    @Override
    public List<TimesheetOverviewRowDto> getOverviewByTeam(int year, int month, String team) {
        log.debug("Fetching timesheet overview: year={}, month={}, team={}", year, month, team);
        List<Employee> employees = employeeRepository.findAll().stream()
                .filter(e -> team.equals(e.team()))
                .toList();
        return buildOverview(employees, year, month);
    }

    private List<TimesheetOverviewRowDto> buildOverview(List<Employee> employees, int year, int month) {
        List<Timesheet> timesheets = timesheetRepository.findByYearAndMonth(year, month);
        return employees.stream().map(emp -> {
            Timesheet ts = timesheets.stream()
                    .filter(t -> t.employeeId().equals(emp.id()))
                    .findFirst()
                    .orElse(null);
            return new TimesheetOverviewRowDto(emp, ts);
        }).toList();
    }
}