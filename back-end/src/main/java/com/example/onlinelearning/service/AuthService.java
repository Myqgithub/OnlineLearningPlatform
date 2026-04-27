package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.FindBackRequest;
import com.example.onlinelearning.dto.request.LoginRequest;
import com.example.onlinelearning.dto.request.StudentRegisterRequest;
import com.example.onlinelearning.dto.request.TeacherRegisterRequest;
import com.example.onlinelearning.dto.response.LoginResponse;
import jakarta.servlet.http.HttpServletRequest;

public interface AuthService {

    LoginResponse login(LoginRequest loginRequest, HttpServletRequest httpRequest);

    int teacherRegister(TeacherRegisterRequest registerRequest, HttpServletRequest httpRequest);

    int studentRegister(StudentRegisterRequest registerRequest, HttpServletRequest httpRequest);

    int findBack(FindBackRequest findBackRequest, HttpServletRequest httpRequest);

}