package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.ExerciseRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ExerciseRecordMapper {

    int insert(ExerciseRecord record);

    int insertSelective(ExerciseRecord record);

    ExerciseRecord selectByPrimaryKey(Long exerciseRecordId);

    int updateByPrimaryKeySelective(ExerciseRecord record);

    int updateByPrimaryKey(ExerciseRecord record);

    int deleteByPrimaryKey(Long exerciseRecordId);

    // 业务方法（推荐系统和学习记录常用）
    List<ExerciseRecord> selectByUserId(@Param("userId") Integer userId);

    List<ExerciseRecord> selectBySetId(@Param("setId") Long setId);

    List<ExerciseRecord> selectByUserIdAndSetId(@Param("userId") Integer userId,
                                                    @Param("setId") Long setId);

    // 获取用户某练习集的作答记录（含题目信息）
    List<ExerciseRecord> selectUserAnswersBySetId(@Param("userId") Integer userId,
                                                      @Param("setId") Long setId);

    int countSubmittedByUserAndSet(@Param("userId") Integer userId,
                                   @Param("setId") Long setId);
}