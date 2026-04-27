package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.Student;
import org.apache.ibatis.annotations.Param;

public interface StudentMapper {

    Student findByUserId(@Param("userId") Integer userId);

    int insertStudent(Student student);

    int updateStudentInfo(Student student);
}
