package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.Teacher;
import org.apache.ibatis.annotations.Param;

public interface TeacherMapper {

    Teacher findByUserId(@Param("userId") Integer userId);

    int insertTeacher(Teacher teacher);

    int updateTeacherInfo(Teacher teacher);
}
