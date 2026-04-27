package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.UserBehaviorEvent;
import com.example.onlinelearning.entity.UserStudyDurationDaily;
import com.example.onlinelearning.dto.request.UserBehaviorImpressionRequest;
import com.example.onlinelearning.mapper.UserBehaviorEventMapper;
import com.example.onlinelearning.mapper.UserStudyDurationDailyMapper;
import com.example.onlinelearning.service.UserBehaviorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Calendar;
import java.util.Date;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserBehaviorServiceImpl implements UserBehaviorService {

    @Resource
    private UserBehaviorEventMapper userBehaviorEventMapper;

    @Resource
    private UserStudyDurationDailyMapper userStudyDurationDailyMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    public void recordView(Integer userId, Long resourceId, String resourceType, String page) {
        UserBehaviorEvent event = new UserBehaviorEvent();
        event.setUserId(userId);
        event.setResourceId(resourceId);
        event.setResourceType(resourceType);
        event.setAction("VIEW");
        event.setPage(page);
        userBehaviorEventMapper.insert(event);
    }

    @Override
    public int addStudySeconds(Integer userId, Long resourceId, String resourceType, Integer seconds, Long sectionId) {
        int safeSeconds = normalizeSeconds(seconds);
        if (safeSeconds <= 0) {
            return getTodayStudySeconds(userId, resourceId, resourceType);
        }

        Date today = todayDateOnly();
        userStudyDurationDailyMapper.upsertAddSeconds(userId, resourceId, resourceType, today, safeSeconds);

        UserBehaviorEvent event = new UserBehaviorEvent();
        event.setUserId(userId);
        event.setResourceId(resourceId);
        event.setResourceType(resourceType);
        event.setAction("STUDY_HEARTBEAT");
        event.setDurationSeconds(safeSeconds);
        event.setSectionId(sectionId);
        userBehaviorEventMapper.insert(event);

        return getTodayStudySeconds(userId, resourceId, resourceType);
    }

    @Override
    public Integer getTodayStudySeconds(Integer userId, Long resourceId, String resourceType) {
        Date today = todayDateOnly();
        UserStudyDurationDaily row = userStudyDurationDailyMapper.selectOne(userId, resourceId, resourceType, today);
        return row == null ? 0 : (row.getDurationSeconds() == null ? 0 : row.getDurationSeconds());
    }

    @Override
    public void recordSearch(Integer userId, String keyword, String filtersJson, Integer resultCount) {
        UserBehaviorEvent event = new UserBehaviorEvent();
        event.setUserId(userId);
        event.setResourceId(0L);
        event.setResourceType("resource");
        event.setAction("SEARCH");
        event.setKeyword(keyword);
        event.setFiltersJson(filtersJson);
        event.setDurationSeconds(resultCount);
        userBehaviorEventMapper.insert(event);
    }

    @Override
    public void recordImpressions(Integer userId, String scene, String page, String requestId,
                                  List<UserBehaviorImpressionRequest.Item> items) {
        if (items == null || items.isEmpty()) return;

        List<UserBehaviorEvent> rows = new ArrayList<>();
        for (UserBehaviorImpressionRequest.Item it : items) {
            if (it == null || it.getResourceId() == null) continue;

            Map<String, Object> ctx = new LinkedHashMap<>();
            ctx.put("scene", scene);
            ctx.put("page", page);
            ctx.put("requestId", requestId);
            ctx.put("position", it.getPosition());

            String ctxJson;
            try {
                ctxJson = objectMapper.writeValueAsString(ctx);
            } catch (Exception e) {
                ctxJson = null;
            }

            UserBehaviorEvent event = new UserBehaviorEvent();
            event.setUserId(userId);
            event.setResourceId(it.getResourceId());
            event.setResourceType(it.getResourceType() == null ? "resource" : it.getResourceType());
            event.setAction("IMPRESSION");
            event.setPage(page);
            event.setFiltersJson(ctxJson);
            rows.add(event);
        }

        if (!rows.isEmpty()) {
            userBehaviorEventMapper.insertBatch(rows);
        }
    }

    private int normalizeSeconds(Integer seconds) {
        if (seconds == null) return 0;
        if (seconds <= 0) return 0;
        if (seconds > 60) return 60;
        return seconds;
    }

    private Date todayDateOnly() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }
}

