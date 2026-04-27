package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.response.RecommendResourceItem;

import java.util.List;

public interface RecommendationService {
    List<RecommendResourceItem> recommendResourcesForUser(Integer userId, Integer size);
}

