package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.ModuleQuizDto;
import com.sii.trainingtracker.model.Lesson;

import java.util.List;

public interface ModuleService {

    List<Lesson> getLessonsForModule(String moduleId, String userId);

    ModuleQuizDto getModuleQuiz(String moduleId, String userId);
}
