package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.mapper.RecommendFeedbackMapper;
import com.example.onlinelearning.service.RecommendFeedbackService;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;

@Service
public class RecommendFeedbackServiceImpl implements RecommendFeedbackService {

    @Resource
    private RecommendFeedbackMapper recommendFeedbackMapper;

    @Override
    public void record(Integer userId, Long resourceId, String action, String scene, String requestId) {
        if (userId == null || resourceId == null || action == null || action.trim().isEmpty()) return;
        recommendFeedbackMapper.upsert(userId, resourceId, action.trim().toUpperCase(), scene, requestId);
    }

    @Override
    public List<Long> listDislikedResourceIds(Integer userId, Integer days, Integer limit) {
        if (userId == null) return Collections.emptyList();
        int d = (days == null || days <= 0) ? 30 : Math.min(days, 365);
        int l = (limit == null || limit <= 0) ? 200 : Math.min(limit, 2000);
        return recommendFeedbackMapper.listResourceIdsByAction(userId, "DISLIKE", d, l);
    }
}

