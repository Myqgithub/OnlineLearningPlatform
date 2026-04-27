package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.entity.LearningResource;
import com.example.onlinelearning.entity.Teacher;
import com.example.onlinelearning.mapper.LearningResourceMapper;
import com.example.onlinelearning.mapper.TeacherMapper;
import com.example.onlinelearning.vo.StudentTeacherDetailVO;
import com.example.onlinelearning.vo.StudentTeacherVO;
import com.example.onlinelearning.mapper.StudentTeacherMapper;
import com.example.onlinelearning.service.StudentTeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class StudentTeacherServiceImpl implements StudentTeacherService {

    @Autowired
    private StudentTeacherMapper studentTeacherMapper;

    @Autowired
    private LearningResourceMapper learningResourceMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Override
    public Map<String, Object> listTeachers(String keyword, Integer page, Integer size) {
        // 参数校验（与 listResources 风格一致）
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;   // 默认与 ResourceCenter.vue 保持一致
        }

        // 计算偏移量（手动分页核心）
        int offset = (page - 1) * size;

        // 查询当前页数据
        List<StudentTeacherVO> list = studentTeacherMapper.selectTeacherList(keyword, offset, size);

        // 查询总记录数
        int total = studentTeacherMapper.countTeacherList(keyword);

        // 构造返回结果（与 LearningResourceServiceImpl.listResources 完全一致的结构）
        Map<String, Object> result = new HashMap<>();
        result.put("records", list);   // 前端 ResourceCenter.vue 使用 records
        result.put("rows", list);      // 同时兼容你之前 TeacherCenter.vue 使用的 rows
        result.put("total", total);
        result.put("page", page);
        result.put("size", size);

        log.info("教师列表分页查询完成，共 {} 条记录，返回第 {} 页，每页 {} 条", total, page, size);

        return result;
    }

    @Override
    public StudentTeacherDetailVO getTeacherDetailWithResources(Integer userId, Integer page, Integer size) {
        if (userId == null) return null;

        // 1. 查询教师基本信息 (逻辑保持不变)
        StudentTeacherDetailVO teacherDetail = studentTeacherMapper.selectTeacherDetailWithResources(userId);
        if (teacherDetail == null) return null;

        // 2. 处理分页逻辑
        if (page == null || page < 1) page = 1;
        if (size == null || size < 1) size = 10;
        int offset = (page - 1) * size;

        // 3. 修改此处：调用带分页参数的 Mapper 方法
        List<LearningResource> resources = learningResourceMapper.selectByTeacherIdPaged(userId, offset, size);

        // 4. 获取总数（用于前端分页条正确显示）
        int total = learningResourceMapper.countByTeacherId(userId);

        teacherDetail.setResources(resources);
        teacherDetail.setTotal(total);

        return teacherDetail;
    }

    @Override
    public StudentTeacherDetailVO getTeacherDetailForStudent(Integer userId) {
        if (userId == null) {
            return null;
        }
        return studentTeacherMapper.selectTeacherDetailForStudent(userId);
    }
}