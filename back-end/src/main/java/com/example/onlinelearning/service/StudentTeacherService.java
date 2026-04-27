package com.example.onlinelearning.service;

import com.example.onlinelearning.vo.StudentTeacherDetailVO;
import com.example.onlinelearning.vo.StudentTeacherVO;

import java.util.Map;

public interface StudentTeacherService {

    /**
     * 手动分页查询教师列表（不使用 PageHelper）
     */
    Map<String, Object> listTeachers(String keyword, Integer page, Integer size);

    /**
     * 获取教师详情 + 其发布的资源列表（学生端）
     */
    StudentTeacherDetailVO getTeacherDetailWithResources(Integer userId, Integer page, Integer size);

    /**
     * 获取学生端查看的教师详细信息
     */
    StudentTeacherDetailVO getTeacherDetailForStudent(Integer userId);
}