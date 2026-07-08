package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.Employee;

import java.util.List;
import java.util.Optional;

public interface EmployeeService {
    List<Employee> getAll();
    Optional<Employee> getById(String id);
    Employee create(Employee employee);
}