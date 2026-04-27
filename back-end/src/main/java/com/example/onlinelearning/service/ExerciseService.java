package com.example.onlinelearning.service;

import com.example.onlinelearning.entity.Exercise;
import java.util.List;

public interface ExerciseService {

    int createExercise(Exercise exercise);

    List<Exercise> getExercisesBySetId(Long setId);

    Exercise getExerciseById(Long exerciseId);

    int updateExercise(Exercise exercise);

    int deleteExercise(Long exerciseId);

    int countExercisesBySet(Long setId);
}