package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.mapper.ResourceSimilarityMapper;
import com.example.onlinelearning.service.ResourceSimilarityService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;

@Slf4j
@Service
public class ResourceSimilarityServiceImpl implements ResourceSimilarityService {

    @Resource
    private ResourceSimilarityMapper resourceSimilarityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int refresh(Integer windowDays) {
        int wd = windowDays == null || windowDays <= 0 ? 30 : windowDays;
        resourceSimilarityMapper.deleteByWindowDays(wd);
        int rows = resourceSimilarityMapper.refreshSimilarity(wd);
        log.info("刷新 resource_similarity 完成，windowDays={}, rows={}", wd, rows);
        return rows;
    }
}

