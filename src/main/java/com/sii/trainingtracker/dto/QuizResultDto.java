package com.sii.trainingtracker.dto;

import java.util.List;

public record QuizResultDto(
        double score,
        boolean passed,
        boolean nextModuleUnlocked,
        List<QuestionResultDto> questionResults
) {
}
