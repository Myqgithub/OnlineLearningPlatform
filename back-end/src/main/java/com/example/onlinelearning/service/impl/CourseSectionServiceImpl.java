package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.CourseSection;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.CourseSectionMapper;
import com.example.onlinelearning.service.CourseSectionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class CourseSectionServiceImpl implements CourseSectionService {

    @Autowired
    private CourseSectionMapper courseSectionMapper;

    @Override
    @Transactional
    public int createSection(CourseSection section) {
        if (section == null || section.getResourceId() == null || section.getSectionTitle() == null) {
            throw new BusinessException(400, "章节所属资源ID和标题不能为空");
        }
        log.info("创建课程章节: {}", section.getSectionTitle());
        return courseSectionMapper.insertSelective(section);
    }

    @Override
    public List<CourseSection> getSectionsByResourceId(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        return courseSectionMapper.selectByResourceIdOrderBySectionOrder(resourceId);
    }

    @Override
    public CourseSection getSectionById(Long sectionId) {
        if (sectionId == null) {
            throw new BusinessException(400, "章节ID不能为空");
        }
        CourseSection section = courseSectionMapper.selectByPrimaryKey(sectionId);
        if (section == null) {
            throw new BusinessException(404, "章节不存在");
        }
        return section;
    }

    @Override
    @Transactional
    public int updateSection(CourseSection section) {
        if (section == null || section.getSectionId() == null) {
            throw new BusinessException(400, "章节ID不能为空");
        }
        log.info("更新课程章节: {}", section.getSectionId());
        return courseSectionMapper.updateByPrimaryKeySelective(section);
    }

    @Override
    @Transactional
    public int deleteSection(Long sectionId) {
        if (sectionId == null) {
            throw new BusinessException(400, "章节ID不能为空");
        }
        log.info("删除课程章节: {}", sectionId);
        return courseSectionMapper.deleteByPrimaryKey(sectionId);
    }

    @Override
    @Transactional
    public int deleteByResourceId(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        return courseSectionMapper.deleteByResourceId(resourceId);
    }
}