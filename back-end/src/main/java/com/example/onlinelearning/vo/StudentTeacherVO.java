package com.example.onlinelearning.vo;

import java.io.Serializable;

/**
 * 前端教师列表展示用 VO（StudentTeacher）
 */
public class StudentTeacherVO implements Serializable {

    private Integer userId;
    private String username;
    private String realName;
    private String avatar;           // 头像访问路径，如 /api/user/avatar/xxx.jpg
    private String subject;          // 学科名称（字符串）
    private String title;            // 职称
    private String school;
    private Integer years;           // 教龄
    private String description;      // 简介

    // ==================== IDEA 生成的 Getter and Setter ====================

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getAvatar() {
        return avatar;
    }

    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public Integer getYears() {
        return years;
    }

    public void setYears(Integer years) {
        this.years = years;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}