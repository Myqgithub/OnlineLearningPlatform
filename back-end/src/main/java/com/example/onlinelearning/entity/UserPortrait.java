package com.example.onlinelearning.entity;

import java.time.LocalDateTime;

public class UserPortrait {
    private Integer userId;
    private String portraitJson;
    private LocalDateTime updatedAt;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getPortraitJson() {
        return portraitJson;
    }

    public void setPortraitJson(String portraitJson) {
        this.portraitJson = portraitJson;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

