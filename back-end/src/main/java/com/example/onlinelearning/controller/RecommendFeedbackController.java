package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.RecommendFeedbackRequest;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.RecommendFeedbackService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;

@RestController
@RequestMapping("/api/recommend")
public class RecommendFeedbackController {

    @Resource
    private RecommendFeedbackService recommendFeedbackService;

    @PostMapping("/feedback")
    public Result<?> feedback(@RequestBody RecommendFeedbackRequest req) {
        Integer userId = getCurrentUserId();
        if (req == null || req.getResourceId() == null || req.getAction() == null) {
            return Result.error("参数错误");
        }

        String action = req.getAction().trim().toUpperCase();
        if (!("LIKE".equals(action) || "DISLIKE".equals(action) || "LEARNED".equals(action))) {
            return Result.error("action仅支持LIKE/DISLIKE/LEARNED");
        }

        recommendFeedbackService.record(userId, req.getResourceId(), action, req.getScene(), req.getRequestId());
        return Result.success("ok");
    }

    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        return securityUser.getUserId();
    }
}

