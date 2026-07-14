package com.sii.trainingtracker.service;

import com.sii.trainingtracker.model.UserProgress;

import java.util.List;

public interface UserProgressService {

    UserProgress getOrCreate(String userId, String courseId);

    List<UserProgress> listByUser(String userId);

    UserProgress.ModuleProgress getModuleProgress(UserProgress progress, String moduleId);
}
