package com.example.onlinelearning.service;

import com.example.onlinelearning.entity.CourseSection;
import java.util.List;

public interface CourseSectionService {

    int createSection(CourseSection section);

    List<CourseSection> getSectionsByResourceId(Long resourceId);

    CourseSection getSectionById(Long sectionId);

    int updateSection(CourseSection section);

    int deleteSection(Long sectionId);

    int deleteByResourceId(Long resourceId);
}