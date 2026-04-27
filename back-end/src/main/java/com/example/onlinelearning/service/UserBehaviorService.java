package com.example.onlinelearning.service;

public interface UserBehaviorService {
    void recordView(Integer userId, Long resourceId, String resourceType, String page);

    int addStudySeconds(Integer userId, Long resourceId, String resourceType, Integer seconds, Long sectionId);

    Integer getTodayStudySeconds(Integer userId, Long resourceId, String resourceType);

    void recordSearch(Integer userId, String keyword, String filtersJson, Integer resultCount);

    void recordImpressions(Integer userId, String scene, String page, String requestId,
                           java.util.List<com.example.onlinelearning.dto.request.UserBehaviorImpressionRequest.Item> items);
}

