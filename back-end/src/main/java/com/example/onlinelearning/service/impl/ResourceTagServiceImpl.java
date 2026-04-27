package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.ResourceTag;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.ResourceTagMapper;
import com.example.onlinelearning.service.ResourceTagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class ResourceTagServiceImpl implements ResourceTagService {

    @Autowired
    private ResourceTagMapper resourceTagMapper;

    @Override
    @Transactional
    public int addTagsToResource(Long resourceId, List<Long> tagIds) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        if (tagIds == null || tagIds.isEmpty()) {
            return 0;
        }

        // 先删除原有标签
        resourceTagMapper.deleteByResourceId(resourceId);

        // 批量插入新标签
        List<ResourceTag> list = new ArrayList<>();
        for (Long tagId : tagIds) {
            ResourceTag rt = new ResourceTag();
            rt.setResourceId(resourceId);
            rt.setTagId(tagId);
            list.add(rt);
        }

        log.info("为资源 {} 添加 {} 个标签", resourceId, list.size());
        return resourceTagMapper.batchInsert(list);
    }

    @Override
    @Transactional
    public int removeAllTagsFromResource(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        return resourceTagMapper.deleteByResourceId(resourceId);
    }

    @Override
    public List<ResourceTag> getTagsByResourceId(Long resourceId) {
        if (resourceId == null) {
            throw new BusinessException(400, "资源ID不能为空");
        }
        return resourceTagMapper.selectByResourceId(resourceId);
    }

    @Override
    public List<ResourceTag> getResourcesByTagId(Long tagId) {
        if (tagId == null) {
            throw new BusinessException(400, "标签ID不能为空");
        }
        return resourceTagMapper.selectByTagId(tagId);
    }
}