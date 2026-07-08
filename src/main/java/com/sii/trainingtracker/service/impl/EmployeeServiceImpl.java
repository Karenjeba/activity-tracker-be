package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.Employee;
import com.sii.trainingtracker.repository.EmployeeRepository;
import com.sii.trainingtracker.service.EmployeeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeServiceImpl.class);

    private final EmployeeRepository employeeRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public List<Employee> getAll() {
        log.debug("Fetching all employees");
        return employeeRepository.findAll();
    }

    @Override
    public Optional<Employee> getById(String id) {
        log.debug("Fetching employee: id={}", id);
        return employeeRepository.findById(id);
    }

    @Override
    public Employee create(Employee employee) {
        log.info("Creating employee: email={}", employee.email());
        Employee saved = employeeRepository.save(employee);
        log.info("Employee created: id={}", saved.id());
        return saved;
    }
}