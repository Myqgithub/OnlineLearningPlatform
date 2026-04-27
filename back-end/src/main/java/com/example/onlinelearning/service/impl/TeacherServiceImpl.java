package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.request.TeacherUpdateInfoRequest;
import com.example.onlinelearning.dto.response.TeacherLoadInfoResponse;
import com.example.onlinelearning.entity.Teacher;
import com.example.onlinelearning.entity.User;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.TeacherMapper;
import com.example.onlinelearning.mapper.UserMapper;
import com.example.onlinelearning.service.TeacherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class TeacherServiceImpl implements TeacherService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Override
    public Teacher getTeacherByUserId(Integer userId){
        return teacherMapper.findByUserId(userId);
    }

    @Override
    public TeacherLoadInfoResponse getTeacherLoadInfo(Integer userId) {
        // 1. 查询用户信息
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 2. 校验是否为教师角色
        if (!"teacher".equals(user.getRole())) {
            throw new BusinessException("当前用户不是教师身份");
        }

        // 3. 查询教师扩展信息
        Teacher teacher = teacherMapper.findByUserId(userId);
        // teacher 可能为 null（虽然正常注册应该有，但容错处理）

        // 4. 组装响应对象
        TeacherLoadInfoResponse response = new TeacherLoadInfoResponse();

        // user 部分
        response.setUsername(user.getUsername());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setRealName(user.getRealName());
        response.setGender(user.getGender());
        response.setAge(user.getAge());
        response.setProvince(user.getProvince());
        response.setCity(user.getCity());
        response.setArea(user.getArea());
        response.setCreatedAt(user.getCreatedAt());

        // teacher 部分（如果存在）
        if (teacher != null) {
            response.setSchool(teacher.getSchool());
            response.setSubject(teacher.getSubject());
            response.setYears(teacher.getYears());
            response.setTitle(teacher.getTitle());
            response.setDescription(teacher.getDescription());
        }

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTeacherInfo(Integer userId, TeacherUpdateInfoRequest request) {
        // 1. 查询用户信息，确保存在且是教师
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!"teacher".equals(user.getRole())) {
            throw new BusinessException("当前用户不是教师身份");
        }

        // 2. 更新 user 表相关字段（只更新非空字段）
        boolean userUpdated = false;
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
            userUpdated = true;
        }
        if (request.getRealName() != null) {
            user.setRealName(request.getRealName());
            userUpdated = true;
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender());
            userUpdated = true;
        }
        if (request.getAge() != null) {
            user.setAge(request.getAge());
            userUpdated = true;
        }
        if (request.getProvince() != null) {
            user.setProvince(request.getProvince());
            userUpdated = true;
        }
        if (request.getCity() != null) {
            user.setCity(request.getCity());
            userUpdated = true;
        }
        if (request.getArea() != null) {
            user.setArea(request.getArea());
            userUpdated = true;
        }

        if (userUpdated) {
            int rows = userMapper.updateUserInfo(user);
            if (rows == 0) {
                log.warn("用户信息更新失败，userId: {}", userId);
                throw new BusinessException("用户信息更新失败");
            }
        }

        // 3. 更新 teacher 表相关字段（只更新非空字段）
        Teacher teacher = teacherMapper.findByUserId(userId);
        boolean teacherUpdated = false;

        if (teacher == null) {
            // 如果教师记录不存在，创建一个新的
            teacher = new Teacher();
            teacher.setUserId(userId);
        }

        if (request.getSchool() != null) {
            teacher.setSchool(request.getSchool());
            teacherUpdated = true;
        }
        if (request.getSubject() != null) {
            teacher.setSubject(request.getSubject());
            teacherUpdated = true;
        }
        if (request.getYears() != null) {
            teacher.setYears(request.getYears());
            teacherUpdated = true;
        }
        if (request.getTitle() != null) {
            teacher.setTitle(request.getTitle());
            teacherUpdated = true;
        }
        if (request.getDescription() != null) {
            teacher.setDescription(request.getDescription());
            teacherUpdated = true;
        }

        if (teacherUpdated || teacher.getUserId() == null) {  // 新创建时也要插入
            if (teacher.getUserId() == null) {
                // 新插入
                int rows = teacherMapper.insertTeacher(teacher);
                if (rows == 0) {
                    throw new BusinessException("教师信息初始化失败");
                }
            } else {
                // 更新
                int rows = teacherMapper.updateTeacherInfo(teacher);
                if (rows == 0) {
                    log.warn("教师扩展信息更新失败，userId: {}", userId);
                    throw new BusinessException("教师信息更新失败");
                }
            }
        }

        log.info("教师信息更新成功，userId: {}", userId);
    }
}