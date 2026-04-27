package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.*;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.*;
import com.example.onlinelearning.service.LearningResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;


@Slf4j
@Service
public class LearningResourceServiceImpl implements LearningResourceService {

    private static final String UPLOAD_ROOT = "F:/OnlineLearningPlatform/uploads/";

    @Autowired
    private LearningResourceMapper learningResourceMapper;

    @Autowired
    private CourseSectionMapper courseSectionMapper;

    @Autowired
    private CourseAttachmentMapper courseAttachmentMapper;

    @Autowired
    private ExerciseSetMapper exerciseSetMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Override
    @Transactional
    public int createResource(LearningResource resource) {
        if (resource == null || resource.getTitle() == null || resource.getResourceType() == null) {
            throw new BusinessException(400, "资源标题和类型不能为空");
        }
        if (resource.getTeacherId() == null) {
            throw new BusinessException(400, "教师ID不能为空");
        }
        log.info("创建学习资源: {}", resource.getTitle());
        return learningResourceMapper.insertSelective(resource);
    }

    @Override
    @Transactional
    public void saveFileToAttachment(Long resourceId, MultipartFile file, boolean isMain) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }
        String UPLOAD_DIR = UPLOAD_ROOT + "resources/";

        File uploadDir = new File(UPLOAD_DIR);
        if (!uploadDir.exists()) {
            boolean created = uploadDir.mkdirs();
            if (!created) {
                log.error("无法创建上传目录: {}", UPLOAD_DIR);
                throw new BusinessException(500, "服务器无法创建上传目录");
            }
        }

        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        String newFilename = UUID.randomUUID().toString() + extension;
        String savePath = UPLOAD_DIR + newFilename;

        try {
            file.transferTo(new File(savePath));
            log.info("文件保存成功: {} -> {}", originalFilename, newFilename);
        } catch (IOException e) {
            log.error("文件保存失败: {}", originalFilename, e);
            throw new BusinessException(500, "文件保存失败：" + e.getMessage());
        }

        CourseAttachment attachment = new CourseAttachment();
        attachment.setResourceId(resourceId);
        attachment.setFileName(originalFilename);
        attachment.setFilePath("/api/learning-resource/files/" + newFilename);
        attachment.setFileType(extension.replace(".", "").toLowerCase());
        attachment.setFileSize(file.getSize());
        attachment.setIsMain(isMain ? 1 : 0);

        courseAttachmentMapper.insert(attachment);
    }

    public String saveCoverImage(MultipartFile coverImage) throws IOException {
        String uploadDir = UPLOAD_ROOT + "covers/";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        String extension = coverImage.getOriginalFilename().substring(
                coverImage.getOriginalFilename().lastIndexOf(".")
        );
        String newName = UUID.randomUUID() + extension;
        String savePath = uploadDir + newName;

        coverImage.transferTo(new File(savePath));
        return newName;
    }

    @Override
    public LearningResource getResourceById(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        LearningResource resource = learningResourceMapper.selectByPrimaryKey(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }
        return resource;
    }

    @Override
    public List<LearningResource> getAllResources() {
        return learningResourceMapper.selectAll();
    }

    @Override
    public List<LearningResource> getResourcesByTeacher(Integer teacherId) {
        if (teacherId == null) {
            throw new BusinessException(400, "教师ID不能为空");
        }
        return learningResourceMapper.selectByTeacherId(teacherId);
    }

    @Override
    public List<LearningResource> getPublishedResources() {
        return learningResourceMapper.selectPublished();
    }

    @Override
    public List<LearningResource> getHotResources(Integer limit) {
        if (limit == null || limit <= 0) {
            limit = 10;
        }
        return learningResourceMapper.selectHotResources(limit);
    }

    @Override
    @Transactional
    public int updateResource(LearningResource resource) {
        if (resource == null || resource.getResourceId() == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        log.info("更新学习资源: {}", resource.getResourceId());
        return learningResourceMapper.updateByPrimaryKeySelective(resource);
    }

    @Override
    @Transactional
    public int deleteResource(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        log.info("删除学习资源: {}", resourceId);
        return learningResourceMapper.deleteByPrimaryKey(resourceId);
    }

    @Override
    public List<LearningResource> getResourcesBySubjectAndDifficulty(Integer subject, String difficulty) {
        return learningResourceMapper.selectBySubjectAndDifficulty(subject, difficulty);
    }

    @Override
    public Map<String, Object> listResources(Integer subject, String title, Integer order, Integer page, Integer size) {
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1 || size > 100) size = 12;

        // 计算偏移量
        int offset = (page - 1) * size;

        // 调用Mapper查询
        List<LearningResource> list = learningResourceMapper.selectResourceList(
                subject,
                title,
                order,
                offset,
                size
        );

        // 查询总条数
        int total = learningResourceMapper.countResourceList(subject, title, order);

        Map<String, Object> result = new HashMap<>();
        result.put("records", list);      // 当前页数据
        result.put("total", total);       // 总记录数
        result.put("page", page);
        result.put("size", size);

        log.info("分页查询完成，共 {} 条记录，返回第 {} 页", total, page);
        return result;
    }

//    @Override
//    public Map<String, Object> getResourceDetailWithRelations(Long resourceId) {
//        if (resourceId == null) {
//            throw new BusinessException(400, "资源ID不能为空");
//        }
//
//        // 1. 查询主资源信息
//        LearningResource resource = learningResourceMapper.selectResourceWithRelations(resourceId);
//        if (resource == null) {
//            throw new BusinessException(404, "资源不存在或已下架");
//        }
//
//        Map<String, Object> result = new HashMap<>();
//        result.put("resource", resource);
//
//        Teacher teacher = teacherMapper.findByUserId(resource.getTeacherId());
//        User user = userMapper.findById(teacher.getUserId());
//        result.put("teacher", teacher);
//        result.put("user", user);
//
//        // 2. 如果是课程类型，查询章节和附件
//        if ("course".equals(resource.getResourceType())) {
//            List<CourseSection> sections = courseSectionMapper.selectByResourceId(resourceId);
//            List<CourseAttachment> attachments = courseAttachmentMapper.selectByResourceId(resourceId);
//
//            result.put("sections", sections);
//            result.put("attachments", attachments);
//        }
//        // 文件类型也可以返回附件（如果有）
//        else {
//            List<CourseAttachment> attachments = courseAttachmentMapper.selectByResourceId(resourceId);
//            result.put("attachments", attachments);
//        }
//
//        log.info("查询资源详情成功: resourceId={}, type={}", resourceId, resource.getResourceType());
//        return result;
//    }

    @Override
    public Map<String, Object> getResourceDetailWithRelations(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }

        // 1. 查询主资源信息
        LearningResource resource = learningResourceMapper.selectResourceWithRelations(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在或已下架");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("resource", resource);

        // 2. 查询教师和用户信息
        Teacher teacher = teacherMapper.findByUserId(resource.getTeacherId());
        User user = userMapper.findById(teacher.getUserId());
        result.put("teacher", teacher);
        result.put("user", user);

        // 3. 根据资源类型返回不同关联数据
        if ("course".equals(resource.getResourceType())) {
            List<CourseSection> sections = courseSectionMapper.selectByResourceId(resourceId);
            List<CourseAttachment> attachments = courseAttachmentMapper.selectByResourceId(resourceId);
            List<ExerciseSet> exerciseSets = exerciseSetMapper.selectByResourceId(resourceId);
            result.put("sections", sections);
            result.put("attachments", attachments);
            result.put("exerciseSets", exerciseSets);
        }
        else if ("exercise".equals(resource.getResourceType())) {
            // 新增：查询该资源关联的习题集
            List<ExerciseSet> exerciseSets = exerciseSetMapper.selectByResourceId(resourceId);   // 需要注入 ExerciseSetMapper
            result.put("exerciseSets", exerciseSets);
        }
        else {
            // file 类型或其他
            List<CourseAttachment> attachments = courseAttachmentMapper.selectByResourceId(resourceId);
            result.put("attachments", attachments);
        }

        log.info("查询资源详情成功: resourceId={}, type={}, exerciseSetsSize={}",
                resourceId, resource.getResourceType(),
                result.get("exerciseSets") != null ? ((List<?>)result.get("exerciseSets")).size() : 0);

        return result;
    }

    @Override
    @Transactional
    public void recordResourceView(Long resourceId) {
        LearningResource resource = learningResourceMapper.selectByPrimaryKey(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }
        learningResourceMapper.incrementViewCount(resourceId);
    }

    @Override
    @Transactional
    public Map<String, Object> toggleLike(Long resourceId, Integer userId) {
        LearningResource resource = learningResourceMapper.selectByPrimaryKey(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }

        int exists = learningResourceMapper.existsResourceLike(resourceId, userId);
        boolean liked;
        if (exists > 0) {
            learningResourceMapper.deleteResourceLike(resourceId, userId);
            learningResourceMapper.decrementLikeCount(resourceId);
            liked = false;
        } else {
            learningResourceMapper.insertResourceLike(resourceId, userId);
            learningResourceMapper.incrementLikeCount(resourceId);
            liked = true;
        }

        LearningResource latest = learningResourceMapper.selectByPrimaryKey(resourceId);
        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        result.put("likeCount", latest != null ? Objects.requireNonNullElse(latest.getLikeCount(), 0) : 0);
        return result;
    }

    @Override
    @Transactional
    public Map<String, Object> toggleFavorite(Long resourceId, Integer userId) {
        LearningResource resource = learningResourceMapper.selectByPrimaryKey(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }

        int exists = learningResourceMapper.existsResourceFavorite(resourceId, userId);
        boolean favorited;
        if (exists > 0) {
            learningResourceMapper.deleteResourceFavorite(resourceId, userId);
            favorited = false;
        } else {
            learningResourceMapper.insertResourceFavorite(resourceId, userId);
            favorited = true;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return result;
    }

    @Override
    public Map<String, Object> getInteractionStatus(Long resourceId, Integer userId) {
        LearningResource resource = learningResourceMapper.selectByPrimaryKey(resourceId);
        if (resource == null) {
            throw new BusinessException(404, "资源不存在");
        }

        boolean liked = learningResourceMapper.existsResourceLike(resourceId, userId) > 0;
        boolean favorited = learningResourceMapper.existsResourceFavorite(resourceId, userId) > 0;

        Map<String, Object> result = new HashMap<>();
        result.put("liked", liked);
        result.put("favorited", favorited);
        result.put("likeCount", resource.getLikeCount() == null ? 0 : resource.getLikeCount());
        result.put("viewCount", resource.getViewCount() == null ? 0 : resource.getViewCount());
        return result;
    }
}