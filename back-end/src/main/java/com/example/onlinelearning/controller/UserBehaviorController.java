package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.UserBehaviorImpressionRequest;
import com.example.onlinelearning.dto.request.UserBehaviorSearchRequest;
import com.example.onlinelearning.dto.request.UserBehaviorStudyHeartbeatRequest;
import com.example.onlinelearning.dto.request.UserBehaviorViewRequest;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.UserBehaviorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user-behavior")
public class UserBehaviorController {

    @Resource
    private UserBehaviorService userBehaviorService;

    @PostMapping("/view")
    public Result<?> recordView(@RequestBody UserBehaviorViewRequest req) {
        Integer userId = getCurrentUserId();
        if (req == null || req.getResourceId() == null || req.getResourceType() == null) {
            return Result.error("参数错误");
        }
        userBehaviorService.recordView(userId, req.getResourceId(), req.getResourceType(), req.getPage());
        return Result.success("ok");
    }

    @PostMapping("/study/heartbeat")
    public Result<?> studyHeartbeat(@RequestBody UserBehaviorStudyHeartbeatRequest req) {
        Integer userId = getCurrentUserId();
        if (req == null || req.getResourceId() == null || req.getResourceType() == null) {
            return Result.error("参数错误");
        }

        int todaySeconds = userBehaviorService.addStudySeconds(
                userId,
                req.getResourceId(),
                req.getResourceType(),
                req.getSeconds(),
                req.getSectionId()
        );

        Map<String, Object> data = new HashMap<>();
        data.put("todayStudySeconds", todaySeconds);
        return Result.success(data);
    }

    @GetMapping("/study/today")
    public Result<?> getToday(@RequestParam("resourceId") Long resourceId,
                              @RequestParam("resourceType") String resourceType) {
        Integer userId = getCurrentUserId();
        Integer seconds = userBehaviorService.getTodayStudySeconds(userId, resourceId, resourceType);
        Map<String, Object> data = new HashMap<>();
        data.put("todayStudySeconds", seconds);
        return Result.success(data);
    }

    @PostMapping("/search")
    public Result<?> recordSearch(@RequestBody UserBehaviorSearchRequest req) {
        Integer userId = getCurrentUserId();
        if (req == null) {
            return Result.error("参数错误");
        }

        String keyword = req.getKeyword() == null ? "" : req.getKeyword().trim();
        if (keyword.isEmpty() && req.getSubject() == null && (req.getOrder() == null || req.getOrder() == 0)) {
            return Result.success("skip");
        }

        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("subject", req.getSubject());
        filters.put("order", req.getOrder());
        filters.put("page", req.getPage());
        filters.put("size", req.getSize());

        String filtersJson;
        try {
            filtersJson = new ObjectMapper().writeValueAsString(filters);
        } catch (Exception e) {
            filtersJson = null;
        }

        userBehaviorService.recordSearch(userId, keyword, filtersJson, req.getResultCount());
        return Result.success("ok");
    }

    @PostMapping("/impression")
    public Result<?> recordImpression(@RequestBody UserBehaviorImpressionRequest req) {
        Integer userId = getCurrentUserId();
        if (req == null || req.getItems() == null || req.getItems().isEmpty()) {
            return Result.success("skip");
        }
        userBehaviorService.recordImpressions(userId, req.getScene(), req.getPage(), req.getRequestId(), req.getItems());
        return Result.success("ok");
    }

    private Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        return securityUser.getUserId();
    }
}

