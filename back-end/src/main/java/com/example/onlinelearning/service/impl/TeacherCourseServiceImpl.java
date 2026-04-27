package com.example.onlinelearning.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.fastjson2.JSON;
import com.example.onlinelearning.dto.request.CourseCreateRequest;
import com.example.onlinelearning.dto.request.ExerciseExcelImportRequest;
import com.example.onlinelearning.dto.request.ExerciseResourceCreateRequest;
import com.example.onlinelearning.entity.*;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.listener.ExerciseExcelImportListener;
import com.example.onlinelearning.mapper.ExerciseMapper;
import com.example.onlinelearning.mapper.ExerciseSetMapper;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.*;
import com.example.onlinelearning.service.TeacherExerciseResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 教师课程上传服务实现类
 */
@Slf4j
@Service
public class TeacherCourseServiceImpl implements TeacherCourseService {

    private static final String VIDEO_UPLOAD_DIR = "F:/OnlineLearningPlatform/uploads/resources/";
    private static final String ATTACHMENT_UPLOAD_DIR = "F:/OnlineLearningPlatform/uploads/resources/"; // 可与视频共用目录

    @Autowired
    private LearningResourceService learningResourceService;

    @Autowired
    private CourseSectionService courseSectionService;

    @Autowired
    private CourseAttachmentService courseAttachmentService;

    @Autowired
    private ExerciseMapper exerciseMapper;

    @Autowired
    private ExerciseSetMapper exerciseSetMapper;

    /**
     * 创建完整 Course（核心事务方法）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createFullCourse(CourseCreateRequest request,
                                 List<MultipartFile> videoFiles,
                                 List<MultipartFile> attachmentFiles,
                                 List<MultipartFile> chapterExcelFiles,
                                 MultipartFile endExcelFile) {

        // 1. 参数校验
        validateRequest(request);

        // 2. 创建 LearningResource（课程基本信息）
        LearningResource resource = buildLearningResource(request);
        int result = learningResourceService.createResource(resource);
        if (result <= 0) {
            throw new BusinessException(500, "课程基本信息保存失败");
        }
        Long resourceId = resource.getResourceId();
        log.info("课程创建成功，resourceId = {}", resourceId);

        // 3. 创建章节 + 上传视频
        createSections(resourceId, request.getSections(), videoFiles);

        // 4. 处理章节附件
        createAttachments(resourceId, request.getAttachmentsInfo(), attachmentFiles);

        // 5. 处理章节练习（chapter_practice）
        if (request.getChapterExerciseSets() != null && !request.getChapterExerciseSets().isEmpty()) {
            createChapterExercises(resourceId, request.getChapterExerciseSets(), chapterExcelFiles);
        }

        // 6. 处理结课测试（course_end）
        if (request.getEndExerciseSet() != null) {
            createEndExerciseSet(resourceId, request.getEndExerciseSet(), endExcelFile);
        }

        return resourceId;
    }

    private void validateRequest(CourseCreateRequest request) {
        if (request.getTitle() == null || request.getTitle().trim().isEmpty()) {
            throw new BusinessException(400, "课程标题不能为空");
        }
        if (request.getSubject() == null) {
            throw new BusinessException(400, "学科不能为空");
        }
        if (request.getSections() == null || request.getSections().isEmpty()) {
            throw new BusinessException(400, "至少需要创建一个章节");
        }
    }

    /**
     * 构建 LearningResource 实体
     */
    private LearningResource buildLearningResource(CourseCreateRequest request) {
        LearningResource resource = new LearningResource();
        resource.setTitle(request.getTitle());
        resource.setDescription(request.getDescription());
        resource.setSubject(request.getSubject());
        resource.setDifficulty(request.getDifficulty());
        resource.setResourceType("course");
        resource.setStatus(request.getStatus() != null ? request.getStatus() : "published");
        resource.setTeacherId(getCurrentTeacherId());

        // 处理封面图片
        if (request.getCoverImage() != null && !request.getCoverImage().isEmpty()) {
            try {
                String coverPath = learningResourceService.saveCoverImage(request.getCoverImage());
                resource.setCoverImage("/api/learning-resource/covers/" + coverPath);
            } catch (IOException e) {
                log.error("封面保存失败", e);
                throw new BusinessException(500, "封面图片保存失败");
            }
        }

        int totalDuration = calculateTotalDuration(request);
        resource.setDurationMinutes(totalDuration);

        return resource;
    }

    /** 计算课程总时长 */
    private int calculateTotalDuration(CourseCreateRequest request) {
        int total = 0;

        // 1. 章节视频时长（暂时用 0，后续可通过视频解析工具获取）
        if (request.getSections() != null) {
            total += request.getSections().size() * 30;   // 临时假设每个章节视频30分钟
        }

        // 2. 章节练习时长
        if (request.getChapterExerciseSets() != null) {
            for (var set : request.getChapterExerciseSets()) {
                total += set.getDurationMinutes() != null ? set.getDurationMinutes() : 45;
            }
        }

        // 3. 结课测试时长
        if (request.getEndExerciseSet() != null && request.getEndExerciseSet().getDurationMinutes() != null) {
            total += request.getEndExerciseSet().getDurationMinutes();
        }

        return total;
    }

    /**
     * 创建章节 + 保存视频
     */
    private void createSections(Long resourceId, List<CourseCreateRequest.CourseSectionItem> sectionItems,
                                List<MultipartFile> videoFiles) {

        for (int i = 0; i < sectionItems.size(); i++) {
            CourseCreateRequest.CourseSectionItem item = sectionItems.get(i);

            CourseSection section = new CourseSection();
            section.setResourceId(resourceId);
            section.setSectionTitle(item.getSectionTitle());
            section.setSectionOrder(item.getSectionOrder() != null ? item.getSectionOrder() : i + 1);

            // 保存章节
            courseSectionService.createSection(section);

            // 保存视频（如果有）
            if (videoFiles != null && i < videoFiles.size() && videoFiles.get(i) != null && !videoFiles.get(i).isEmpty()) {
                MultipartFile video = videoFiles.get(i);
                String videoUrl = saveVideoFile(video);
                section.setVideoUrl(videoUrl);
                section.setVideoDuration(0); // 可后续通过工具解析视频时长
                courseSectionService.updateSection(section);
            }
        }
    }

    /**
     * 保存视频文件
     */
    private String saveVideoFile(MultipartFile file) {
        try {
            File dir = new File(VIDEO_UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();

            String originalName = file.getOriginalFilename();
            String extension = originalName.substring(originalName.lastIndexOf("."));
            String newName = UUID.randomUUID() + extension;
            String fullPath = VIDEO_UPLOAD_DIR + newName;

            file.transferTo(new File(fullPath));

            return "/api/learning-resource/files/" + newName;
        } catch (IOException e) {
            log.error("视频保存失败", e);
            throw new BusinessException(500, "视频文件保存失败");
        }
    }

    /**
     * 处理章节附件
     * 前端会为每个章节单独上传附件，我们需要把附件和对应的 section_id 关联起来
     */
    private void createAttachments(Long resourceId,
                                   String attachmentsInfoJson,
                                   List<MultipartFile> attachmentFiles) {

        if (attachmentsInfoJson == null || attachmentFiles == null || attachmentFiles.isEmpty()) {
            log.info("没有附件需要处理");
            return;
        }

        try {
            List<CourseCreateRequest.AttachmentInfo> infos =
                    JSON.parseArray(attachmentsInfoJson, CourseCreateRequest.AttachmentInfo.class);

            if (infos == null || infos.isEmpty()) return;

            int fileIndex = 0;
            String uploadDir = "F:/OnlineLearningPlatform/uploads/resources/";

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            for (CourseCreateRequest.AttachmentInfo info : infos) {
                if (fileIndex >= attachmentFiles.size()) break;

                MultipartFile file = attachmentFiles.get(fileIndex++);
                if (file == null || file.isEmpty()) continue;

                // 1. 真实保存文件到磁盘
                String originalFilename = file.getOriginalFilename();
                String extension = "";
                if (originalFilename != null && originalFilename.contains(".")) {
                    extension = originalFilename.substring(originalFilename.lastIndexOf("."));
                }

                String newFilename = UUID.randomUUID() + extension;
                String savePath = uploadDir + newFilename;

                file.transferTo(new File(savePath));

                // 2. 查询真实 section_id
                Long realSectionId = getSectionIdByIndex(resourceId, info.getSectionIndex());

                // 3. 保存附件记录到数据库
                CourseAttachment attachment = new CourseAttachment();
                attachment.setResourceId(resourceId);
                attachment.setSectionId(realSectionId);
                attachment.setFileName(originalFilename);
                attachment.setFilePath("/api/learning-resource/files/" + newFilename);   // 前端访问路径
                attachment.setFileType(getFileTypeWithoutDot(originalFilename));
                attachment.setFileSize(file.getSize());
                attachment.setIsMain(0);

                courseAttachmentService.createAttachment(attachment);

                log.info("章节附件保存成功: {} → {}", originalFilename, newFilename);
            }

        } catch (IOException e) {
            log.error("附件文件保存失败", e);
            throw new BusinessException(500, "附件文件保存失败：" + e.getMessage());
        } catch (Exception e) {
            log.error("保存章节附件失败", e);
            throw new BusinessException(500, "章节附件保存失败");
        }
    }

    /**
     * 根据 resourceId 和前端传来的 sectionIndex（0-based）查询真实的 section_id
     */
    private Long getSectionIdByIndex(Long resourceId, Integer sectionIndex) {
        if (sectionIndex == null) return null;

        List<CourseSection> sections = courseSectionService.getSectionsByResourceId(resourceId);
        if (sections == null || sections.isEmpty() || sectionIndex >= sections.size()) {
            return null;
        }

        return sections.get(sectionIndex).getSectionId();
    }

    private String getFileTypeWithoutDot(String filename) {
        if (filename == null) return "other";
        int dot = filename.lastIndexOf(".");
        return dot > 0 ? filename.substring(dot + 1).toLowerCase() : "other";
    }

    private String saveAttachmentFile(MultipartFile file) {
        // 与 saveVideoFile 类似，可复用或合并
        // 这里简化处理
        return "/api/learning-resource/files/" + UUID.randomUUID() + getFileExtension(file.getOriginalFilename());
    }

    private String getFileExtension(String filename) {
        if (filename == null) return ".bin";
        int dotIndex = filename.lastIndexOf(".");
        return dotIndex > 0 ? filename.substring(dotIndex) : ".bin";
    }

    /**
     * 创建章节练习（chapter_practice）
     */
    private void createChapterExercises(Long courseResourceId,
                                        List<CourseCreateRequest.ChapterExerciseSetItem> chapterSets,
                                        List<MultipartFile> chapterExcelFiles) {

        if (chapterSets == null || chapterSets.isEmpty()) return;

        int excelIndex = 0;

        for (CourseCreateRequest.ChapterExerciseSetItem setItem : chapterSets) {
            try {
                ExerciseSet exerciseSet = new ExerciseSet();
                exerciseSet.setTitle(setItem.getTitle() != null ? setItem.getTitle() : "未命名章节练习");
                exerciseSet.setDescription(setItem.getDescription());
                exerciseSet.setResourceId(courseResourceId);
                exerciseSet.setTeacherId(getCurrentTeacherId());
                exerciseSet.setSetType("chapter_practice");
                exerciseSet.setStatus("published");
                exerciseSet.setViewCount(0);
                exerciseSet.setSubmitCount(0);

                int totalScore = 0;
                int durationMinutes = 0;
                for(CourseCreateRequest.ChapterExerciseSetItem section : chapterSets){
                    if(section.getExercises() !=  null && !section.getExercises().isEmpty()){
                        for(ExerciseResourceCreateRequest.ManualExerciseItem exercise : section.getExercises())
                            totalScore += exercise.getScore();
                    }
                    durationMinutes += section.getDurationMinutes();
                }
                exerciseSet.setTotalScore(totalScore);
                exerciseSet.setPassScore((int)Math.round(totalScore * 0.6));
                exerciseSet.setDurationMinutes(durationMinutes);

                // 保存 ExerciseSet 并获取自增主键（正确写法）
                int rows = exerciseSetMapper.insertSelective(exerciseSet);
                if (rows <= 0) {
                    throw new BusinessException(500, "章节练习集保存失败");
                }
                Long setId = exerciseSet.getSetId();   // MyBatis 会自动把生成的主键回填到对象中

                // 保存习题
                if ("manual".equalsIgnoreCase(setItem.getCreateMode()) && setItem.getExercises() != null) {
                    saveManualExercises(setId, setItem.getExercises());
                } else if (chapterExcelFiles != null && excelIndex < chapterExcelFiles.size() && chapterExcelFiles.get(excelIndex) != null) {
                    saveExcelExercises(setId, chapterExcelFiles.get(excelIndex));
                    excelIndex++;
                }

                log.info("章节练习集创建成功，setId={}, 关联 courseId={}", setId, courseResourceId);

            } catch (Exception e) {
                log.error("创建章节练习失败", e);
                throw new BusinessException(500, "章节练习创建失败：" + e.getMessage());
            }
        }
    }

    /**
     * 创建结课测试（course_end）
     */
    private void createEndExerciseSet(Long courseResourceId,
                                      CourseCreateRequest.EndExerciseSetItem endItem,
                                      MultipartFile endExcelFile) {

        if (endItem == null) return;

        try {
            ExerciseSet exerciseSet = new ExerciseSet();
            exerciseSet.setTitle(endItem.getTitle() != null ? endItem.getTitle() : "课程结课测试");
            exerciseSet.setDescription(endItem.getDescription());
            exerciseSet.setResourceId(courseResourceId);
            exerciseSet.setTeacherId(getCurrentTeacherId());
            exerciseSet.setSetType("course_end");
            exerciseSet.setTotalScore(100);
            exerciseSet.setDurationMinutes(endItem.getDurationMinutes() != null ? endItem.getDurationMinutes() : 60);
            exerciseSet.setStatus("published");
            exerciseSet.setViewCount(0);
            exerciseSet.setSubmitCount(0);

            int totalScore = 0;
            int durationMinutes = 0;
            if(endItem.getExercises() != null &&  !endItem.getExercises().isEmpty()){
                for(ExerciseResourceCreateRequest.ManualExerciseItem exercise : endItem.getExercises())
                    totalScore += exercise.getScore();
            }
            durationMinutes += endItem.getDurationMinutes();
            exerciseSet.setTotalScore(totalScore);
            exerciseSet.setPassScore((int)Math.round(totalScore * 0.6));
            exerciseSet.setDurationMinutes(durationMinutes);

            int rows = exerciseSetMapper.insertSelective(exerciseSet);
            if (rows <= 0) {
                throw new BusinessException(500, "结课测试保存失败");
            }
            Long setId = exerciseSet.getSetId();

            if ("manual".equalsIgnoreCase(endItem.getCreateMode())) {
                saveManualExercises(setId, endItem.getExercises());
            } else if (endExcelFile != null && !endExcelFile.isEmpty()) {
                saveExcelExercises(setId, endExcelFile);
            }

            log.info("结课测试创建成功，setId={}", setId);

        } catch (Exception e) {
            log.error("创建结课测试失败", e);
            throw new BusinessException(500, "结课测试创建失败：" + e.getMessage());
        }
    }

    /**
     * 从 SecurityContext 获取当前教师 userId
     */
    private Integer getCurrentTeacherId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        return securityUser.getUserId();
    }

    /**
     * 根据 resourceId 获取学科（辅助方法）
     */
    private Integer getSubjectByResource(Long resourceId) {
        LearningResource resource = learningResourceService.getResourceById(resourceId);
        return resource != null ? resource.getSubject() : 1; // 默认值
    }

    /**
     * 保存手动添加的习题
     */
    private void saveManualExercises(Long setId, List<ExerciseResourceCreateRequest.ManualExerciseItem> exercises) {
        if (exercises == null || exercises.isEmpty()) return;

        for (int i = 0; i < exercises.size(); i++) {
            ExerciseResourceCreateRequest.ManualExerciseItem item = exercises.get(i);

            Exercise exercise = new Exercise();
            exercise.setSetId(setId);
            exercise.setQuestionOrder(i + 1);
            exercise.setTitle(item.getTitle());
            exercise.setContent(item.getContent());
            exercise.setExerciseType(item.getExerciseType());
            exercise.setOptions(item.getOptions() != null ? JSON.toJSONString(item.getOptions()) : null);

            // 关键修复：正确处理 correctAnswer（ManualExerciseItem 只有 getCorrectAnswerStr）
            String correctStr = item.getCorrectAnswer();
            String exerciseType = exercise.getExerciseType();
            if (correctStr != null) {
                if ("single_choice".equals(exerciseType)) {
                    // 单选：存 JSON 字符串（如 "A"）
                    exercise.setCorrectAnswer(JSON.toJSONString(correctStr.toUpperCase()));
                } else if (exerciseType != null && exerciseType.contains("choice")) {
                    // 多选：前端传 "A,B" 或 "A，B"；存 JSON 数组（如 ["A","B"]）
                    String[] parts = correctStr.split("[,，]");
                    List<String> answers = new ArrayList<>();
                    for (String part : parts) {
                        String ans = part != null ? part.trim() : "";
                        if (!ans.isEmpty()) answers.add(ans.toUpperCase());
                    }
                    exercise.setCorrectAnswer(JSON.toJSONString(answers));
                } else {
                    // 其它题型：直接存 JSON 字符串
                    exercise.setCorrectAnswer(JSON.toJSONString(correctStr));
                }
            } else {
                exercise.setCorrectAnswer(null);
            }
            exercise.setAnswerAnalysis(item.getAnswerAnalysis());
            exercise.setScore(item.getScore() != null ? item.getScore() : 5);
            exercise.setDifficulty(item.getDifficulty() != null ? item.getDifficulty() : "medium");

            exerciseMapper.insert(exercise);
        }
    }

    /**
     * 保存 Excel 导入的习题
     */
    private void saveExcelExercises(Long setId, MultipartFile excelFile) {
        if (excelFile == null || excelFile.isEmpty()) return;

        try {
            ExerciseExcelImportListener listener = new ExerciseExcelImportListener();
            // 使用 EasyExcel 读取（假设您已有 EasyExcel 配置）
            EasyExcel.read(excelFile.getInputStream(), ExerciseExcelImportRequest.class, listener).sheet().doRead();

            List<Exercise> exercises = listener.getExercises();
            for (int i = 0; i < exercises.size(); i++) {
                Exercise ex = exercises.get(i);
                ex.setSetId(setId);
                ex.setQuestionOrder(i + 1);
                exerciseMapper.insert(ex);
            }
            log.info("Excel 习题导入成功，共 {} 道", exercises.size());
        } catch (Exception e) {
            log.error("Excel 习题导入失败", e);
            throw new BusinessException(500, "Excel 习题导入失败");
        }
    }
}