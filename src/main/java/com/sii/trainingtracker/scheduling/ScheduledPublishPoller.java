package com.sii.trainingtracker.scheduling;

import com.sii.trainingtracker.service.CourseAuthoringService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ScheduledPublishPoller {

    private final CourseAuthoringService courseAuthoringService;

    public ScheduledPublishPoller(CourseAuthoringService courseAuthoringService) {
        this.courseAuthoringService = courseAuthoringService;
    }

    @Scheduled(fixedDelay = 60_000)
    public void publishDueCourses() {
        courseAuthoringService.publishDueScheduledCourses();
    }
}
