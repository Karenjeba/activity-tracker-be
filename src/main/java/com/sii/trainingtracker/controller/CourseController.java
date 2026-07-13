package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.CourseDetailDto;
import com.sii.trainingtracker.dto.CourseSummaryDto;
import com.sii.trainingtracker.service.CourseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public List<CourseSummaryDto> list(@RequestParam(required = false) String team, @RequestParam String userId) {
        return courseService.listCourses(team, userId);
    }

    @GetMapping("/{courseId}")
    public CourseDetailDto getById(@PathVariable String courseId, @RequestParam String userId) {
        return courseService.getCourseDetail(courseId, userId);
    }
}
