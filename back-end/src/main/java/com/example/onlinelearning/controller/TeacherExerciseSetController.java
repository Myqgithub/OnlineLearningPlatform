package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.ExerciseSetImportRequest;
import com.example.onlinelearning.service.TeacherExerciseSetService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

import static org.springframework.data.redis.connection.ReactiveStreamCommands.AddStreamRecord.body;

@RestController
@RequestMapping("/api/teacher/exercise-set")
public class TeacherExerciseSetController {

    private final TeacherExerciseSetService teacherExerciseSetService;

    public TeacherExerciseSetController(TeacherExerciseSetService teacherExerciseSetService) {
        this.teacherExerciseSetService = teacherExerciseSetService;
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] templateBytes = teacherExerciseSetService.generateImportTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "独立习题集导入模板.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(templateBytes);
    }

    @PostMapping("/import")
    public Result<Long> importByExcel(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("totalScore") Integer totalScore,
            @RequestParam(value = "passScore", required = false) Integer passScore,
            @RequestParam(value = "durationMinutes", required = false) Integer durationMinutes,
            @RequestPart("excelFile") MultipartFile excelFile) {

        Long setId = teacherExerciseSetService.importByExcel(title, description, totalScore, passScore, durationMinutes, excelFile);

        // 正确写法：使用 Result.success(T data) + 自定义 msg
        Result<Long> result = Result.success(setId);
        result.setMsg("习题集导入成功！");   // 单独设置成功消息

        return result;
    }

    @PostMapping("/complete")
    public Result<Long> createManually(@RequestBody ExerciseSetImportRequest dto) {

        Long setId = teacherExerciseSetService.createManually(dto);

        Result<Long> result = Result.success(setId);
        result.setMsg("习题集创建成功！");

        return result;
    }
}