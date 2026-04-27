package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.AnswerItemDTO;
import com.example.onlinelearning.dto.request.SubmitExerciseSetRequest;
import com.example.onlinelearning.entity.Exercise;
import com.example.onlinelearning.entity.ExerciseRecord;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.ExerciseMapper;
import com.example.onlinelearning.mapper.ExerciseRecordMapper;
import com.example.onlinelearning.mapper.ExerciseSetMapper;
import com.example.onlinelearning.service.ExerciseRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Slf4j
@Service
public class ExerciseRecordServiceImpl implements ExerciseRecordService {

    @Autowired
    private ExerciseRecordMapper exerciseRecordMapper;

    @Autowired
    private ExerciseMapper exerciseMapper;

    @Autowired
    private ExerciseSetMapper exerciseSetMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int submitWholeExerciseSet(SubmitExerciseSetRequest dto, Integer userId) {
        if (dto == null || dto.getSetId() == null || dto.getAnswerItems() == null || dto.getAnswerItems().isEmpty()) {
            throw new BusinessException(400, "提交数据不能为空");
        }

        if (userId == null) {
            throw new BusinessException(401, "用户未登录");
        }

        log.info("用户 {} 开始提交习题集 {}", userId, dto.getSetId());

        int totalObtainedScore = 0;
        int successCount = 0;

        for (AnswerItemDTO item : dto.getAnswerItems()) {
            try {
                Exercise exercise = exerciseMapper.selectByPrimaryKey(item.getExerciseId());
                if (exercise == null) {
                    log.warn("题目不存在，exerciseId={}", item.getExerciseId());
                    continue;
                }

                ExerciseRecord record = new ExerciseRecord();

                record.setUserId(userId);
                record.setSetId(dto.getSetId());
                record.setExerciseId(item.getExerciseId());
                record.setSubmitTime(new Date());

                // 处理用户答案（兼容单选、多选、填空、主观题）
                String userAnswerStr = buildUserAnswerString(item);
                record.setUserAnswer(userAnswerStr);

                // 客观题自动评分，主观题待批改
                if (isObjectiveQuestion(exercise.getExerciseType())) {
                    boolean isCorrect = checkAnswer(exercise, item);
                    record.setIsCorrect(isCorrect);
                    record.setScoreObtained(isCorrect ? exercise.getScore() : 0);
                    record.setReviewStatus("reviewed");
                    totalObtainedScore += record.getScoreObtained();
                } else {
                    // 主观题
                    record.setScoreObtained(0);
                    record.setIsCorrect(null);
                    record.setReviewStatus("pending");
                }

                // 插入记录（使用你 Mapper 中已有的 insert 方法）
                int rows = exerciseRecordMapper.insert(record);
                if (rows > 0) {
                    successCount++;
                }

            } catch (Exception e) {
                log.error("处理单题失败 exerciseId={}", item.getExerciseId(), e);
                // 单题失败不影响整体提交，继续其他题
            }
        }

        // 更新习题集提交次数（如果你的 Mapper 支持）
        try {
            exerciseSetMapper.incrementSubmitCount(dto.getSetId());
        } catch (Exception e) {
            log.warn("更新习题集提交次数失败", e);
        }

        log.info("习题集提交完成 setId={}, 用户={}, 成功{}道题, 得分={}",
                dto.getSetId(), userId, successCount, totalObtainedScore);

        return totalObtainedScore;
    }

    /**
     * 统一处理前端提交的答案
     */
    private String buildUserAnswerString(AnswerItemDTO item) {
        if (item.getContent() != null && !item.getContent().trim().isEmpty()) {
            return item.getContent().trim();                    // 主观题
        }

        // 多选题 / 填空题使用 userAnswerArray
        if (item.getUserAnswerArray() != null && !item.getUserAnswerArray().isEmpty()) {
            return item.getUserAnswerArray().stream()
                    .filter(s -> s != null && !s.trim().isEmpty())
                    .map(String::trim)
                    .collect(java.util.stream.Collectors.joining(","));
        }

        // 单选用 userAnswer
        if (item.getUserAnswer() != null && !item.getUserAnswer().trim().isEmpty()) {
            return item.getUserAnswer().trim();
        }

        return "";
    }

    /**
     * 判断是否为客观题（可自动评分）
     */
    private boolean isObjectiveQuestion(String exerciseType) {
        if (exerciseType == null) return false;
        return exerciseType.equals("single_choice") ||
                exerciseType.equals("multiple_choice") ||
                exerciseType.equals("indefinite_choice") ||
                exerciseType.equals("fill_blank") ||
                exerciseType.equals("true_false");
    }

    /**
     * 简单答案比对（可后续优化）
     */
    private boolean checkAnswer(Exercise exercise, AnswerItemDTO userAnswer) {
        if (exercise.getCorrectAnswer() == null) {
            return false;
        }

        String correctStr = exercise.getCorrectAnswer().trim();
        String userStr = buildUserAnswerString(userAnswer);

        if (userStr == null || userStr.isEmpty()) {
            return false;
        }

        String cleanCorrect = cleanJsonQuotes(correctStr, exercise.getExerciseType());
        String cleanUser = cleanJsonQuotes(userStr, exercise.getExerciseType());

        // 多选 / 不定项（忽略顺序）
        if ("multiple_choice".equals(exercise.getExerciseType()) ||
                "indefinite_choice".equals(exercise.getExerciseType())) {

            String[] correctArr = splitAndTrim(cleanCorrect);
            String[] userArr = splitAndTrim(cleanUser);

            java.util.Arrays.sort(correctArr);
            java.util.Arrays.sort(userArr);
            return java.util.Arrays.equals(correctArr, userArr);
        }

        // 其他题型（单选、填空、区间题等）—— 直接字符串比较（支持 [0,1] 这种格式）
        return cleanCorrect.equalsIgnoreCase(cleanUser);
    }

    /**
     * 清理 JSON 字符串中的引号
     */
    private String cleanJsonQuotes(String str, String exerciseType) {
        if (str == null) return "";

        str = str.trim();

        // 1. 如果是多选或不定项，选择题类 → 去掉所有 [ ] " 和空格，转成 A,B,C 格式
        if ("multiple_choice".equals(exerciseType) || "indefinite_choice".equals(exerciseType)) {
            // 去掉 [ ] " 空格
            return str.replaceAll("[\\[\\]\"\\s]", "");
        }

        // 2. 其他题型（填空题、区间题、主观题等）→ 只去掉最外层双引号，保留 []
        if (str.startsWith("\"") && str.endsWith("\"") && str.length() > 1) {
            str = str.substring(1, str.length() - 1).trim();
        }

        return str;
    }

    /**
     * 把逗号分隔的字符串拆分成数组，并去掉每个元素的空格
     */
    private String[] splitAndTrim(String str) {
        if (str == null || str.isEmpty()) return new String[0];
        return java.util.Arrays.stream(str.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .toArray(String[]::new);
    }

    // ==================== 接口其他方法实现（保持完整） ====================

    @Override
    public int submitExerciseRecord(ExerciseRecord record) {
        return exerciseRecordMapper.insert(record);
    }

    @Override
    public List<ExerciseRecord> getUserRecordsBySetId(Integer userId, Long setId) {
        return exerciseRecordMapper.selectByUserIdAndSetId(userId, setId);
    }

    @Override
    public ExerciseRecord getRecordById(Long id) {
        return exerciseRecordMapper.selectByPrimaryKey(id);
    }

    @Override
    public int updateRecord(ExerciseRecord record) {
        return exerciseRecordMapper.updateByPrimaryKeySelective(record);
    }

    @Override
    public List<ExerciseRecord> getUserAllExerciseRecords(Integer userId) {
        return exerciseRecordMapper.selectByUserId(userId);
    }

    @Override
    public int countSubmittedByUserAndSet(Integer userId, Long setId) {
        return exerciseRecordMapper.countSubmittedByUserAndSet(userId, setId);
    }
}