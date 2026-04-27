package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.CourseCreateRequest;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.TeacherCourseService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/teacher/course")
public class TeacherCourseController {

    @Autowired
    private TeacherCourseService teacherCourseService;

    /**
     * 教师创建完整 Course（5步上传）
     */
    @PostMapping("/create")
    public Result<Long> createCourse(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("subject") Integer subject,
            @RequestParam("difficulty") String difficulty,
            @RequestParam(value = "status", defaultValue = "published") String status,
            @RequestParam(value = "coverImage", required = false) MultipartFile coverImage,

            @RequestParam("sections") String sectionsJson,                    // JSON
            @RequestPart(value = "videoFiles", required = false) List<MultipartFile> videoFiles,

            @RequestParam(value = "attachmentsInfo", required = false) String attachmentsInfo,
            @RequestPart(value = "attachmentFiles", required = false) List<MultipartFile> attachmentFiles,

            @RequestParam(value = "chapterExerciseSets", required = false) String chapterExerciseSetsJson,
            @RequestPart(value = "chapterExcelFiles", required = false) List<MultipartFile> chapterExcelFiles,

            @RequestParam(value = "endExerciseSet", required = false) String endExerciseSetJson,
            @RequestPart(value = "endExcelFile", required = false) MultipartFile endExcelFile) {

        try {
            CourseCreateRequest request = new CourseCreateRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setSubject(subject);
            request.setDifficulty(difficulty);
            request.setStatus(status);
            request.setCoverImage(coverImage);
            request.setAttachmentsInfo(attachmentsInfo);

            // 解析 JSON（使用 FastJSON2，与您现有代码风格一致）
            request.setSections(com.alibaba.fastjson2.JSON.parseArray(sectionsJson, CourseCreateRequest.CourseSectionItem.class));

            if (chapterExerciseSetsJson != null) {
                request.setChapterExerciseSets(com.alibaba.fastjson2.JSON.parseArray(chapterExerciseSetsJson, CourseCreateRequest.ChapterExerciseSetItem.class));
            }
            if (endExerciseSetJson != null) {
                request.setEndExerciseSet(com.alibaba.fastjson2.JSON.parseObject(endExerciseSetJson, CourseCreateRequest.EndExerciseSetItem.class));
            }

            // 手动关联文件（按顺序）
            if (videoFiles != null) {
                // 后续在 Service 中按顺序匹配 videoFiles 与 sections
            }
            if (attachmentFiles != null) {
                // 后续在 Service 中根据 attachmentsInfo 匹配
            }

            Long resourceId = teacherCourseService.createFullCourse(request, videoFiles, attachmentFiles, chapterExcelFiles, endExcelFile);

            Result<Long> result = Result.success(resourceId);
            result.setMsg("课程创建成功！");
            return result;

        } catch (Exception e) {
            log.error("创建课程失败", e);
            return Result.error("创建课程失败：" + e.getMessage());
        }
    }
}