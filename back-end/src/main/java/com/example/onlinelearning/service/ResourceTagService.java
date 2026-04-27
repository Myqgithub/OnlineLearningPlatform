package com.example.onlinelearning.service;

import com.example.onlinelearning.entity.ResourceTag;
import java.util.List;

public interface ResourceTagService {

    int addTagsToResource(Long resourceId, List<Long> tagIds);

    int removeAllTagsFromResource(Long resourceId);

    List<ResourceTag> getTagsByResourceId(Long resourceId);

    List<ResourceTag> getResourcesByTagId(Long tagId);
}