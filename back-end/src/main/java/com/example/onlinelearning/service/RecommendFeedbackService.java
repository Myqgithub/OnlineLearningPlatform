package com.example.onlinelearning.service;

import java.util.List;

public interface RecommendFeedbackService {
    void record(Integer userId, Long resourceId, String action, String scene, String requestId);

    List<Long> listDislikedResourceIds(Integer userId, Integer days, Integer limit);
}

