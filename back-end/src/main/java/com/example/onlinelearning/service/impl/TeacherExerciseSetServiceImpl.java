package com.example.onlinelearning.service.impl;

import com.alibaba.excel.EasyExcel;
import com.example.onlinelearning.dto.ExerciseDTO;
import com.example.onlinelearning.dto.request.ExerciseExcelImportRequest;
import com.example.onlinelearning.dto.request.ExerciseSetImportRequest;
import com.example.onlinelearning.entity.Exercise;
import com.example.onlinelearning.entity.ExerciseSet;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.listener.ExerciseExcelImportListener;
import com.example.onlinelearning.mapper.ExerciseMapper;
import com.example.onlinelearning.mapper.ExerciseSetMapper;
import com.example.onlinelearning.security.JwtTokenProvider;
import com.example.onlinelearning.service.TeacherExerciseSetService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class TeacherExerciseSetServiceImpl implements TeacherExerciseSetService {

    private final ExerciseSetMapper exerciseSetMapper;
    private final ExerciseMapper exerciseMapper;
    private final JwtTokenProvider jwtTokenProvider;

    // 构造器注入
    public TeacherExerciseSetServiceImpl(
            ExerciseSetMapper exerciseSetMapper,
            ExerciseMapper exerciseMapper,
            JwtTokenProvider jwtTokenProvider) {
        this.exerciseSetMapper = exerciseSetMapper;
        this.exerciseMapper = exerciseMapper;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    /**
     * 从请求头中获取当前登录教师的 userId
     */
    private Integer getCurrentTeacherId() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();

        String header = request.getHeader("Authorization");
        if (header == null || !header.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录或 token 无效");
        }

        String token = header.substring(7);

        if (!jwtTokenProvider.validateToken(token)) {
            throw new BusinessException(401, "token 已失效，请重新登录");
        }

        Integer userId = jwtTokenProvider.getUserIdFromToken(token);

        // 可选：增加角色校验（确保是 teacher）
        String role = jwtTokenProvider.getRoleFromToken(token);
        if (!"teacher".equals(role)) {
            throw new BusinessException(403, "只有教师才能创建习题集");
        }

        return userId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long importByExcel(String title, String description, Integer totalScore,
                              Integer passScore, Integer durationMinutes,
                              MultipartFile file) {

        if (file == null || file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }

        Integer teacherId = getCurrentTeacherId();

        // 1. 创建习题集
        ExerciseSet exerciseSet = new ExerciseSet();
        exerciseSet.setTitle(title);
        exerciseSet.setDescription(description != null ? description : "");
        exerciseSet.setTotalScore(totalScore != null ? totalScore : 100);
        exerciseSet.setPassScore(passScore);
        exerciseSet.setDurationMinutes(durationMinutes != null ? durationMinutes : 60);
        exerciseSet.setSetType("independent");
        exerciseSet.setStatus("published");
        exerciseSet.setTeacherId(teacherId);

        exerciseSetMapper.insert(exerciseSet);
        Long setId = exerciseSet.getSetId();

        // 2. 解析 Excel 文件
        ExerciseExcelImportListener listener = new ExerciseExcelImportListener();
        try {
            EasyExcel.read(file.getInputStream(), ExerciseExcelImportRequest.class, listener)
                    .sheet()
                    .doRead();
        } catch (Exception e) {
            log.error("Excel解析失败", e);
            throw new BusinessException("Excel 文件解析失败：" + e.getMessage());
        }

        List<Exercise> exercises = listener.getExercises();
        if (exercises.isEmpty()) {
            throw new BusinessException("未解析到任何有效习题，请检查文件内容");
        }

        // 3. 批量插入习题
        for (int i = 0; i < exercises.size(); i++) {
            Exercise ex = exercises.get(i);
            ex.setSetId(setId);
            ex.setQuestionOrder(i + 1);
            exerciseMapper.insert(ex);
        }

        log.info("教师(userId={}) 通过Excel成功创建习题集 setId={}, 共{}道题", teacherId, setId, exercises.size());
        return setId;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createManually(ExerciseSetImportRequest dto) {
        if (dto == null || dto.getTitle() == null || dto.getExercises() == null || dto.getExercises().isEmpty()) {
            throw new BusinessException("习题集标题和习题列表不能为空");
        }

        Integer teacherId = getCurrentTeacherId();

        // 1. 创建习题集
        ExerciseSet exerciseSet = new ExerciseSet();
        exerciseSet.setTitle(dto.getTitle());
        exerciseSet.setDescription(dto.getDescription() != null ? dto.getDescription() : "");
        exerciseSet.setTotalScore(dto.getTotalScore() != null ? dto.getTotalScore() : 100);
        exerciseSet.setPassScore(dto.getPassScore());
        exerciseSet.setDurationMinutes(dto.getDurationMinutes() != null ? dto.getDurationMinutes() : 60);
        exerciseSet.setSetType("independent");
        exerciseSet.setStatus(dto.getStatus() != null ? dto.getStatus() : "published");
        exerciseSet.setTeacherId(teacherId);

        exerciseSetMapper.insert(exerciseSet);
        Long setId = exerciseSet.getSetId();

        // 2. 批量保存习题
        List<ExerciseDTO> dtoList = dto.getExercises();
        for (int i = 0; i < dtoList.size(); i++) {
            ExerciseDTO item = dtoList.get(i);
            Exercise exercise = new Exercise();

            exercise.setSetId(setId);
            exercise.setQuestionOrder(i + 1);
            exercise.setTitle(item.getTitle());
            exercise.setContent(item.getContent());
            exercise.setExerciseType(item.getExerciseType());
            exercise.setOptions(item.getOptions());
            exercise.setCorrectAnswer(item.getCorrectAnswer());
            exercise.setAnswerAnalysis(item.getAnswerAnalysis());
            exercise.setScore(item.getScore() != null ? item.getScore() : 5);
            exercise.setDifficulty(item.getDifficulty());

            exerciseMapper.insert(exercise);
        }

        log.info("教师(userId={}) 手动创建习题集 setId={}, 共{}道题", teacherId, setId, dtoList.size());
        return setId;
    }

    @Override
    public byte[] generateImportTemplate() {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            List<ExerciseExcelImportRequest> demoData = buildDemoData();

            EasyExcel.write(outputStream, ExerciseExcelImportRequest.class)
                    .sheet("独立习题集导入模板")
                    .doWrite(demoData);

            return outputStream.toByteArray();
        } catch (Exception e) {
            log.error("生成模板失败", e);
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
}