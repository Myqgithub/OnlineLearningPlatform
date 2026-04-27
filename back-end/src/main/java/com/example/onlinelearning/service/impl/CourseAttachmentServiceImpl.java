package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.CourseAttachment;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.CourseAttachmentMapper;
import com.example.onlinelearning.service.CourseAttachmentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class CourseAttachmentServiceImpl implements CourseAttachmentService {

    @Autowired
    private CourseAttachmentMapper courseAttachmentMapper;

    @Override
    @Transactional
    public int createAttachment(CourseAttachment attachment) {
        if (attachment == null || attachment.getResourceId() == null || attachment.getFileName() == null) {
            throw new BusinessException(400, "附件所属资源ID和文件名不能为空");
        }
        log.info("创建课程附件: {}", attachment.getFileName());
        return courseAttachmentMapper.insertSelective(attachment);
    }

    @Override
    public List<CourseAttachment> getAttachmentsByResourceId(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        return courseAttachmentMapper.selectByResourceId(resourceId);
    }

    @Override
    public List<CourseAttachment> getAttachmentsBySectionId(Long sectionId) {
        if (sectionId == null) {
            throw new BusinessException(400, "章节ID不能为空");
        }
        return courseAttachmentMapper.selectBySectionId(sectionId);
    }

    @Override
    public CourseAttachment getAttachmentById(Long attachmentId) {
        if (attachmentId == null) {
            throw new BusinessException(400, "附件ID不能为空");
        }
        return courseAttachmentMapper.selectByPrimaryKey(attachmentId);
    }

    @Override
    @Transactional
    public int deleteAttachment(Long attachmentId) {
        if (attachmentId == null) {
            throw new BusinessException(400, "附件ID不能为空");
        }
        log.info("删除课程附件: {}", attachmentId);
        return courseAttachmentMapper.deleteByPrimaryKey(attachmentId);
    }

    @Override
    @Transactional
    public int deleteByResourceId(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        return courseAttachmentMapper.deleteByResourceId(resourceId);
    }
}