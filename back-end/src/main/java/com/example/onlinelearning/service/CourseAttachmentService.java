package com.example.onlinelearning.service;

import com.example.onlinelearning.entity.CourseAttachment;
import java.util.List;

public interface CourseAttachmentService {

    int createAttachment(CourseAttachment attachment);

    List<CourseAttachment> getAttachmentsByResourceId(Long resourceId);

    List<CourseAttachment> getAttachmentsBySectionId(Long sectionId);

    CourseAttachment getAttachmentById(Long attachmentId);

    int deleteAttachment(Long attachmentId);

    int deleteByResourceId(Long resourceId);
}