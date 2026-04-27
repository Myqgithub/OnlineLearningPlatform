package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.ExerciseExcelImportRequest;
import com.example.onlinelearning.dto.request.ExerciseSetImportRequest;
import org.springframework.web.multipart.MultipartFile;

public interface TeacherExerciseSetService {

    Long importByExcel(String title, String description, Integer totalScore,
                       Integer passScore, Integer durationMinutes, MultipartFile file);

    Long createManually(ExerciseSetImportRequest dto);

    byte[] generateImportTemplate();
}