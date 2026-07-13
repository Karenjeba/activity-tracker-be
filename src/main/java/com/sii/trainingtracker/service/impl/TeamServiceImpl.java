package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.model.Team;
import com.sii.trainingtracker.repository.TeamRepository;
import com.sii.trainingtracker.service.TeamService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TeamServiceImpl implements TeamService {

    private final TeamRepository teamRepository;

    public TeamServiceImpl(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Override
    public List<Team> getAll() {
        return teamRepository.findAll();
    }
}
