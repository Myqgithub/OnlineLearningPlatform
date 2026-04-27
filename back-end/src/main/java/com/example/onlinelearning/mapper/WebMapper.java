package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.Admin;
import com.example.onlinelearning.entity.Student;
import com.example.onlinelearning.entity.Teacher;
import com.example.onlinelearning.entity.User;

public interface WebMapper {

    int insertUser(User user);

    int updateTeacher(Teacher teacher);

    int updateStudent(Student student);

    User selectUserByPhone(String phone);

    User selectUserByUsername(String username);

    User selectUserByUsernameAndPhone(String username, String phone);

    Student selectStudentByUserId(Integer userId);

    Teacher selectTeacherByUserId(Integer userId);

    int updatePasswordByPhone(String phone, String password);

    Admin selectAdminByUsername(String username);
}
