package com.example.onlinelearning.dto.request;

import org.springframework.web.multipart.MultipartFile;
import java.util.List;

/**
 * 教师创建 Course 类型资源的请求 DTO
 */
public class CourseCreateRequest {

    // 1. 课程基本信息
    private String title;
    private String description;
    private Integer subject;
    private String difficulty;
    private String status;           // published / draft

    private MultipartFile coverImage;   // 封面

    // 2. 章节信息
    private List<CourseSectionItem> sections;

    // 3. 章节附件信息（前端会传 JSON + 文件）
    private String attachmentsInfo;     // JSON 字符串：[{sectionIndex:0, fileName:"xx.pdf"}, ...]

    // 4. 章节练习（chapter_practice）
    private List<ChapterExerciseSetItem> chapterExerciseSets;

    // 5. 结课测试（course_end，最多一个）
    private EndExerciseSetItem endExerciseSet;

    // ==================== Getter & Setter (IDEA 生成) ====================
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getSubject() { return subject; }
    public void setSubject(Integer subject) { this.subject = subject; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public MultipartFile getCoverImage() { return coverImage; }
    public void setCoverImage(MultipartFile coverImage) { this.coverImage = coverImage; }

    public List<CourseSectionItem> getSections() { return sections; }
    public void setSections(List<CourseSectionItem> sections) { this.sections = sections; }

    public String getAttachmentsInfo() { return attachmentsInfo; }
    public void setAttachmentsInfo(String attachmentsInfo) { this.attachmentsInfo = attachmentsInfo; }

    public List<ChapterExerciseSetItem> getChapterExerciseSets() { return chapterExerciseSets; }
    public void setChapterExerciseSets(List<ChapterExerciseSetItem> chapterExerciseSets) { this.chapterExerciseSets = chapterExerciseSets; }

    public EndExerciseSetItem getEndExerciseSet() { return endExerciseSet; }
    public void setEndExerciseSet(EndExerciseSetItem endExerciseSet) { this.endExerciseSet = endExerciseSet; }

    // ==================== 内部静态类 ====================

    public static class CourseSectionItem {
        private String sectionTitle;
        private Integer sectionOrder;

        // Getter & Setter
        public String getSectionTitle() { return sectionTitle; }
        public void setSectionTitle(String sectionTitle) { this.sectionTitle = sectionTitle; }

        public Integer getSectionOrder() { return sectionOrder; }
        public void setSectionOrder(Integer sectionOrder) { this.sectionOrder = sectionOrder; }
    }

    public static class ChapterExerciseSetItem {
        private String title;
        private String description;
        private Integer durationMinutes;
        private Integer sectionIndex;           // 关联到哪个章节
        private String createMode;              // manual / file
        private List<ExerciseResourceCreateRequest.ManualExerciseItem> exercises; // 手动模式使用

        // Getter & Setter
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        public Integer getSectionIndex() { return sectionIndex; }
        public void setSectionIndex(Integer sectionIndex) { this.sectionIndex = sectionIndex; }
        public String getCreateMode() { return createMode; }
        public void setCreateMode(String createMode) { this.createMode = createMode; }
        public List<ExerciseResourceCreateRequest.ManualExerciseItem> getExercises() { return exercises; }
        public void setExercises(List<ExerciseResourceCreateRequest.ManualExerciseItem> exercises) { this.exercises = exercises; }
    }

    public static class EndExerciseSetItem {
        private String title;
        private String description;
        private Integer durationMinutes;
        private String createMode;
        private List<ExerciseResourceCreateRequest.ManualExerciseItem> exercises;

        // Getter & Setter
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public Integer getDurationMinutes() { return durationMinutes; }
        public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
        public String getCreateMode() { return createMode; }
        public void setCreateMode(String createMode) { this.createMode = createMode; }
        public List<ExerciseResourceCreateRequest.ManualExerciseItem> getExercises() { return exercises; }
        public void setExercises(List<ExerciseResourceCreateRequest.ManualExerciseItem> exercises) { this.exercises = exercises; }
    }

    public static class AttachmentInfo {
        private Integer sectionIndex;
        private String fileName;

        public Integer getSectionIndex() { return sectionIndex; }
        public void setSectionIndex(Integer sectionIndex) { this.sectionIndex = sectionIndex; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
    }
}