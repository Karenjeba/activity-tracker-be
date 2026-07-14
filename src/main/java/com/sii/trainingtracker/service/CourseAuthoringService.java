package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.AuthoredCourseDto;
import com.sii.trainingtracker.dto.CreateCourseRequest;
import com.sii.trainingtracker.model.Module;

import java.time.Instant;
import java.util.List;

public interface CourseAuthoringService {

    List<AuthoredCourseDto> listAuthoredCourses(String createdBy);

    AuthoredCourseDto createCourseShell(CreateCourseRequest request, String createdBy);

    AuthoredCourseDto assignTeams(String courseId, List<String> teams);

    List<Module> getCourseModules(String courseId);

    void reorderModules(String courseId, List<String> moduleIds);

    void publishCourse(String courseId);

    AuthoredCourseDto schedulePublish(String courseId, Instant publishAt);

    AuthoredCourseDto cancelScheduledPublish(String courseId);

    /** Publishes every course whose scheduledPublishAt has passed. Called by a periodic poller. */
    void publishDueScheduledCourses();

    /**
     * Deletes a course and its modules/lessons. If any learner has progress recorded against
     * this course, deletion is blocked unless {@code force} is true, in which case that progress
     * is deleted too. Shared ingestion artifacts (document_chunks, source_documents) are left
     * untouched since other courses' lessons may reference the same chunks.
     */
    void deleteCourse(String courseId, boolean force);
}
