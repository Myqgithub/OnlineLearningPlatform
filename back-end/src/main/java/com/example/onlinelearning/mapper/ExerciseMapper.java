package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.Exercise;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExerciseMapper {

    int insert(Exercise record);

    int insertSelective(Exercise record);

    Exercise selectByPrimaryKey(Long exerciseId);

    int updateByPrimaryKeySelective(Exercise record);

    int updateByPrimaryKey(Exercise record);

    int deleteByPrimaryKey(Long exerciseId);

    List<Exercise> selectBySetId(@Param("setId") Long setId);

    // 按题目顺序查询（做题时必须）
    List<Exercise> selectBySetIdOrderByQuestionOrder(@Param("setId") Long setId);

    int deleteBySetId(@Param("setId") Long setId);

    // 统计某练习集题目数量
    int countBySetId(@Param("setId") Long setId);
}