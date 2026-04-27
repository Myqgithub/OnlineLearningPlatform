package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.CourseCreateRequest;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 教师课程（Course 类型资源）服务接口
 */
public interface TeacherCourseService {

    /**
     * 创建完整的 Course 资源（包含章节、附件、章节练习、结课测试）
     *
     * @param request           课程请求 DTO
     * @param videoFiles        所有章节视频文件（按顺序）
     * @param attachmentFiles   所有章节附件文件
     * @param chapterExcelFiles 章节练习的 Excel 文件列表
     * @param endExcelFile      结课测试的 Excel 文件（可选）
     * @return 创建成功的 learning_resource 的 resourceId
     */
    Long createFullCourse(CourseCreateRequest request,
                          List<MultipartFile> videoFiles,
                          List<MultipartFile> attachmentFiles,
                          List<MultipartFile> chapterExcelFiles,
                          MultipartFile endExcelFile);
}