package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.UserProgress;

public interface UserProgressService {

    UserProgress getOrCreate(String userId, String courseId);

    UserProgress.ModuleProgress getModuleProgress(UserProgress progress, String moduleId);
}
