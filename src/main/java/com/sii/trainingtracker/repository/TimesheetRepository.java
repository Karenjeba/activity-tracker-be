package com.sii.trainingtracker.repository;

import com.sii.trainingtracker.model.Timesheet;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface TimesheetRepository extends MongoRepository<Timesheet, String> {
    Optional<Timesheet> findByEmployeeIdAndYearAndMonth(String employeeId, int year, int month);
    List<Timesheet> findByYearAndMonth(int year, int month);
}