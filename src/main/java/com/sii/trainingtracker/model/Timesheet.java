package com.sii.trainingtracker.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Map;

@Document(collection = "timesheets")
public record Timesheet(
        @Id String id,
        @NotBlank String employeeId,
        @Min(2000) @Max(2100) int year,
        @Min(1) @Max(12) int month,
        @NotNull Map<String, String> dailyEntries
) {
}