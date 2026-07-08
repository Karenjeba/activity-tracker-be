package com.sii.trainingtracker.model;

import java.time.LocalDate;

public record BurndownEntry(
        LocalDate date,
        int remainingPoints
) {
}