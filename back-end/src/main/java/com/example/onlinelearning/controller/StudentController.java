package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.StudentPreferenceSubmitRequest;
import com.example.onlinelearning.dto.request.StudentUpdateInfoRequest;
import com.example.onlinelearning.dto.response.StudentPreferenceDetailResponse;
import com.example.onlinelearning.dto.response.StudentLoadInfoResponse;
import com.example.onlinelearning.dto.response.StudentPreferenceStatusResponse;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.StudentPreferenceProfileService;
import com.example.onlinelearning.service.StudentService;
import jakarta.annotation.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    @Resource
    private StudentService studentService;

    @Resource
    private StudentPreferenceProfileService studentPreferenceProfileService;

    @GetMapping("/loadInfo")
    public Result<StudentLoadInfoResponse> loadStudentInfo(){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        StudentLoadInfoResponse info = studentService.getStudentLoadInfo(userId);

        return Result.success(info);
    }

    @PostMapping("/updateInfo")
    public Result<String> updateStudentInfo(@RequestBody StudentUpdateInfoRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        studentService.updateStudentInfo(userId, request);

        return Result.success("个人信息更新成功");
    }

    @GetMapping("/preference/status")
    public Result<StudentPreferenceStatusResponse> getPreferenceStatus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        StudentPreferenceStatusResponse response = studentPreferenceProfileService.getPreferenceStatus(userId);
        return Result.success(response);
    }

    @GetMapping("/preference/detail")
    public Result<StudentPreferenceDetailResponse> getPreferenceDetail() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        StudentPreferenceDetailResponse response = studentPreferenceProfileService.getPreferenceDetail(userId);
        return Result.success(response);
    }

    @PostMapping("/preference/submit")
    public Result<String> submitPreference(@RequestBody StudentPreferenceSubmitRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        studentPreferenceProfileService.submitPreference(userId, request);
        return Result.success("学习偏好保存成功");
    }
}
