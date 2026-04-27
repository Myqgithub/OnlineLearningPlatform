package com.example.onlinelearning.dto.response;

import com.example.onlinelearning.entity.Student;
import com.example.onlinelearning.entity.Teacher;
import com.example.onlinelearning.entity.User;

import java.time.LocalDateTime;


public class AdminLoadUsersResponse {

    private Integer userId;
    private String username;
    private String phone;
    private String email;
    private String realName;
    private String gender;
    private Integer age;
    private String role;  // "teacher"、"student"、"admin"
    private String province;
    private String city;
    private String area;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // 学生特有字段（教师时为 null）
    private String schoolStudent;
    private Integer grade;

    // 教师特有字段（学生时为 null）
    private String schoolTeacher;
    private String subject;
    private Integer years;
    private String title;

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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRealName() {
        return realName;
    }

    public void setRealName(String realName) {
        this.realName = realName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getProvince() {
        return province;
    }

    public void setProvince(String province) {
        this.province = province;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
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

    public String getSchoolStudent() {
        return schoolStudent;
    }

    public void setSchoolStudent(String schoolStudent) {
        this.schoolStudent = schoolStudent;
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }

    public String getSchoolTeacher() {
        return schoolTeacher;
    }

    public void setSchoolTeacher(String schoolTeacher) {
        this.schoolTeacher = schoolTeacher;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public Integer getYears() {
        return years;
    }

    public void setYears(Integer years) {
        this.years = years;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

}
