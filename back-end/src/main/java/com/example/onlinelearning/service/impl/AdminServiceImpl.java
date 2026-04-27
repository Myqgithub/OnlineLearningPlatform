package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.request.AdminInsertAdminRequest;
import com.example.onlinelearning.dto.request.AdminUpdateInfoRequest;
import com.example.onlinelearning.dto.request.AdminUpdateUserRequest;
import com.example.onlinelearning.dto.response.AdminLoadInfoResponse;
import com.example.onlinelearning.dto.response.AdminLoadUsersResponse;
import com.example.onlinelearning.entity.Student;
import com.example.onlinelearning.entity.Teacher;
import com.example.onlinelearning.entity.User;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.StudentMapper;
import com.example.onlinelearning.mapper.TeacherMapper;
import com.example.onlinelearning.mapper.UserMapper;
import com.example.onlinelearning.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class AdminServiceImpl implements AdminService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /*
    * 用户管理
    * */
    @Override
    public List<AdminLoadUsersResponse> getAllUsers(Integer page, Integer size, String role) {
        // 计算偏移量
        int offset = (page - 1) * size;

        // 查询用户列表（分页 + 角色过滤）
        List<User> users = userMapper.findAllUsers(offset, size, role);

        List<AdminLoadUsersResponse> responseList = new ArrayList<>();

        for (User user : users) {
            AdminLoadUsersResponse response = new AdminLoadUsersResponse();
            response.setUserId(user.getUserId());
            response.setUsername(user.getUsername());
            response.setPhone(user.getPhone());
            response.setEmail(user.getEmail());
            response.setRealName(user.getRealName());
            response.setGender(user.getGender());
            response.setAge(user.getAge());
            response.setRole(user.getRole());
            response.setProvince(user.getProvince());
            response.setCity(user.getCity());
            response.setArea(user.getArea());
            response.setCreatedAt(user.getCreatedAt());
            response.setUpdatedAt(user.getUpdatedAt());

            // 根据角色查询扩展信息
            if ("teacher".equals(user.getRole())) {
                Teacher teacher = teacherMapper.findByUserId(user.getUserId());
                if (teacher != null) {
                    response.setSchoolTeacher(teacher.getSchool());
                    response.setSubject(teacher.getSubject());
                    response.setYears(teacher.getYears());
                    response.setTitle(teacher.getTitle());
                }
            } else if ("student".equals(user.getRole())) {
                Student student = studentMapper.findByUserId(user.getUserId());
                if (student != null) {
                    response.setSchoolStudent(student.getSchool());
                    response.setGrade(student.getGrade());
                }
            }

            responseList.add(response);
        }

        return responseList;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Integer insertAdmin(AdminInsertAdminRequest request){
        if (userMapper.findByUsername(request.getUsername()) != null) {
            throw new BusinessException("用户名已被注册");
        }
        if (userMapper.findByPhone(request.getPhone()) != null) {
            throw new BusinessException("手机号已被注册");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPhone(request.getPhone());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole("admin");
        user.setEmail(request.getEmail());
        user.setRealName(request.getRealName());
        user.setGender(request.getGender());
        user.setAge(request.getAge());
        user.setProvince(request.getProvince());
        user.setCity(request.getCity());
        user.setArea(request.getArea());

        int rows = userMapper.insertUser(user);
        if (rows == 0) {
            throw new BusinessException("管理员添加失败");
        }
        log.info("管理员添加成功: username={}, userId={}", user.getUsername(), user.getUserId());
        return user.getUserId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(AdminUpdateUserRequest request){
        User user = userMapper.findById(request.getUserId());
        if (user == null) {
            throw new BusinessException("用户不存在");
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
                log.warn("用户信息更新失败，userId: {}", user.getUserId());
                throw new BusinessException("用户信息更新失败");
            }
        }

        switch (user.getRole()){
            case "student":
                Student student = studentMapper.findByUserId(user.getUserId());
                boolean studentUpdated = false;
                if (request.getSchoolStudent() != null) {
                    student.setSchool(request.getSchoolStudent());
                    studentUpdated = true;
                }
                if (request.getGrade() != null) {
                    student.setGrade(request.getGrade());
                    studentUpdated = true;
                }
                if (studentUpdated) {
                    int rows = studentMapper.updateStudentInfo(student);
                    if (rows == 0) {
                        log.warn("用户信息更新失败，userId: {}", student.getUserId());
                        throw new BusinessException("用户信息更新失败");
                    }
                }
                break;
            case "teacher":
                Teacher teacher = teacherMapper.findByUserId(user.getUserId());
                boolean teacherUpdated = false;
                if (request.getSchoolTeacher() != null) {
                    teacher.setSchool(request.getSchoolTeacher());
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
                if (teacherUpdated) {
                    int rows = teacherMapper.updateTeacherInfo(teacher);
                    if (rows == 0) {
                        log.warn("用户信息更新失败，userId: {}", teacher.getUserId());
                        throw new BusinessException("用户信息更新失败");
                    }
                }
                break;
            default:
                break;
        }
        log.info("用户信息更新成功，userId: {}", user.getUserId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Integer userId){
        int rows = userMapper.deleteById(userId);
        if (rows == 0) {
            log.warn("用户删除失败，userId: {}", userId);
            throw new BusinessException("用户删除失败");
        }
        log.info("用户删除成功，userId: {}", userId);
    }

    /*
    * 个人信息
    * */
    @Override
    @Cacheable(
            value = "adminInfo",                  // 缓存名字，建议用有语义的名字，避免和其他缓存冲突
            key = "#userId",                      // 以 userId 作为缓存 key（管理员 id 通常固定）
            unless = "#result == null"            // 可选：如果返回 null 不缓存（这里基本不会为 null）
    )
    public AdminLoadInfoResponse getAdminLoadInfo(Integer userId) {
        log.info("查询管理员加载信息，userId = {}", userId);
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        if (!"admin".equals(user.getRole())) {
            throw new BusinessException("当前用户不是管理员");
        }


        AdminLoadInfoResponse response = new AdminLoadInfoResponse();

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

        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdminInfo(Integer userId, AdminUpdateInfoRequest request) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!"admin".equals(user.getRole())) {
            throw new BusinessException("当前用户不是管理员");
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

        log.info("管理员信息更新成功，userId: {}", userId);
    }
}