package com.sii.trainingtracker.controller;

import com.sii.trainingtracker.dto.AuthoredCourseDto;
import com.sii.trainingtracker.dto.CreateCourseRequest;
import com.sii.trainingtracker.model.Module;
import com.sii.trainingtracker.service.CourseAuthoringService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/admin/courses")
public class AdminCourseController {

    private final CourseAuthoringService courseAuthoringService;

    public AdminCourseController(CourseAuthoringService courseAuthoringService) {
        this.courseAuthoringService = courseAuthoringService;
    }

    @GetMapping
    public List<AuthoredCourseDto> list(@RequestParam(required = false) String createdBy) {
        return courseAuthoringService.listAuthoredCourses(createdBy);
    }

    @PostMapping
    public ResponseEntity<AuthoredCourseDto> create(@Valid @RequestBody CreateCourseRequest request,
                                                      @RequestParam(required = false) String createdBy) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(courseAuthoringService.createCourseShell(request, createdBy));
    }

    @GetMapping("/{courseId}/modules")
    public List<Module> getModules(@PathVariable String courseId) {
        return courseAuthoringService.getCourseModules(courseId);
    }

    @PutMapping("/{courseId}/module-order")
    public ResponseEntity<Void> reorderModules(@PathVariable String courseId, @RequestBody List<String> moduleIds) {
        courseAuthoringService.reorderModules(courseId, moduleIds);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{courseId}/publish")
    public ResponseEntity<Void> publishCourse(@PathVariable String courseId) {
        courseAuthoringService.publishCourse(courseId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{courseId}/teams")
    public AuthoredCourseDto assignTeams(@PathVariable String courseId, @RequestBody List<String> teams) {
        return courseAuthoringService.assignTeams(courseId, teams);
    }

    public record SchedulePublishRequest(Instant publishAt) {
    }

    @PostMapping("/{courseId}/schedule-publish")
    public AuthoredCourseDto schedulePublish(@PathVariable String courseId, @RequestBody SchedulePublishRequest request) {
        return courseAuthoringService.schedulePublish(courseId, request.publishAt());
    }

    @DeleteMapping("/{courseId}/schedule-publish")
    public AuthoredCourseDto cancelScheduledPublish(@PathVariable String courseId) {
        return courseAuthoringService.cancelScheduledPublish(courseId);
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<Void> deleteCourse(@PathVariable String courseId,
                                              @RequestParam(defaultValue = "false") boolean force) {
        courseAuthoringService.deleteCourse(courseId, force);
        return ResponseEntity.noContent().build();
    }
}
