package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.mapper.UserSimilarityMapper;
import com.example.onlinelearning.service.UserSimilarityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

@Slf4j
@Service
public class UserSimilarityServiceImpl implements UserSimilarityService {

    @Resource
    private UserSimilarityMapper userSimilarityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refresh(Integer windowDays) {
        int wd = windowDays == null || windowDays <= 0 ? 30 : windowDays;
        userSimilarityMapper.deleteByWindowDays(wd);
        int rows = userSimilarityMapper.refreshSimilarity(wd);
        log.info("刷新 user_similarity 完成，windowDays={}, rows={}", wd, rows);
        return rows;
    }
}

