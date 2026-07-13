package com.sii.trainingtracker.service;

import com.sii.trainingtracker.dto.CourseDetailDto;
import com.sii.trainingtracker.dto.CourseSummaryDto;

import java.util.List;

public interface CourseService {

    CourseDetailDto getCourseDetail(String courseId, String userId);

    List<CourseSummaryDto> listCourses(String team, String userId);
}
