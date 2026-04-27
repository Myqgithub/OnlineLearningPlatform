package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.SubmitExerciseSetRequest;
import com.example.onlinelearning.security.JwtTokenProvider;
import com.example.onlinelearning.service.ExerciseRecordService;
import com.example.onlinelearning.service.ExerciseSetService;
import com.example.onlinelearning.vo.ExerciseSetDetailVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@Slf4j
@RestController
@RequestMapping("/api/exercise-set")
public class ExerciseSetController {

    @Autowired
    private ExerciseSetService exerciseSetService;

    @Autowired
    private ExerciseRecordService exerciseRecordService;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    /**
     * 获取习题集详情（含所有习题） - 供 Main.vue 使用
     */
    @GetMapping("/{setId}/detail")
    public Result getExerciseSetDetail(@PathVariable Long setId) {
        log.info("获取习题集答题详情 setId: {}", setId);
        try {
            // 使用你之前实现的 VO（ExerciseSetDetailVO）
            ExerciseSetDetailVO vo = exerciseSetService.getExerciseSetDetailForAnswer(setId);
            return Result.success(vo);
        } catch (Exception e) {
            log.error("获取习题集详情失败", e);
            return Result.error(500, "获取习题集失败：" + e.getMessage());
        }
    }

    /**
     * 提交整套习题集作答
     */
    @PostMapping("/submit")
    public Result<Integer> submitExerciseSet(@RequestBody SubmitExerciseSetRequest dto, HttpServletRequest request) {
        // 从请求头获取 token 并解析 userId
        Integer userId = getUserIdFromToken(request);

        if (userId == null) {
            return Result.error(401, "用户未登录，请重新登录");
        }

        if (dto == null || dto.getSetId() == null) {
            return Result.error(400, "习题集ID不能为空");
        }

        log.info("用户 {} 提交习题集 {}", userId, dto.getSetId());

        try {
            int score = exerciseRecordService.submitWholeExerciseSet(dto, userId);
            return Result.success(score);
        } catch (Exception e) {
            log.error("提交习题集失败", e);
            return Result.error(500, "提交失败：" + e.getMessage());
        }
    }

    /**
     * 从 HttpServletRequest 中获取当前用户ID
     */
    private Integer getUserIdFromToken(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }

        String token = authHeader.substring(7);   // 去掉 "Bearer "
        try {
            return jwtTokenProvider.getUserIdFromToken(token);
        } catch (Exception e) {
            log.warn("Token 解析失败: {}", e.getMessage());
            return null;
        }
    }
}