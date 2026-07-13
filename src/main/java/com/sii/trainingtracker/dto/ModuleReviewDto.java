package com.sii.trainingtracker.dto;

import com.sii.trainingtracker.model.Lesson;
import com.sii.trainingtracker.model.Module;

import java.util.List;

public record ModuleReviewDto(Module module, List<Lesson> lessons) {
}
