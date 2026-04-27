package com.example.onlinelearning.task;

import com.example.onlinelearning.service.UserSimilarityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Slf4j
@Component
public class UserSimilarityRefreshTask {

    @Resource
    private UserSimilarityService userSimilarityService;

    /**
     * 每60分钟刷新一次用户相似度（依赖 user_resource_interaction 已刷新）。
     */
    @Scheduled(cron = "0 10 */1 * * ?")
    public void refresh30DaysWindow() {
        try {
            userSimilarityService.refresh(30);
        } catch (Exception e) {
            log.error("刷新 user_similarity 失败", e);
        }
    }
}

