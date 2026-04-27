package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.TeacherUpdateInfoRequest;
import com.example.onlinelearning.dto.response.TeacherLoadInfoResponse;
import com.example.onlinelearning.entity.Teacher;

public interface TeacherService {

    Teacher getTeacherByUserId(Integer userId);

    TeacherLoadInfoResponse getTeacherLoadInfo(Integer userId);

    void updateTeacherInfo(Integer userId, TeacherUpdateInfoRequest request);
}