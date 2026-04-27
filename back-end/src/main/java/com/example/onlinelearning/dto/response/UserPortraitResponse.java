package com.example.onlinelearning.dto.response;

import java.util.List;
import java.util.Map;

public class UserPortraitResponse {
    private Integer userId;
    private List<Map<String, Object>> topSubjects;
    private List<Map<String, Object>> topResourceTypes;
    private List<Map<String, Object>> topQuestionTypes;
    private Map<String, Object> explicit;
    private Map<String, Object> implicit;
    private String updatedAt;

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public List<Map<String, Object>> getTopSubjects() {
        return topSubjects;
    }

    public void setTopSubjects(List<Map<String, Object>> topSubjects) {
        this.topSubjects = topSubjects;
    }

    public List<Map<String, Object>> getTopResourceTypes() {
        return topResourceTypes;
    }

    public void setTopResourceTypes(List<Map<String, Object>> topResourceTypes) {
        this.topResourceTypes = topResourceTypes;
    }

    public List<Map<String, Object>> getTopQuestionTypes() {
        return topQuestionTypes;
    }

    public void setTopQuestionTypes(List<Map<String, Object>> topQuestionTypes) {
        this.topQuestionTypes = topQuestionTypes;
    }

    public Map<String, Object> getExplicit() {
        return explicit;
    }

    public void setExplicit(Map<String, Object> explicit) {
        this.explicit = explicit;
    }

    public Map<String, Object> getImplicit() {
        return implicit;
    }

    public void setImplicit(Map<String, Object> implicit) {
        this.implicit = implicit;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }
}

