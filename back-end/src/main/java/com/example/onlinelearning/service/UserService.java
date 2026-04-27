package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.*;
import jakarta.servlet.http.HttpServletRequest;

public interface UserService {

    int updatePassword(UserUpdatePasswordRequest updateRequest, HttpServletRequest httpRequest);

}