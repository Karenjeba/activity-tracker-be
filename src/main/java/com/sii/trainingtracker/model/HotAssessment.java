package com.sii.trainingtracker.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mirrors fields from Hot-Post-Training-Assessment.docm.
 * Submitted by the employee immediately after completing a training.
 */
@Document(collection = "hot_assessments")
public record HotAssessment(
        @Id String id,
        @NotBlank String enrollmentId,
        String trainerName,           // optional free text
        @NotNull LocalDate trainingDate,

        // Optional ratings 1–5; null means "Not applicable". @Min/@Max skip null values.
        @Min(1) @Max(5) Integer receptionFacilitiesRating,
        @Min(1) @Max(5) Integer equipmentRating,
        Boolean equipmentNotApplicable,
        @Min(1) @Max(5) Integer courseMaterialsRating,
        @Min(1) @Max(5) Integer courseDurationRating,
        @Min(1) @Max(5) Integer coursePacingRating,
        @Min(1) @Max(5) Integer practicalWorkDurationRating,

        PracticalWorkPreference practicalWorkPreference,

        @Min(1) @Max(5) Integer trainerSkillsRating,
        @Min(1) @Max(5) Integer exerciseChoiceRating,

        String prerequisitesText,
        Boolean hadPrerequisites,
        PrerequisiteGapImpact prerequisiteGapImpact,

        @NotNull Boolean metExpectations,
        @NotNull Boolean wantsAdditionalTraining,
        String additionalTrainingTopic,   // only relevant if wantsAdditionalTraining = true

        @NotNull @Min(1) @Max(5) Integer overallTrainerScore,
        @NotNull @Min(1) @Max(5) Integer overallTrainingScore,

        String specificRemarks,
        LocalDateTime submittedAt         // set by the service, ignored on input
) {
    public enum PracticalWorkPreference { LESS, SAME, MORE }
    public enum PrerequisiteGapImpact { NO, PARTIALLY, YES }
}