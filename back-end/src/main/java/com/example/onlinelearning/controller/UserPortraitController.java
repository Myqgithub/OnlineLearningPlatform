package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.response.UserPortraitResponse;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.UserPortraitService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/user-portrait")
public class UserPortraitController {

    @Resource
    private UserPortraitService userPortraitService;

    @PostMapping("/refresh")
    public Result<?> refresh() {
        Integer userId = getCurrentUserId();
        userPortraitService.updatePortraitForUser(userId);
        return Result.success("ok");
    }

    @GetMapping("/me")
    public Result<UserPortraitResponse> me() {
        Integer userId = getCurrentUserId();
        UserPortraitResponse resp = userPortraitService.getPortraitForUser(userId);
        return Result.success(resp);
    }

    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        return securityUser.getUserId();
    }
}

