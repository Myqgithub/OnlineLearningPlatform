package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.response.RecommendResourceItem;
import com.example.onlinelearning.dto.response.RecommendResourceResponse;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.RecommendationService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/recommend")
public class RecommendationController {

    @Resource
    private RecommendationService recommendationService;

    @GetMapping("/resource")
    public Result<List<RecommendResourceItem>> recommendResources(@RequestParam(value = "size", required = false) Integer size) {
        Integer userId = getCurrentUserId();
        List<RecommendResourceItem> list = recommendationService.recommendResourcesForUser(userId, size);
        return Result.success(list);
    }

    /**
     * v2：返回 requestId，便于前端曝光日志串联评估
     */
    @GetMapping("/resource/v2")
    public Result<RecommendResourceResponse> recommendResourcesV2(@RequestParam(value = "size", required = false) Integer size) {
        Integer userId = getCurrentUserId();
        List<RecommendResourceItem> list = recommendationService.recommendResourcesForUser(userId, size);
        RecommendResourceResponse resp = new RecommendResourceResponse();
        resp.setRequestId(UUID.randomUUID().toString());
        resp.setItems(list);
        return Result.success(resp);
    }

    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        return securityUser.getUserId();
    }
}

