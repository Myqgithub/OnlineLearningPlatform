package com.example.onlinelearning.dto;

public class ExerciseDTO {

    private String title;
    private String content;
    private String exerciseType;
    private String options;           // JSON 字符串（前端或 Listener 已转好）
    private String correctAnswer;     // JSON 字符串
    private String answerAnalysis;
    private Integer score;
    private String difficulty;

    // getter 和 setter（IDEA 生成）
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public String getExerciseType() { return exerciseType; }
    public void setExerciseType(String exerciseType) { this.exerciseType = exerciseType; }

    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public String getAnswerAnalysis() { return answerAnalysis; }
    public void setAnswerAnalysis(String answerAnalysis) { this.answerAnalysis = answerAnalysis; }

    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
}