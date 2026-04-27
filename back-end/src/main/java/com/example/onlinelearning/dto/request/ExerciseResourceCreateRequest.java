package com.example.onlinelearning.dto.request;

import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;

/**
 * 创建习题资源请求 DTO
 * 一个资源可以包含多个习题集，每个习题集带一个 Excel 文件
 */
public class ExerciseResourceCreateRequest {

    private String title;
    private String description;
    private Integer subject;
    private String difficulty;

    // 一个资源下可以有多个习题集
    private List<ExerciseSetUploadItem> exerciseSets = new ArrayList<>();


    private List<ManualExerciseSetItem> manualExerciseSets = new ArrayList<>();

    // ==================== Getter & Setter ====================
    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getSubject() {
        return subject;
    }

    public void setSubject(Integer subject) {
        this.subject = subject;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public List<ExerciseSetUploadItem> getExerciseSets() {
        return exerciseSets;
    }

    public void setExerciseSets(List<ExerciseSetUploadItem> exerciseSets) {
        this.exerciseSets = exerciseSets;
    }

    public List<ManualExerciseSetItem> getManualExerciseSets() {
        return manualExerciseSets;
    }

    public void setManualExerciseSets(List<ManualExerciseSetItem> manualExerciseSets) {
        this.manualExerciseSets = manualExerciseSets;
    }

    /**
     * 辅助方法：构建习题集列表（前端 FormData 转对象）
     */
    public void buildExerciseSets(List<String> titles,
                                  List<String> descriptions,
                                  List<Integer> durationMinutesList,
                                  List<MultipartFile> excelFiles) {

        for (int i = 0; i < titles.size(); i++) {
            ExerciseSetUploadItem item = new ExerciseSetUploadItem();
            item.setTitle(titles.get(i));
            item.setDescription(descriptions != null && i < descriptions.size() ? descriptions.get(i) : "");
            item.setDurationMinutes(durationMinutesList.get(i));
            item.setExcelFile(excelFiles.get(i));
            this.exerciseSets.add(item);
        }
    }

    /**
     * 内部包装类：用于接收单个习题集 + Excel 文件
     * （不需要继承 ExerciseSet，避免 MultipartFile 污染实体）
     */
    public static class ExerciseSetUploadItem {
        private String title;
        private String description;
        private Integer durationMinutes;
        private MultipartFile excelFile;

        // Getter & Setter
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }

        public MultipartFile getExcelFile() { return excelFile; }
        public void setExcelFile(MultipartFile excelFile) { this.excelFile = excelFile; }
    }

    /**
     * 手动创建习题集时使用的习题项（不带 Excel 文件）
     */
    public static class ManualExerciseItem {
        private String exerciseType;
        private String title;
        private String content;
        private List<String> options;           // 前端传来的选项数组
        private String correctAnswer;        // 正确答案字符串（单选=A，多选=A,B 等）
        private Integer score;
        private String difficulty;
        private String answerAnalysis;

        // ==================== Getter & Setter (IDEA 生成) ====================
        public String getExerciseType() {
            return exerciseType;
        }

        public void setExerciseType(String exerciseType) {
            this.exerciseType = exerciseType;
        }

        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getContent() {
            return content;
        }

        public void setContent(String content) {
            this.content = content;
        }

        public List<String> getOptions() {
            return options;
        }

        public void setOptions(List<String> options) {
            this.options = options;
        }

        public String getCorrectAnswer() {
            return correctAnswer;
        }

        public void setCorrectAnswer(String correctAnswer) {
            this.correctAnswer = correctAnswer;
        }

        public Integer getScore() {
            return score;
        }

        public void setScore(Integer score) {
            this.score = score;
        }

        public String getDifficulty() {
            return difficulty;
        }

        public void setDifficulty(String difficulty) {
            this.difficulty = difficulty;
        }

        public String getAnswerAnalysis() {
            return answerAnalysis;
        }

        public void setAnswerAnalysis(String answerAnalysis) {
            this.answerAnalysis = answerAnalysis;
        }
    }

    /**
     * 手动模式下的习题集项（包含习题列表）
     */
    public static class ManualExerciseSetItem {
        private String title;
        private String description;
        private Integer durationMinutes;
        private List<ManualExerciseItem> exercises = new ArrayList<>();

        // ==================== Getter & Setter (IDEA 生成) ====================
        public String getTitle() {
            return title;
        }

        public void setTitle(String title) {
            this.title = title;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public Integer getDurationMinutes() {
            return durationMinutes;
        }

        public void setDurationMinutes(Integer durationMinutes) {
            this.durationMinutes = durationMinutes;
        }

        public List<ManualExerciseItem> getExercises() {
            return exercises;
        }

        public void setExercises(List<ManualExerciseItem> exercises) {
            this.exercises = exercises;
        }
    }
}