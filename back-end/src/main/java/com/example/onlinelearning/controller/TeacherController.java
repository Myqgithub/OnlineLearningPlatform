package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.TeacherUpdateInfoRequest;
import com.example.onlinelearning.dto.response.TeacherLoadInfoResponse;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.TeacherService;
import jakarta.annotation.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher")
public class TeacherController {

    @Resource
    private TeacherService teacherService;

    @GetMapping("/loadInfo")
    public Result<TeacherLoadInfoResponse> loadTeacherInfo() {
        // 从 SecurityContext 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        // 调用 service 获取教师信息
        TeacherLoadInfoResponse info = teacherService.getTeacherLoadInfo(userId);

        return Result.success(info);
    }

    @PostMapping("/updateInfo")
    public Result<String> updateTeacherInfo(@RequestBody TeacherUpdateInfoRequest request) {
        // 从 SecurityContext 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        // 调用 service 更新
        teacherService.updateTeacherInfo(userId, request);

        return Result.success("个人信息更新成功");
    }
}
