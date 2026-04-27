package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.service.StudentTeacherService;
import com.example.onlinelearning.vo.StudentTeacherDetailVO;
import com.example.onlinelearning.vo.StudentTeacherVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 学生端 - 教师中心控制器
 * 接口路径统一使用 /api/student/teacher/
 */
@Slf4j
@RestController
@RequestMapping("/api/student/teacher")
public class StudentTeacherController {

    @Autowired
    private StudentTeacherService studentTeacherService;

    /**
     * 获取教师列表（支持关键词搜索 + 分页）
     * 分页方式与 ResourceCenter.vue 完全一致
     */
    @GetMapping("/list")
    public Result<?> list(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {

        log.info("学生端查询教师列表: keyword={}, page={}, size={}", keyword, page, size);

        Map<String, Object> resultMap = studentTeacherService.listTeachers(keyword, page, size);

        return Result.success(resultMap);
    }

    /**
     * 获取教师详情（学生端）
     */
    @GetMapping("/detail/{userId}")
    public Result<?> detail(
            @PathVariable Integer userId,
            @RequestParam(value = "page", defaultValue = "1") Integer page,
            @RequestParam(value = "size", defaultValue = "10") Integer size) {

        // 传参增加 page 和 size
        StudentTeacherDetailVO teacherDetail = studentTeacherService.getTeacherDetailWithResources(userId, page, size);

        if (teacherDetail == null) {
            return Result.error(404, "教师不存在");
        }
        return Result.success(teacherDetail);
    }
}