package com.example.onlinelearning.vo;

import com.example.onlinelearning.entity.Exercise;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class ExerciseSetDetailVO {

    private Long setId;
    private String title;
    private String description;
    private Integer totalScore;
    private Integer durationMinutes;
    private Integer passScore;
    private List<Exercise> exercises;   // 直接复用你已有的 Exercise 实体

    // ==================== Getter & Setter (IDEA 生成) ====================
    public Long getSetId() { return setId; }
    public void setSetId(Long setId) { this.setId = setId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }

    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

    public Integer getPassScore() { return passScore; }
    public void setPassScore(Integer passScore) { this.passScore = passScore; }

    public List<Exercise> getExercises() { return exercises; }
    public void setExercises(List<Exercise> exercises) { this.exercises = exercises; }
}