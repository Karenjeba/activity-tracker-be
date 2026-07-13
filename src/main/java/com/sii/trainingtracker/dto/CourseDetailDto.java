package com.sii.trainingtracker.dto;

import java.util.List;

public record CourseDetailDto(
        String id,
        String title,
        List<ModuleSummaryDto> modules
) {
}
