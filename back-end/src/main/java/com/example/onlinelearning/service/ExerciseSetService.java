package com.example.onlinelearning.service;

import com.example.onlinelearning.entity.ExerciseSet;
import com.example.onlinelearning.vo.ExerciseSetDetailVO;

import java.util.List;

public interface ExerciseSetService {

    int createExerciseSet(ExerciseSet exerciseSet);

    ExerciseSet getExerciseSetById(Long setId);

    List<ExerciseSet> getExerciseSetsByResource(Long resourceId);

    List<ExerciseSet> getIndependentExerciseSets();

    List<ExerciseSet> getExerciseSetsByTeacher(Integer teacherId);

    int updateExerciseSet(ExerciseSet exerciseSet);

    int deleteExerciseSet(Long setId);

    ExerciseSetDetailVO getExerciseSetDetailForAnswer(Long setId);

    int incrementSubmitCount(Long setId);
}