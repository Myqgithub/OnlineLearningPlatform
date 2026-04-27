package com.example.onlinelearning.dto.response;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class StudentLoadInfoResponse {
    private String username;
    private String phone;
    private String email;
    private String realName;
    private String gender;
    private Integer age;
    private String province;
    private String city;
    private String area;
    private String createdAt;
    private String school;
    private Integer grade;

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

    public String getCreatedDate() {
        return createdAt;
    }

    public void setCreatedDate(LocalDateTime createdAt) {
        this.createdAt = createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE);
    }

    public String getSchool() {
        return school;
    }

    public void setSchool(String school) {
        this.school = school;
    }

    public Integer getGrade() {
        return grade;
    }

    public void setGrade(Integer grade) {
        this.grade = grade;
    }
}
