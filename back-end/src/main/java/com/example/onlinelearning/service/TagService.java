package com.example.onlinelearning.service;

import com.example.onlinelearning.entity.Tag;
import java.util.List;

public interface TagService {

    Tag createTag(Tag tag);

    Tag getTagById(Long tagId);

    Tag getTagByName(String tagName);

    List<Tag> getAllTags();

    List<Tag> getTagsByType(String tagType);

    int updateTag(Tag tag);

    int deleteTag(Long tagId);
}