package com.sii.trainingtracker.model;

public record SprintTask(
        String id,
        String title,
        String assigneeId,
        String assigneeName,
        int storyPoints,
        String status,   // TODO | IN_PROGRESS | DONE | BLOCKED
        String type      // FEATURE | BUG | TASK
) {
}