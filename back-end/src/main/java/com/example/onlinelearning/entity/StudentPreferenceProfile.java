package com.example.onlinelearning.entity;

import java.time.LocalDateTime;

public class StudentPreferenceProfile {

    private Integer id;
    private Integer userId;
    private String status;
    private String grade;
    private String subjectSelectionType;
    private String selectedSubjectsJson;
    private String basicLevel;
    private String preferredResourceTypesJson;
    private String preferredQuestionTypesJson;
    private String studyHabit;
    private String activeTimeSlot;
    private String avgDailyDuration;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getGrade() {
        return grade;
    }

    public void setGrade(String grade) {
        this.grade = grade;
    }

    public String getSubjectSelectionType() {
        return subjectSelectionType;
    }

    public void setSubjectSelectionType(String subjectSelectionType) {
        this.subjectSelectionType = subjectSelectionType;
    }

    public String getSelectedSubjectsJson() {
        return selectedSubjectsJson;
    }

    public void setSelectedSubjectsJson(String selectedSubjectsJson) {
        this.selectedSubjectsJson = selectedSubjectsJson;
    }

    public String getBasicLevel() {
        return basicLevel;
    }

    public void setBasicLevel(String basicLevel) {
        this.basicLevel = basicLevel;
    }

    public String getPreferredResourceTypesJson() {
        return preferredResourceTypesJson;
    }

    public void setPreferredResourceTypesJson(String preferredResourceTypesJson) {
        this.preferredResourceTypesJson = preferredResourceTypesJson;
    }

    public String getPreferredQuestionTypesJson() {
        return preferredQuestionTypesJson;
    }

    public void setPreferredQuestionTypesJson(String preferredQuestionTypesJson) {
        this.preferredQuestionTypesJson = preferredQuestionTypesJson;
    }

    public String getStudyHabit() {
        return studyHabit;
    }

    public void setStudyHabit(String studyHabit) {
        this.studyHabit = studyHabit;
    }

    public String getActiveTimeSlot() {
        return activeTimeSlot;
    }

    public void setActiveTimeSlot(String activeTimeSlot) {
        this.activeTimeSlot = activeTimeSlot;
    }

    public String getAvgDailyDuration() {
        return avgDailyDuration;
    }

    public void setAvgDailyDuration(String avgDailyDuration) {
        this.avgDailyDuration = avgDailyDuration;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
