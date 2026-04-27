package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.request.StudentUpdateInfoRequest;
import com.example.onlinelearning.dto.response.StudentLoadInfoResponse;
import com.example.onlinelearning.entity.Student;
import com.example.onlinelearning.entity.User;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.StudentMapper;
import com.example.onlinelearning.mapper.UserMapper;
import com.example.onlinelearning.service.StudentService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class StudentServiceImpl implements StudentService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Override
    public StudentLoadInfoResponse  getStudentLoadInfo(Integer userId){
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!"student".equals(user.getRole())) {
            throw new BusinessException("当前用户不是学生身份");
        }

        Student student = studentMapper.findByUserId(userId);
        StudentLoadInfoResponse response = new StudentLoadInfoResponse();

        response.setUsername(user.getUsername());
        response.setPhone(user.getPhone());
        response.setEmail(user.getEmail());
        response.setRealName(user.getRealName());
        response.setGender(user.getGender());
        response.setAge(user.getAge());
        response.setProvince(user.getProvince());
        response.setCity(user.getCity());
        response.setArea(user.getArea());
        response.setCreatedDate(user.getCreatedAt());

        if (student != null) {
            response.setSchool(student.getSchool());
            response.setGrade(student.getGrade());
        }

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStudentInfo(Integer userId, StudentUpdateInfoRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!"student".equals(user.getRole())) {
            throw new BusinessException("当前用户不是学生身份");
        }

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

        Student student = studentMapper.findByUserId(userId);
        boolean studentUpdated = false;

        if(student == null){
            student = new Student();
            student.setUserId(userId);
        }
        if (request.getSchool() != null) {
            student.setSchool(request.getSchool());
            studentUpdated = true;
        }
        if (request.getGrade() != null) {
            student.setGrade(request.getGrade());
            studentUpdated = true;
        }

        if (studentUpdated || student.getUserId() == null){
            if(student.getUserId() == null){
                int rows = studentMapper.insertStudent(student);
                if (rows == 0) {
                    throw new BusinessException("学生信息初始化失败");
                }
            }else{
                int rows = studentMapper.updateStudentInfo(student);
                if (rows == 0) {
                    log.warn("学生扩展信息更新失败，userId: {}", userId);
                    throw new BusinessException("学生信息更新失败");
                }
            }
        }

        log.info("学生信息更新成功，userId: {}", userId);
    }
}
