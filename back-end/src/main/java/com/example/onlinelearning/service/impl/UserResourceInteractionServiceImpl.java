package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.mapper.UserResourceInteractionMapper;
import com.example.onlinelearning.service.UserResourceInteractionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

@Slf4j
@Service
public class UserResourceInteractionServiceImpl implements UserResourceInteractionService {

    @Resource
    private UserResourceInteractionMapper userResourceInteractionMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refreshWindow(Integer windowDays, Integer positiveStudySecondsThreshold) {
        int wd = windowDays == null || windowDays <= 0 ? 30 : windowDays;
        int threshold = positiveStudySecondsThreshold == null || positiveStudySecondsThreshold <= 0 ? 60 : positiveStudySecondsThreshold;
        int rows = userResourceInteractionMapper.refreshWindow(wd, threshold);
        log.info("刷新 user_resource_interaction 完成，windowDays={}, rows={}", wd, rows);
        return rows;
    }
}

