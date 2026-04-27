package com.example.onlinelearning.entity;

import java.util.Date;

public class UserSimilarity {
    private Long id;
    private Integer userIdA;
    private Integer userIdB;
    private Integer windowDays;
    private Double similarity;
    private Integer coResources;
    private Integer resourcesA;
    private Integer resourcesB;
    private Date updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getUserIdA() {
        return userIdA;
    }

    public void setUserIdA(Integer userIdA) {
        this.userIdA = userIdA;
    }

    public Integer getUserIdB() {
        return userIdB;
    }

    public void setUserIdB(Integer userIdB) {
        this.userIdB = userIdB;
    }

    public Integer getWindowDays() {
        return windowDays;
    }

    public void setWindowDays(Integer windowDays) {
        this.windowDays = windowDays;
    }

    public Double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(Double similarity) {
        this.similarity = similarity;
    }

    public Integer getCoResources() {
        return coResources;
    }

    public void setCoResources(Integer coResources) {
        this.coResources = coResources;
    }

    public Integer getResourcesA() {
        return resourcesA;
    }

    public void setResourcesA(Integer resourcesA) {
        this.resourcesA = resourcesA;
    }

    public Integer getResourcesB() {
        return resourcesB;
    }

    public void setResourcesB(Integer resourcesB) {
        this.resourcesB = resourcesB;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}

