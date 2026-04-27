package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.FindBackRequest;
import com.example.onlinelearning.dto.request.LoginRequest;
import com.example.onlinelearning.dto.request.StudentRegisterRequest;
import com.example.onlinelearning.dto.request.TeacherRegisterRequest;
import com.example.onlinelearning.dto.response.LoginResponse;
import com.example.onlinelearning.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody LoginRequest loginRequest,
                        HttpServletRequest httpRequest) {

        LoginResponse response = authService.login(loginRequest, httpRequest);

        return Result.success(response);
    }

    @PostMapping("/register/teacher")
    public Result<Integer> teacherRegister(@RequestBody TeacherRegisterRequest registerRequest,
                                                  HttpServletRequest httpRequest) {
        Integer userId = authService.teacherRegister(registerRequest, httpRequest);
        return Result.success(userId);
    }

    @PostMapping("/register/student")
    public Result<Integer> studentRegister(@RequestBody StudentRegisterRequest registerRequest,
                                           HttpServletRequest httpRequest) {
        Integer userId = authService.studentRegister(registerRequest, httpRequest);
        return Result.success(userId);
    }

    @PostMapping("/findback")
    public Result<Integer> findBack(@RequestBody FindBackRequest findBackRequest,
                                           HttpServletRequest httpRequest) {
        Integer userId = authService.findBack(findBackRequest, httpRequest);
        return Result.success(userId);
    }
}