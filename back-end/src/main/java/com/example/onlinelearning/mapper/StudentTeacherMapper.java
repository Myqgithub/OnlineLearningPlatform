package com.example.onlinelearning.mapper;

import com.example.onlinelearning.vo.StudentTeacherDetailVO;
import com.example.onlinelearning.vo.StudentTeacherVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface StudentTeacherMapper {

    /**
     * 分页查询教师列表（支持关键词模糊搜索）
     */
    List<StudentTeacherVO> selectTeacherList(
            @Param("keyword") String keyword,
            @Param("offset") Integer offset,
            @Param("size") Integer size);

    /**
     * 查询教师总记录数（用于分页）
     */
    int countTeacherList(@Param("keyword") String keyword);

    /**
     * 查询单个教师详情
     */
    StudentTeacherVO selectTeacherDetail(@Param("userId") Integer userId);

    /**
     * 查询教师详情（供学生端 TeacherDetail 页面使用）
     */
    StudentTeacherDetailVO selectTeacherDetailForStudent(@Param("userId") Integer userId);

    /**
     * 查询教师详情 + 其发布的资源列表（学生端使用）
     */
    StudentTeacherDetailVO selectTeacherDetailWithResources(@Param("userId") Integer userId);
}