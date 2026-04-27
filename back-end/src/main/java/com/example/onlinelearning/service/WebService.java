//package com.example.onlinelearning.service;
//
//import com.example.onlinelearning.entity.Admin;
//import com.example.onlinelearning.entity.Student;
//import com.example.onlinelearning.entity.Teacher;
//import com.example.onlinelearning.entity.User;
//import com.example.onlinelearning.mapper.WebMapper;
//import jakarta.annotation.Resource;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//@Service
//public class WebService {
//
//    @Resource
//    private WebMapper webMapper;
//
//    @Transactional
//    public int teacherRegister(Teacher teacher){
//        if(webMapper.insertUser((User)teacher) == 1)
//            return webMapper.updateTeacher(teacher);
//        else
//            return 0;
//    }
//
//    @Transactional
//    public int studentRegister(Student student) {
//        if(webMapper.insertUser((User)student) == 1)
//            return webMapper.updateStudent(student);
//        else
//            return 0;
//    }
//
//    public boolean existsUsername(String username){
//        return webMapper.selectUserByUsername(username) != null;
//    }
//
//    public boolean existsPhone(String phone){
//        return webMapper.selectUserByPhone(phone) != null;
//    }
//
//    public boolean existsUsernameAndPhone(String username, String phone) { return webMapper.selectUserByUsernameAndPhone(username, phone) != null; }
//
//    public User selectUserByUsername(String username){
//        return webMapper.selectUserByUsername(username);
//    }
//
//    public Student selectStudentByUserId(Integer userId) {
//        return webMapper.selectStudentByUserId(userId);
//    }
//
//    public Teacher selectTeacherByUserId(Integer userId) {
//        return webMapper.selectTeacherByUserId(userId);
//    }
//
//    public Admin selectAdminByUsername(String username) { return webMapper.selectAdminByUsername(username); }
//
//    public int updatePasswordByPhone(String phone, String password) {
//        return webMapper.updatePasswordByPhone(phone, password);
//    }
//
//}
