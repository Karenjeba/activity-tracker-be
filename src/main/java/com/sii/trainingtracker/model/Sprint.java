package com.sii.trainingtracker.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.util.List;

@Document(collection = "sprints")
public record Sprint(
        @Id String id,
        String projectId,
        int sprintNumber,
        String name,
        LocalDate startDate,
        LocalDate endDate,
        int totalStoryPoints,
        int completedStoryPoints,
        String status,                   // PLANNED | ACTIVE | COMPLETED
        List<SprintTask> tasks,
        List<BurndownEntry> burndownActual
) {
}