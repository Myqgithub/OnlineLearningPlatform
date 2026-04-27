package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.ExerciseSet;
import com.example.onlinelearning.vo.ExerciseSetDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExerciseSetMapper {

    int insert(ExerciseSet record);

    int insertSelective(ExerciseSet record);

    ExerciseSet selectByPrimaryKey(Long setId);

    int updateByPrimaryKeySelective(ExerciseSet record);

    int updateByPrimaryKey(ExerciseSet record);

    int deleteByPrimaryKey(Long setId);

    // 业务常用
    List<ExerciseSet> selectByResourceId(@Param("resourceId") Long resourceId);

    List<ExerciseSet> selectByTeacherId(@Param("teacherId") Integer teacherId);

    List<ExerciseSet> selectIndependentSets();   // 独立练习集

    List<ExerciseSet> selectCourseEndSets(@Param("resourceId") Long resourceId);

    List<ExerciseSet> selectPublished();

    int incrementSubmitCount(@Param("setId") Long setId);

    ExerciseSetDetailVO selectDetailWithExercises(@Param("setId") Long setId);
}