package com.sii.trainingtracker.dto;

import java.util.Map;

public record TrainingSummaryDto(
        String trainingId,
        String trainingHeading,
        long totalEnrollments,
        long completedEnrollments,
        double completionRate,          // %
        long hotAssessmentsSubmitted,
        long coldAssessmentsSubmitted,
        Double avgOverallTrainerScore,
        Double avgOverallTrainingScore,
        Double appliedKnowledgeRate,    // % of cold assessments where appliedKnowledge = true
        Map<String, Long> nonApplicationReasonBreakdown
) {}
