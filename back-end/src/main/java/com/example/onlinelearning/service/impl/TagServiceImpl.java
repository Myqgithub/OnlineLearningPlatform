package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.Tag;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.TagMapper;
import com.example.onlinelearning.service.TagService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
public class TagServiceImpl implements TagService {

    @Autowired
    private TagMapper tagMapper;

    @Override
    @Transactional
    public Tag createTag(Tag tag) {
        if (tag == null || tag.getTagName() == null) {
            throw new BusinessException(400, "标签名称不能为空");
        }
        log.info("创建标签: {}", tag.getTagName());
        tagMapper.insertSelective(tag);
        return tagMapper.selectByTagName(tag.getTagName());
    }

    @Override
    public Tag getTagById(Long tagId) {
        if (tagId == null) {
            throw new BusinessException(400, "标签ID不能为空");
        }
        return tagMapper.selectByPrimaryKey(tagId);
    }

    @Override
    public Tag getTagByName(String tagName) {
        if (tagName == null || tagName.trim().isEmpty()) {
            throw new BusinessException(400, "标签名称不能为空");
        }
        return tagMapper.selectByTagName(tagName);
    }

    @Override
    public List<Tag> getAllTags() {
        return tagMapper.selectAll();
    }

    @Override
    public List<Tag> getTagsByType(String tagType) {
        return tagMapper.selectByTagType(tagType);
    }

    @Override
    @Transactional
    public int updateTag(Tag tag) {
        if (tag == null || tag.getTagId() == null) {
            throw new BusinessException(400, "标签ID不能为空");
        }
        return tagMapper.updateByPrimaryKeySelective(tag);
    }

    @Override
    @Transactional
    public int deleteTag(Long tagId) {
        if (tagId == null) {
            throw new BusinessException(400, "标签ID不能为空");
        }
        return tagMapper.deleteByPrimaryKey(tagId);
    }
}