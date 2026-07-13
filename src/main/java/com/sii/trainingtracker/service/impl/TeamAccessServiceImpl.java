package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.exception.TeamAccessException;
import com.sii.trainingtracker.model.Employee;
import com.sii.trainingtracker.repository.EmployeeRepository;
import com.sii.trainingtracker.service.TeamAccessService;
import org.springframework.stereotype.Service;

@Service
public class TeamAccessServiceImpl implements TeamAccessService {

    private final EmployeeRepository employeeRepository;

    public TeamAccessServiceImpl(EmployeeRepository employeeRepository) {
        this.employeeRepository = employeeRepository;
    }

    @Override
    public void checkAccess(String userId, String team) {
        if (team == null || team.isBlank()) return;

        Employee employee = employeeRepository.findById(userId).orElse(null);
        if (employee == null) return; // admin (no Employee record) has full access

        if (!team.equals(employee.team())) {
            throw new TeamAccessException("User " + userId + " does not have access to team " + team);
        }
    }
}
