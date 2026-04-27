package com.example.onlinelearning.task;

import com.example.onlinelearning.service.UserResourceInteractionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

@Slf4j
@Component
public class UserResourceInteractionRefreshTask {

    @Resource
    private UserResourceInteractionService userResourceInteractionService;

    /**
     * 每30分钟刷新一次近30天交互汇总（推荐MVP）。
     * 后续可根据数据量调整频率或拆为增量刷新。
     */
    @Scheduled(cron = "0 */30 * * * ?")
    public void refresh30DaysWindow() {
        try {
            userResourceInteractionService.refreshWindow(30, 60);
        } catch (Exception e) {
            log.error("刷新 user_resource_interaction 失败", e);
        }
    }
}

