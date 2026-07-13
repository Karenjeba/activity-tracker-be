package com.sii.trainingtracker.dto;

public record ModuleSummaryDto(
        String id,
        String title,
        int order,
        String status,
        Double bestScore
) {
}
