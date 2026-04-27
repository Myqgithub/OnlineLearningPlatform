package com.example.onlinelearning.service.impl;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.fastjson2.JSON;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddressList;
import com.example.onlinelearning.dto.request.ExerciseExcelImportRequest;
import com.example.onlinelearning.dto.request.ExerciseResourceCreateRequest;
import com.example.onlinelearning.entity.Exercise;
import com.example.onlinelearning.entity.ExerciseSet;
import com.example.onlinelearning.entity.LearningResource;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.listener.ExerciseExcelImportListener;
import com.example.onlinelearning.mapper.ExerciseMapper;
import com.example.onlinelearning.mapper.ExerciseSetMapper;
import com.example.onlinelearning.mapper.LearningResourceMapper;
import com.example.onlinelearning.security.JwtTokenProvider;
import com.example.onlinelearning.service.TeacherExerciseResourceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TeacherExerciseResourceServiceImpl implements TeacherExerciseResourceService {

    private final LearningResourceMapper learningResourceMapper;
    private final ExerciseSetMapper exerciseSetMapper;
    private final ExerciseMapper exerciseMapper;
    private final JwtTokenProvider jwtTokenProvider;

    public TeacherExerciseResourceServiceImpl(
            LearningResourceMapper learningResourceMapper,
            ExerciseSetMapper exerciseSetMapper,
            ExerciseMapper exerciseMapper,
            JwtTokenProvider jwtTokenProvider) {
        this.learningResourceMapper = learningResourceMapper;
        this.exerciseSetMapper = exerciseSetMapper;
        this.exerciseMapper = exerciseMapper;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createResourceWithSets(ExerciseResourceCreateRequest request) {

        Integer teacherId = getCurrentTeacherId();

        // 1. 创建 LearningResource（资源主表）
        LearningResource resource = new LearningResource();
        resource.setTitle(request.getTitle());
        resource.setDescription(request.getDescription() != null ? request.getDescription() : "");
        resource.setResourceType("exercise");
        resource.setSubject(request.getSubject());
        resource.setDifficulty(request.getDifficulty());
        resource.setTeacherId(teacherId);
        resource.setStatus("published");

        learningResourceMapper.insert(resource);
        Long resourceId = resource.getResourceId();

        // 2. 处理每一个习题集
        for (ExerciseResourceCreateRequest.ExerciseSetUploadItem item : request.getExerciseSets()) {

            if (item.getExcelFile() == null || item.getExcelFile().isEmpty()) {
                throw new BusinessException("每个习题集必须上传 Excel 文件");
            }

            // 2.1 先解析 Excel，计算总分
            ExerciseExcelImportListener listener = new ExerciseExcelImportListener();
            try {
                EasyExcel.read(item.getExcelFile().getInputStream(),
                                ExerciseExcelImportRequest.class, listener)
                        .sheet()
                        .doRead();
            } catch (Exception e) {
                throw new BusinessException("习题集【" + item.getTitle() + "】Excel解析失败：" + e.getMessage());
            }

            List<Exercise> exercises = listener.getExercises();
            if (exercises.isEmpty()) {
                throw new BusinessException("习题集【" + item.getTitle() + "】中未解析到任何有效习题");
            }

            int totalScore = listener.getTotalScore();
            int passScore = (int) Math.round(totalScore * 0.6);

            // 2.2 创建 ExerciseSet（此时 total_score 和 pass_score 都有值）
            ExerciseSet exerciseSet = new ExerciseSet();
            exerciseSet.setTitle(item.getTitle());
            exerciseSet.setDescription(item.getDescription() != null ? item.getDescription() : "");
            exerciseSet.setResourceId(resourceId);
            exerciseSet.setTeacherId(teacherId);
            exerciseSet.setSetType("independent");
            exerciseSet.setStatus("published");
            exerciseSet.setDurationMinutes(item.getDurationMinutes());
            exerciseSet.setTotalScore(totalScore);      // ← 关键：先设置总分
            exerciseSet.setPassScore(passScore);        // ← 关键：先设置及格分

            exerciseSetMapper.insert(exerciseSet);
            Long setId = exerciseSet.getSetId();

            // 2.3 保存习题
            for (int i = 0; i < exercises.size(); i++) {
                Exercise ex = exercises.get(i);
                ex.setSetId(setId);
                ex.setQuestionOrder(i + 1);
                exerciseMapper.insert(ex);
            }

            log.info("成功创建习题集：setId={}, title={}, 共{}道题，总分={}, 及格分={}",
                    setId, item.getTitle(), exercises.size(), totalScore, passScore);
        }

        log.info("教师 {} 创建习题资源成功：resourceId={}, 共{}个习题集",
                teacherId, resourceId, request.getExerciseSets().size());

        return resourceId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createResourceWithManualSets(ExerciseResourceCreateRequest request) {

        Integer teacherId = getCurrentTeacherId();

        // 1. 创建 LearningResource 主表
        LearningResource resource = new LearningResource();
        resource.setTitle(request.getTitle());
        resource.setDescription(request.getDescription() != null ? request.getDescription() : "");
        resource.setResourceType("exercise");
        resource.setSubject(request.getSubject());
        resource.setDifficulty(request.getDifficulty());
        resource.setTeacherId(teacherId);
        resource.setStatus("published");
        Integer total = 0;
        for (ExerciseResourceCreateRequest.ManualExerciseSetItem setItem : request.getManualExerciseSets())
            total += setItem.getDurationMinutes();
        resource.setDurationMinutes(total);

        learningResourceMapper.insert(resource);
        Long resourceId = resource.getResourceId();

        // 2. 处理每一个手动习题集
        for (ExerciseResourceCreateRequest.ManualExerciseSetItem setItem : request.getManualExerciseSets()) {

            List<Exercise> exercises = new ArrayList<>();

            // 转换前端传来的 ManualExerciseItem 为 Exercise 实体
            for (ExerciseResourceCreateRequest.ManualExerciseItem item : setItem.getExercises()) {
                Exercise ex = new Exercise();

                ex.setTitle(item.getTitle());
                ex.setContent(item.getContent());
                ex.setExerciseType(item.getExerciseType());
                ex.setScore(item.getScore() != null ? item.getScore() : 5);
                ex.setDifficulty(item.getDifficulty());
                ex.setAnswerAnalysis(item.getAnswerAnalysis());

                // 处理选项
                if (item.getOptions() != null && !item.getOptions().isEmpty()) {
                    ex.setOptions(JSON.toJSONString(item.getOptions()));
                }

                // 处理正确答案
                String correctStr = item.getCorrectAnswer();
                if (correctStr != null) {
                    if (ex.getExerciseType().equals("single_choice")) {
                        ex.setCorrectAnswer(JSON.toJSONString(correctStr.toUpperCase()));
                    } else if (ex.getExerciseType().contains("choice")) {
                        List<String> answers = Arrays.stream(correctStr.split("[,，]"))
                                .map(String::trim)
                                .filter(s -> !s.isEmpty())
                                .map(String::toUpperCase)
                                .collect(Collectors.toList());
                        ex.setCorrectAnswer(JSON.toJSONString(answers));
                    } else {
                        ex.setCorrectAnswer(JSON.toJSONString(correctStr));
                    }
                }

                exercises.add(ex);
            }

            if (exercises.isEmpty()) {
                throw new BusinessException("习题集【" + setItem.getTitle() + "】中必须至少包含一道习题");
            }

            // 计算总分和及格分（与 Excel 模式保持一致）
            int totalScore = exercises.stream().mapToInt(ex -> ex.getScore() != null ? ex.getScore() : 0).sum();
            int passScore = (int) Math.round(totalScore * 0.6);

            // 2.2 创建 ExerciseSet
            ExerciseSet exerciseSet = new ExerciseSet();
            exerciseSet.setTitle(setItem.getTitle());
            exerciseSet.setDescription(setItem.getDescription() != null ? setItem.getDescription() : "");
            exerciseSet.setResourceId(resourceId);
            exerciseSet.setTeacherId(teacherId);
            exerciseSet.setSetType("independent");
            exerciseSet.setStatus("published");
            exerciseSet.setDurationMinutes(setItem.getDurationMinutes());
            exerciseSet.setTotalScore(totalScore);
            exerciseSet.setPassScore(passScore);

            exerciseSetMapper.insert(exerciseSet);
            Long setId = exerciseSet.getSetId();

            // 2.3 保存习题
            for (int i = 0; i < exercises.size(); i++) {
                Exercise ex = exercises.get(i);
                ex.setSetId(setId);
                ex.setQuestionOrder(i + 1);
                exerciseMapper.insert(ex);
            }

            log.info("成功创建手动习题集：setId={}, title={}, 共{}道题，总分={}, 及格分={}",
                    setId, setItem.getTitle(), exercises.size(), totalScore, passScore);
        }

        log.info("教师 {} 手动创建习题资源成功：resourceId={}, 共{}个习题集",
                teacherId, resourceId, request.getManualExerciseSets().size());

        return resourceId;
    }

    @Override
    public byte[] generateImportTemplate() {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            List<ExerciseExcelImportRequest> demoData = buildDemoData();

            // 使用 EasyExcel 写入数据
            try (ExcelWriter excelWriter = EasyExcel.write(outputStream, ExerciseExcelImportRequest.class).build()) {

                WriteSheet writeSheet = EasyExcel.writerSheet("习题集导入模板").build();
                excelWriter.write(demoData, writeSheet);

                // 获取底层 POI Workbook 来设置下拉列表
                Workbook workbook = excelWriter.writeContext().writeWorkbookHolder().getWorkbook();
                Sheet sheet = workbook.getSheetAt(0);

                // 设置题型列下拉（假设题型在第2列，索引从0开始 → B列是1）
                setDropdownList(sheet, 0, 2, 2000,
                        new String[]{"单选", "多选", "不定项", "填空", "主观题"});

                // 设置难度列下拉（假设难度在第11列，索引10）
                setDropdownList(sheet, 9, 2, 2000,
                        new String[]{"入门", "简单", "中等", "较难", "困难"});

                excelWriter.finish();
            }

            return outputStream.toByteArray();

        } catch (Exception e) {
            log.error("生成导入模板失败", e);
            throw new BusinessException("生成导入模板失败，请稍后重试");
        }
    }

    // 构造模板示例数据
    private List<ExerciseExcelImportRequest> buildDemoData() {
        List<ExerciseExcelImportRequest> list = new ArrayList<>();

        // 示例1：单选题
        ExerciseExcelImportRequest ex1 = new ExerciseExcelImportRequest();
        ex1.setExerciseType("单选");
        ex1.setTitle("示例-单选题");
        ex1.setContent("太阳系中体积最大的行星是哪一颗？");
        ex1.setOptionA("木星");
        ex1.setOptionB("地球");
        ex1.setOptionC("火星");
        ex1.setOptionD("土星");
        ex1.setCorrectAnswerStr("A");
        ex1.setScore(5);
        ex1.setDifficulty("简单");
        ex1.setAnswerAnalysis("木星是太阳系中体积和质量最大的行星。");
        list.add(ex1);

        // 示例2：填空题
        ExerciseExcelImportRequest ex2 = new ExerciseExcelImportRequest();
        ex2.setExerciseType("填空");
        ex2.setTitle("示例-填空题");
        ex2.setContent("中国的首都是___。");
        ex2.setCorrectAnswerStr("北京");
        ex2.setScore(8);
        ex2.setDifficulty("入门");
        list.add(ex2);

        // 示例3：主观题
        ExerciseExcelImportRequest ex3 = new ExerciseExcelImportRequest();
        ex3.setExerciseType("主观题");
        ex3.setTitle("示例-主观题");
        ex3.setContent("请简述牛顿第一定律的主要内容。");
        ex3.setCorrectAnswerStr("任何物体在不受外力作用时，总保持静止状态或匀速直线运动状态。");
        ex3.setScore(12);
        ex3.setDifficulty("简单");
        list.add(ex3);

        return list;
    }

    /**
     * 设置 Excel 某一列的下拉选项
     */
    private void setDropdownList(Sheet sheet, int columnIndex, int firstRow, int lastRow, String[] options) {
        DataValidationHelper helper = sheet.getDataValidationHelper();
        CellRangeAddressList addressList = new CellRangeAddressList(firstRow, lastRow, columnIndex, columnIndex);

        DataValidationConstraint constraint = helper.createExplicitListConstraint(options);
        DataValidation dataValidation = helper.createValidation(constraint, addressList);

        dataValidation.setShowErrorBox(true);
        dataValidation.setErrorStyle(DataValidation.ErrorStyle.STOP);
        dataValidation.createErrorBox("输入错误", "请从下拉列表中选择有效值！");

        sheet.addValidationData(dataValidation);
    }

    private Integer getCurrentTeacherId() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String header = request.getHeader("Authorization");

        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录或 Token 无效");
        }

        String token = header.substring(7);

        if (!jwtTokenProvider.validateToken(token)) {
            throw new BusinessException(401, "Token 已失效，请重新登录");
        }

        return jwtTokenProvider.getUserIdFromToken(token);
    }
}