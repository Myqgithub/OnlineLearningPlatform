package com.example.onlinelearning.dto.response;

import java.util.List;

public class StudentPreferenceDetailResponse {

    private String status;
    private String grade;
    private String subjectSelectionType;
    private List<String> selectedSubjects;
    private String basicLevel;
    private List<String> preferredResourceTypes;
    private List<String> preferredQuestionTypes;
    private String studyHabit;
    private String activeTimeSlot;
    private String avgDailyDuration;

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

    public List<String> getSelectedSubjects() {
        return selectedSubjects;
    }

    public void setSelectedSubjects(List<String> selectedSubjects) {
        this.selectedSubjects = selectedSubjects;
    }

    public String getBasicLevel() {
        return basicLevel;
    }

    public void setBasicLevel(String basicLevel) {
        this.basicLevel = basicLevel;
    }

    public List<String> getPreferredResourceTypes() {
        return preferredResourceTypes;
    }

    public void setPreferredResourceTypes(List<String> preferredResourceTypes) {
        this.preferredResourceTypes = preferredResourceTypes;
    }

    public List<String> getPreferredQuestionTypes() {
        return preferredQuestionTypes;
    }

    public void setPreferredQuestionTypes(List<String> preferredQuestionTypes) {
        this.preferredQuestionTypes = preferredQuestionTypes;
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
}
