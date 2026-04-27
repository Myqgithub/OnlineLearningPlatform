package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.ExerciseResourceCreateRequest;

public interface TeacherExerciseResourceService {

    /**
     * 创建习题资源（一个资源可包含多个习题集）
     * @return 创建的 learning_resource 的 resourceId
     */
    Long createResourceWithSets(ExerciseResourceCreateRequest request);

    /**
     * 手动创建习题资源（前端手动填写习题）
     */
    Long createResourceWithManualSets(ExerciseResourceCreateRequest request);

    byte[] generateImportTemplate();
}