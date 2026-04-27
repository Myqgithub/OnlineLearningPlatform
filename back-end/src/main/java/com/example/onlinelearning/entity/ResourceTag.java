package com.example.onlinelearning.entity;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ResourceTag {

    private Long resourceId;
    private Long tagId;


    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }
}