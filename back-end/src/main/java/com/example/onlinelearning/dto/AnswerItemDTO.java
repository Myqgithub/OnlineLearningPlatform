package com.example.onlinelearning.dto;

import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 前端提交的单道题作答信息
 */
@Slf4j
public class AnswerItemDTO {

    private Long exerciseId;           // 题目ID
    private Integer questionOrder;     // 题号
    private String userAnswer;         // 单选、判断、填空、主观题使用
    private List<String> userAnswerArray;  // 多选题使用
    private String content;            // 主观题大文本（兼容）

    // ==================== Getter 和 Setter (IDEA 生成) ====================

    public Long getExerciseId() {
        return exerciseId;
    }

    public void setExerciseId(Long exerciseId) {
        this.exerciseId = exerciseId;
    }

    public Integer getQuestionOrder() {
        return questionOrder;
    }

    public void setQuestionOrder(Integer questionOrder) {
        this.questionOrder = questionOrder;
    }

    public String getUserAnswer() {
        return userAnswer;
    }

    public void setUserAnswer(String userAnswer) {
        this.userAnswer = userAnswer;
    }

    public List<String> getUserAnswerArray() {
        return userAnswerArray;
    }

    public void setUserAnswerArray(List<String> userAnswerArray) {
        this.userAnswerArray = userAnswerArray;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}