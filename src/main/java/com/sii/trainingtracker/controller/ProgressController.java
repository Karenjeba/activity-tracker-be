package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.model.UserProgress;
import com.sii.trainingtracker.service.UserProgressService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
public class ProgressController {

    private final UserProgressService userProgressService;

    public ProgressController(UserProgressService userProgressService) {
        this.userProgressService = userProgressService;
    }

    @GetMapping
    public List<UserProgress> listForUser(@RequestParam String userId) {
        return userProgressService.listByUser(userId);
    }

    @GetMapping("/{courseId}")
    public UserProgress getProgress(@PathVariable String courseId, @RequestParam String userId) {
        return userProgressService.getOrCreate(userId, courseId);
    }
}
