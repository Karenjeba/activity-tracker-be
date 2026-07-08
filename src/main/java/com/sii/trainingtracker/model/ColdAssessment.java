package com.sii.trainingtracker.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Mirrors fields from Cold-Post-Training-Assessment.docm.
 * Submitted some time after the training (e.g. 30/60/90 days later) to gauge
 * real-world application, plus a manager evaluation section.
 */
@Document(collection = "cold_assessments")
public record ColdAssessment(
        @Id String id,
        @NotBlank String enrollmentId,
        @NotNull LocalDate assessmentDate,

        // Training information section (denormalized for record-keeping)
        String trainingOrganization,
        @NotBlank String trainingTitle,
        String trainingDuration,
        LocalDate trainingDate,
        String location,

        // Employee evaluation
        @NotNull Boolean appliedKnowledge,
        List<NonApplicationReason> nonApplicationReasons, // only relevant if appliedKnowledge = false
        String otherReasonText,                            // only relevant if reasons contains OTHER

        Boolean usedMaterialsAfterTraining,
        String benefitsGained,
        Boolean helpedDevelopSkills,
        Boolean wantsAdditionalTraining,

        String employeeRemarks,
        @NotBlank String employeeSignature,

        // Manager evaluation
        String managerName,
        Boolean trainingEffective,
        String ineffectiveReason,    // only relevant if trainingEffective = false
        String managerRemarks,
        String managerSignature,

        LocalDateTime submittedAt    // set by the service, ignored on input
) {
    public enum NonApplicationReason {
        NOT_SUITED_TO_NEEDS,
        CHANGE_IN_ASSIGNMENT_OR_ENVIRONMENT,
        TRAINING_PREMATURE,
        NO_OPPORTUNITY_YET,
        OTHER
    }
}