package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.LessonDetailDto;

public interface LessonService {

    LessonDetailDto getLessonDetail(String lessonId);
}
