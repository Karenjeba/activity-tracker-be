package com.sii.trainingtracker.service.impl;

import com.sii.trainingtracker.dto.LessonDetailDto;
import com.sii.trainingtracker.exception.ResourceNotFoundException;
import com.sii.trainingtracker.model.Lesson;
import com.sii.trainingtracker.repository.LessonRepository;
import com.sii.trainingtracker.service.LessonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class LessonServiceImpl implements LessonService {

    private static final Logger log = LoggerFactory.getLogger(LessonServiceImpl.class);

    private final LessonRepository lessonRepository;

    public LessonServiceImpl(LessonRepository lessonRepository) {
        this.lessonRepository = lessonRepository;
    }

    @Override
    public LessonDetailDto getLessonDetail(String lessonId) {
        log.debug("Fetching lesson detail: lessonId={}", lessonId);
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ResourceNotFoundException("Lesson", lessonId));

        return new LessonDetailDto(
                lesson.id(),
                lesson.moduleId(),
                lesson.title(),
                lesson.summary(),
                lesson.difficulty()
        );
    }
}
