package com.example.onlinelearning.entity;

import java.util.Date;

public class ResourceSimilarity {
    private Long id;
    private Long resourceIdA;
    private Long resourceIdB;
    private Integer windowDays;
    private Double similarity;
    private Integer coUsers;
    private Integer usersA;
    private Integer usersB;
    private Date updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getResourceIdA() {
        return resourceIdA;
    }

    public void setResourceIdA(Long resourceIdA) {
        this.resourceIdA = resourceIdA;
    }

    public Long getResourceIdB() {
        return resourceIdB;
    }

    public void setResourceIdB(Long resourceIdB) {
        this.resourceIdB = resourceIdB;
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

    public Integer getCoUsers() {
        return coUsers;
    }

    public void setCoUsers(Integer coUsers) {
        this.coUsers = coUsers;
    }

    public Integer getUsersA() {
        return usersA;
    }

    public void setUsersA(Integer usersA) {
        this.usersA = usersA;
    }

    public Integer getUsersB() {
        return usersB;
    }

    public void setUsersB(Integer usersB) {
        this.usersB = usersB;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }
}

