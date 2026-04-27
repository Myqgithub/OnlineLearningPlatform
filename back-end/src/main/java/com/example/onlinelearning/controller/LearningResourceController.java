package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.entity.CourseSection;
import com.example.onlinelearning.entity.LearningResource;
import com.example.onlinelearning.entity.Teacher;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.CourseSectionService;
import com.example.onlinelearning.service.LearningResourceService;
import com.example.onlinelearning.service.TeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/resource")
public class LearningResourceController {

    @Autowired
    private LearningResourceService learningResourceService;

    @Autowired
    private CourseSectionService courseSectionService;

    @Autowired
    TeacherService teacherService;

    private static final String UPLOAD_DIR = "F:/OnlineLearningPlatform/uploads/resources/";

    /**
     * 教师上传单个 file 型资源
     */
    @PostMapping("/uploadFile")
    public Result<?> uploadFile(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("subject") Integer subject,
            @RequestParam("difficulty") String difficulty,
            @RequestParam("fileType") String fileType,
            @RequestParam(value = "durationMinutes", required = false) Integer durationMinutes,
            @RequestParam("resourceType") String resourceType,   // 固定传 "file"
            @RequestParam("file") MultipartFile file) {

        // 参数校验
        if (file.isEmpty()) {
            throw new BusinessException(400, "文件不能为空");
        }
        if (subject == null || subject < 1 || subject > 9) {
            throw new BusinessException(400, "学科编号必须在1-9之间");
        }

        try {
            // 创建目录
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFilename = UUID.randomUUID() + extension;
            String filePath = UPLOAD_DIR + newFilename;

            // 保存文件
            file.transferTo(new File(filePath));

            // 构建实体
            LearningResource resource = new LearningResource();
            resource.setTitle(title);
            resource.setDescription(description);
            resource.setSubject(subject);                    // Integer
            resource.setDifficulty(difficulty);
            resource.setFileType(fileType);
            resource.setDurationMinutes(durationMinutes);
            resource.setResourceType("file");
            resource.setFilePath("/api/resource/files/" + newFilename);  // 相对路径，供前端访问
            resource.setFileSize(file.getSize());
            resource.setTeacherId(getCurrentTeacherId());   // 从JWT中获取当前登录教师ID
            resource.setStatus("published");

            // 调用Service保存
            int result = learningResourceService.createResource(resource);

            if (result > 0) {
                return Result.success("资源上传成功");
            } else {
                return Result.error("资源保存失败");
            }

        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(500, "文件保存失败");
        }
    }

    /**
     * 教师上传 file 型资源 + 多个附件
     */
    @PostMapping("/uploadFileWithAttachments")
    public Result<?> uploadFileWithAttachments(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("subject") Integer subject,
            @RequestParam("difficulty") String difficulty,
            @RequestParam("fileType") String fileType,
            @RequestParam(value = "durationMinutes", required = false) Integer durationMinutes,
            @RequestParam("mainFile") MultipartFile mainFile,
            @RequestParam(value = "attachmentFiles", required = false) MultipartFile[] attachmentFiles,
            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage) {   // 新增封面参数

        // ... 原有参数校验

        try {
            LearningResource resource = new LearningResource();
            resource.setTitle(title);
            resource.setDescription(description);
            resource.setSubject(subject);
            resource.setDifficulty(difficulty);
            resource.setFileType(fileType);
            resource.setDurationMinutes(durationMinutes);
            resource.setResourceType("file");
            resource.setTeacherId(getCurrentTeacherId());
            resource.setStatus("published");

            // 处理封面图片（如果上传了）
            if (coverImage != null && !coverImage.isEmpty()) {
                String coverPath = learningResourceService.saveCoverImage(coverImage);
                resource.setCoverImage("/api/resource/covers/" + coverPath);
            }

            // 保存主资源
            learningResourceService.createResource(resource);

            // 保存主文件和附件（保持原有逻辑）
            learningResourceService.saveFileToAttachment(resource.getResourceId(), mainFile, true);

            if (attachmentFiles != null && attachmentFiles.length > 0) {
                for (MultipartFile file : attachmentFiles) {
                    learningResourceService.saveFileToAttachment(resource.getResourceId(), file, false);
                }
            }

            return Result.success("资源上传成功");

        } catch (Exception e) {
            log.error("上传失败", e);
            return Result.error("上传失败");
        }
    }

    /**
     * 从JWT中获取当前登录教师ID
     */
    private Integer getCurrentTeacherId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();
        Teacher teacher = teacherService.getTeacherByUserId(userId);
        return teacher.getUserId();
    }

    @GetMapping("/list")
    public Result<?> list(
            @RequestParam(value = "subject", required = false) Integer subject,
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "order", defaultValue = "0") Integer order,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {

        log.info("查询资源列表: subject={}, title={}, order={}, page={}, size={}",
                subject, title, order, page, size);

        Map<String, Object> result = learningResourceService.listResources(subject, title, order, page, size);

        return Result.success(result);
    }

    @GetMapping("/hot")
    public Result<?> getHotResources() {
        List<LearningResource> list = learningResourceService.getHotResources(10);
        return Result.success(list);
    }

    @GetMapping("/detail/{resourceId}")
    public Result<?> getDetail(@PathVariable Long resourceId) {
        learningResourceService.recordResourceView(resourceId);
        Map<String, Object> data = learningResourceService.getResourceDetailWithRelations(resourceId);
        return Result.success(data);
    }

    @GetMapping("/interaction/status/{resourceId}")
    public Result<?> getInteractionStatus(@PathVariable Long resourceId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();
        Map<String, Object> data = learningResourceService.getInteractionStatus(resourceId, userId);
        return Result.success(data);
    }

    @PostMapping("/like/{resourceId}")
    public Result<?> toggleLike(@PathVariable Long resourceId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();
        Map<String, Object> data = learningResourceService.toggleLike(resourceId, userId);
        return Result.success(data);
    }

    @PostMapping("/favorite/{resourceId}")
    public Result<?> toggleFavorite(@PathVariable Long resourceId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();
        Map<String, Object> data = learningResourceService.toggleFavorite(resourceId, userId);
        return Result.success(data);
    }

    @GetMapping("/sections/{resourceId}")
    public Result<Map<String, Object>> getCourseSections(@PathVariable Long resourceId) {
        log.info("获取课程章节列表，resourceId: {}", resourceId);

        try {
            // 1. 获取章节列表（直接复用你已有的 Service 方法）
            List<CourseSection> sections = courseSectionService.getSectionsByResourceId(resourceId);

            // 2. 获取课程基本信息（用于显示课程标题）
            LearningResource resource = learningResourceService.getResourceById(resourceId);
            if (resource == null) {
                throw new BusinessException(404, "课程资源不存在");
            }

            // 3. 组装返回数据（前端需要 resourceTitle + sections）
            Map<String, Object> data = new HashMap<>();
            data.put("resourceTitle", resource.getTitle());
            data.put("sections", sections);

            return Result.success(data);

        } catch (BusinessException e) {
            throw e;   // 让全局异常处理器处理
        } catch (Exception e) {
            log.error("获取课程章节失败", e);
            return Result.serverError("获取课程章节失败");
        }
    }

    @GetMapping("/section/{sectionId}")
    public Result<CourseSection> getSectionDetail(@PathVariable Long sectionId) {
        log.info("获取单个章节详情，sectionId: {}", sectionId);

        try {
            CourseSection section = courseSectionService.getSectionById(sectionId);
            return Result.success(section);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("获取章节详情失败", e);
            return Result.serverError("获取章节详情失败");
        }
    }
}