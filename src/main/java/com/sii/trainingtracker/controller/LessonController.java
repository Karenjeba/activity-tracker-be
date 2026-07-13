package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.LessonDetailDto;
import com.sii.trainingtracker.service.LessonService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lessons")
public class LessonController {

    private final LessonService lessonService;

    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @GetMapping("/{lessonId}")
    public LessonDetailDto getById(@PathVariable String lessonId) {
        return lessonService.getLessonDetail(lessonId);
    }
}
