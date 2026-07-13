package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.ModuleReviewDto;
import com.sii.trainingtracker.model.Module;

import java.util.List;

public interface ModuleReviewService {

    List<Module> getPendingReview();

    ModuleReviewDto getReviewContent(String moduleId);

    void publish(String moduleId);
}
