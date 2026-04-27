package com.example.onlinelearning.controller;

import com.alibaba.fastjson2.JSON;
import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.ExerciseResourceCreateRequest;
import com.example.onlinelearning.service.TeacherExerciseResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 教师 - 习题资源 Controller
 */
@RestController
@RequestMapping("/api/teacher/exercise-resource")
@Slf4j
public class TeacherExerciseResourceController {

    private final TeacherExerciseResourceService teacherExerciseResourceService;

    public TeacherExerciseResourceController(TeacherExerciseResourceService teacherExerciseResourceService) {
        this.teacherExerciseResourceService = teacherExerciseResourceService;
    }

    @GetMapping("/template")
    public ResponseEntity<byte[]> downloadTemplate() {
        byte[] templateBytes = teacherExerciseResourceService.generateImportTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
        headers.setContentDispositionFormData("attachment", "习题集导入模板.xlsx");

        return ResponseEntity.ok()
                .headers(headers)
                .body(templateBytes);
    }

    @PostMapping("/create")
    public Result<Long> createExerciseResource(
            @RequestParam("title") String title,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam("subject") Integer subject,
            @RequestParam("difficulty") String difficulty,
            @RequestParam("exerciseSetData") String exerciseSetData,
            @RequestParam(value = "createMode", required = false, defaultValue = "file") String createMode,
            @RequestPart(value = "excelFiles", required = false) List<MultipartFile> excelFiles) {

        try {
            ExerciseResourceCreateRequest request = new ExerciseResourceCreateRequest();
            request.setTitle(title);
            request.setDescription(description);
            request.setSubject(subject);
            request.setDifficulty(difficulty);

            Long resourceId;

            if ("manual".equalsIgnoreCase(createMode)) {
                // 手动添加习题模式
                List<ExerciseResourceCreateRequest.ManualExerciseSetItem> manualSets =
                        JSON.parseArray(exerciseSetData, ExerciseResourceCreateRequest.ManualExerciseSetItem.class);

                request.setManualExerciseSets(manualSets);   // 需要在 DTO 中新增此字段和 setter
                resourceId = teacherExerciseResourceService.createResourceWithManualSets(request);

                Result<Long> result = Result.success(resourceId);
                result.setMsg("手动创建习题资源成功！共 " + manualSets.size() + " 个习题集");
                return result;

            } else {
                // 原有文件上传模式
                List<ExerciseResourceCreateRequest.ExerciseSetUploadItem> setItems =
                        JSON.parseArray(exerciseSetData, ExerciseResourceCreateRequest.ExerciseSetUploadItem.class);

                request.setExerciseSets(setItems);

                // 手动关联文件
                if (excelFiles != null) {
                    for (int i = 0; i < setItems.size(); i++) {
                        if (i < excelFiles.size()) {
                            setItems.get(i).setExcelFile(excelFiles.get(i));
                        }
                    }
                }

                resourceId = teacherExerciseResourceService.createResourceWithSets(request);

                Result<Long> result = Result.success(resourceId);
                result.setMsg("习题资源创建成功！共 " + setItems.size() + " 个习题集");
                return result;
            }

        } catch (Exception e) {
            log.error("创建习题资源失败", e);
            return Result.error("创建失败：" + e.getMessage());
        }
    }
}