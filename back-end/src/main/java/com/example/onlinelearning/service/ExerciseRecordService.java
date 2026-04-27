package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.SubmitExerciseSetRequest;
import com.example.onlinelearning.entity.ExerciseRecord;
import java.util.List;

public interface ExerciseRecordService {

    int submitExerciseRecord(ExerciseRecord record);

    List<ExerciseRecord> getUserRecordsBySetId(Integer userId, Long setId);

    ExerciseRecord getRecordById(Long id);

    int updateRecord(ExerciseRecord record);   // 主要用于教师批改主观题

    List<ExerciseRecord> getUserAllExerciseRecords(Integer userId);

    int countSubmittedByUserAndSet(Integer userId, Long setId);

    int submitWholeExerciseSet(SubmitExerciseSetRequest dto, Integer userId);
}