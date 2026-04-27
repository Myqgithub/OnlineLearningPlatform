package com.example.onlinelearning.listener;

import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.fastjson2.JSON;
import com.example.onlinelearning.dto.request.ExerciseExcelImportRequest;
import com.example.onlinelearning.entity.Exercise;
import com.example.onlinelearning.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * 习题 Excel 导入 Listener（支持返回总分）
 */
@Slf4j
public class ExerciseExcelImportListener extends AnalysisEventListener<ExerciseExcelImportRequest> {

    private final List<Exercise> exercises = new ArrayList<>();
    private int rowIndex = 1;           // 当前处理行号（从1开始，跳过表头）

    /**
     * 每解析一行调用一次
     */
    @Override
    public void invoke(ExerciseExcelImportRequest dto, AnalysisContext context) {
        rowIndex++;

        if (dto == null || !StringUtils.hasText(dto.getContent())) {
            log.warn("第 {} 行题目内容为空，已跳过", rowIndex);
            return;
        }

        try {
            Exercise exercise = convertToExercise(dto);
            exercises.add(exercise);
        } catch (Exception e) {
            log.error("第 {} 行解析失败", rowIndex, e);
            throw new BusinessException(400, "第 " + rowIndex + " 行数据错误：" + e.getMessage());
        }
    }

    /**
     * 所有数据解析完成后调用
     */
    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        log.info("Excel 解析完成，共解析 {} 道习题", exercises.size());
    }

    /**
     * 核心转换方法
     */
    private Exercise convertToExercise(ExerciseExcelImportRequest dto) {
        Exercise exercise = new Exercise();

        exercise.setTitle(dto.getTitle());
        exercise.setContent(dto.getContent());
        exercise.setScore(dto.getScore() != null ? dto.getScore() : 5);
        exercise.setDifficulty(validateDifficulty(dto.getDifficulty()));
        exercise.setAnswerAnalysis(dto.getAnswerAnalysis());
        exercise.setExerciseType(validateExerciseType(dto.getExerciseType()));

        // 处理选项和正确答案
        processOptionsAndAnswer(exercise, dto);

        return exercise;
    }

    /**
     * 处理选项和正确答案（核心逻辑）
     */
    private void processOptionsAndAnswer(Exercise exercise, ExerciseExcelImportRequest dto) {
        String type = exercise.getExerciseType();
        List<String> options = new ArrayList<>();

        if (isChoiceType(type)) {
            if (StringUtils.hasText(dto.getOptionA())) options.add(dto.getOptionA().trim());
            if (StringUtils.hasText(dto.getOptionB())) options.add(dto.getOptionB().trim());
            if (StringUtils.hasText(dto.getOptionC())) options.add(dto.getOptionC().trim());
            if (StringUtils.hasText(dto.getOptionD())) options.add(dto.getOptionD().trim());

            if (options.size() < 2) {
                throw new BusinessException("选择题至少需要两个选项");
            }
            exercise.setOptions(JSON.toJSONString(options));
        } else {
            exercise.setOptions(null);
        }

        String answerStr = dto.getCorrectAnswerStr();
        if (!StringUtils.hasText(answerStr)) {
            throw new BusinessException("正确答案不能为空");
        }

        Object correctAnswer = convertCorrectAnswer(answerStr.trim(), type, options);
        exercise.setCorrectAnswer(JSON.toJSONString(correctAnswer));
    }

    /**
     * 校验并规范化题型
     */
    private String validateExerciseType(String type) {
        if (!StringUtils.hasText(type)) {
            throw new BusinessException("题型不能为空");
        }
        String t = type.trim().toLowerCase();
        return switch (t) {
            case "single_choice", "单选", "单选题" -> "single_choice";
            case "multiple_choice", "多选", "多选题" -> "multiple_choice";
            case "indefinite_choice", "不定项", "不定项选择" -> "indefinite_choice";
            case "fill_blank", "填空", "填空题" -> "fill_blank";
            case "subjective", "主观", "主观题", "简答" -> "subjective";
            default -> throw new BusinessException("不支持的题型：" + type);
        };
    }

    /**
     * 校验难度
     */
    private String validateDifficulty(String difficulty) {
        if (!StringUtils.hasText(difficulty)) {
            return "medium";
        }

        String d = difficulty.trim();

        return switch (d) {
            case "入门", "beginner" -> "beginner";
            case "简单", "easy"     -> "easy";
            case "中等", "medium"   -> "medium";
            case "较难", "hard" -> "hard";
            case "困难", "expert"   -> "expert";
            default -> throw new BusinessException(
                    "第 " + rowIndex + " 行难度值无效！请使用以下值：入门/简单/较难/困难");
        };
    }

    private boolean isChoiceType(String type) {
        return "single_choice".equals(type) ||
                "multiple_choice".equals(type) ||
                "indefinite_choice".equals(type);
    }

    private Object convertCorrectAnswer(String answerStr, String type, List<String> options) {
        return switch (type) {
            case "single_choice" -> {
                if (answerStr.length() != 1 || !Character.isUpperCase(answerStr.charAt(0))) {
                    throw new BusinessException("单选题正确答案应为单个大写字母（如 A）");
                }
                yield answerStr.toUpperCase();
            }
            case "multiple_choice", "indefinite_choice" -> {
                String[] parts = answerStr.split("[,，]");
                List<String> list = new ArrayList<>();
                for (String p : parts) {
                    String trimmed = p.trim().toUpperCase();
                    if (!trimmed.isEmpty()) list.add(trimmed);
                }
                if (list.isEmpty()) throw new BusinessException("多选题正确答案不能为空");
                yield list;
            }
            case "fill_blank" -> {
                String[] answers = answerStr.split("[|｜]");
                List<String> list = new ArrayList<>();
                for (String ans : answers) {
                    if (StringUtils.hasText(ans)) list.add(ans.trim());
                }
                if (list.isEmpty()) throw new BusinessException("填空题至少需要一个答案");
                yield list;
            }
            case "subjective" -> answerStr;
            default -> throw new BusinessException("不支持的题型：" + type);
        };
    }

    // ==================== 新增方法：获取解析后的总分 ====================
    public int getTotalScore() {
        return exercises.stream()
                .mapToInt(ex -> ex.getScore() != null ? ex.getScore() : 0)
                .sum();
    }

    public List<Exercise> getExercises() {
        return exercises;
    }
}