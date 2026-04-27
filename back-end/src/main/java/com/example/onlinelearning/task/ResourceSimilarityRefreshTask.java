package com.example.onlinelearning.task;

import com.example.onlinelearning.service.ResourceSimilarityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Slf4j
@Component
public class ResourceSimilarityRefreshTask {

    @Resource
    private ResourceSimilarityService resourceSimilarityService;

    /**
     * 每60分钟刷新一次资源相似度（依赖 user_resource_interaction 已刷新）。
     */
    @Scheduled(cron = "0 0 */1 * * ?")
    public void refresh30DaysWindow() {
        try {
            resourceSimilarityService.refresh(30);
        } catch (Exception e) {
            log.error("刷新 resource_similarity 失败", e);
        }
    }
}

