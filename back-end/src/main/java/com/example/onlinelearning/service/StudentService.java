package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.StudentUpdateInfoRequest;
import com.example.onlinelearning.dto.response.StudentLoadInfoResponse;

public interface StudentService {

    StudentLoadInfoResponse  getStudentLoadInfo(Integer userId);

    void updateStudentInfo(Integer userId, StudentUpdateInfoRequest request);
}
