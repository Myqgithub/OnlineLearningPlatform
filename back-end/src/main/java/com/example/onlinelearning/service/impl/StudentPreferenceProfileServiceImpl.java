package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.request.StudentPreferenceSubmitRequest;
import com.example.onlinelearning.dto.response.StudentPreferenceDetailResponse;
import com.example.onlinelearning.dto.response.StudentPreferenceStatusResponse;
import com.example.onlinelearning.entity.StudentPreferenceProfile;
import com.example.onlinelearning.entity.User;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.StudentPreferenceProfileMapper;
import com.example.onlinelearning.mapper.UserMapper;
import com.example.onlinelearning.service.UserPortraitService;
import com.example.onlinelearning.service.StudentPreferenceProfileService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class StudentPreferenceProfileServiceImpl implements StudentPreferenceProfileService {

    private static final Set<String> GRADE_SET = Set.of("G1", "G2", "G3");
    private static final Set<String> SUBJECT_SET = Set.of("PHYSICS", "CHEMISTRY", "BIOLOGY", "POLITICS", "HISTORY", "GEOGRAPHY");
    private static final Set<String> BASIC_LEVEL_SET = Set.of("LOW", "MEDIUM", "HIGH");
    private static final Set<String> RESOURCE_TYPE_SET = Set.of("VIDEO", "EXERCISE", "DOCUMENT");
    private static final Set<String> QUESTION_TYPE_SET = Set.of("SINGLE_CHOICE", "MULTIPLE_CHOICE", "UNCERTAIN_CHOICE", "FILL_BLANK", "SUBJECTIVE");
    private static final Set<String> STUDY_HABIT_SET = Set.of("MORNING", "AFTERNOON", "EVENING", "WEEKEND_INTENSIVE", "BALANCED");
    private static final Set<String> ACTIVE_TIME_SLOT_SET = Set.of("6-8", "8-12", "14-18", "19-23");
    private static final Set<String> AVG_DAILY_DURATION_SET = Set.of("<=1H", "1-2H", "2-4H", "4-6H", ">=6H");

    @Autowired
    private StudentPreferenceProfileMapper profileMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserPortraitService userPortraitService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void initializeProfileForNewStudent(Integer userId) {
        StudentPreferenceProfile existing = profileMapper.findByUserId(userId);
        if (existing != null) {
            return;
        }
        StudentPreferenceProfile profile = new StudentPreferenceProfile();
        profile.setUserId(userId);
        profile.setStatus("PENDING");
        profile.setSelectedSubjectsJson("[]");
        profile.setPreferredResourceTypesJson("[]");
        profile.setPreferredQuestionTypesJson("[]");
        int rows = profileMapper.insertProfile(profile);
        if (rows == 0) {
            throw new BusinessException("偏好档案初始化失败");
        }
    }

    @Override
    public StudentPreferenceStatusResponse getPreferenceStatus(Integer userId) {
        ensureStudentUser(userId);
        StudentPreferenceProfile profile = profileMapper.findByUserId(userId);
        StudentPreferenceStatusResponse response = new StudentPreferenceStatusResponse();
        response.setNeedCompletePreference(profile == null || !"SUBMITTED".equals(profile.getStatus()));
        return response;
    }

    @Override
    public StudentPreferenceDetailResponse getPreferenceDetail(Integer userId) {
        ensureStudentUser(userId);
        StudentPreferenceProfile profile = profileMapper.findByUserId(userId);
        if (profile == null) {
            initializeProfileForNewStudent(userId);
            profile = profileMapper.findByUserId(userId);
        }
        StudentPreferenceDetailResponse response = new StudentPreferenceDetailResponse();
        response.setStatus(profile.getStatus());
        response.setGrade(profile.getGrade());
        response.setSubjectSelectionType(profile.getSubjectSelectionType());
        response.setSelectedSubjects(parseStringList(profile.getSelectedSubjectsJson()));
        response.setBasicLevel(profile.getBasicLevel());
        response.setPreferredResourceTypes(parseStringList(profile.getPreferredResourceTypesJson()));
        response.setPreferredQuestionTypes(parseStringList(profile.getPreferredQuestionTypesJson()));
        response.setStudyHabit(profile.getStudyHabit());
        response.setActiveTimeSlot(profile.getActiveTimeSlot());
        response.setAvgDailyDuration(profile.getAvgDailyDuration());
        return response;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitPreference(Integer userId, StudentPreferenceSubmitRequest request) {
        ensureStudentUser(userId);
        validateRequest(request);

        StudentPreferenceProfile profile = profileMapper.findByUserId(userId);
        if (profile == null) {
            initializeProfileForNewStudent(userId);
            profile = profileMapper.findByUserId(userId);
        }

        try {
            profile.setStatus("SUBMITTED");
            profile.setGrade(request.getGrade());
            profile.setSubjectSelectionType(request.getSubjectSelectionType());
            profile.setSelectedSubjectsJson(objectMapper.writeValueAsString(request.getSelectedSubjects()));
            profile.setBasicLevel(request.getBasicLevel());
            profile.setPreferredResourceTypesJson(objectMapper.writeValueAsString(request.getPreferredResourceTypes()));
            profile.setPreferredQuestionTypesJson(objectMapper.writeValueAsString(request.getPreferredQuestionTypes()));
            profile.setStudyHabit(request.getStudyHabit());
            profile.setActiveTimeSlot(request.getActiveTimeSlot());
            profile.setAvgDailyDuration(request.getAvgDailyDuration());
        } catch (Exception e) {
            throw new BusinessException("偏好档案序列化失败");
        }

        int rows = profileMapper.updateProfileSubmission(profile);
        if (rows == 0) {
            throw new BusinessException("偏好档案提交失败");
        }

        // 显式问卷提交后，立即触发一次画像更新（冷启动）
        userPortraitService.updatePortraitForUser(userId);
    }

    private void validateRequest(StudentPreferenceSubmitRequest request) {
        if (request == null) {
            throw new BusinessException("提交内容不能为空");
        }
        if (request.getGrade() == null || !GRADE_SET.contains(request.getGrade())) {
            throw new BusinessException("年级参数不合法");
        }
        if (request.getSelectedSubjects() == null || request.getSelectedSubjects().size() != 3) {
            throw new BusinessException("选科必须为6选3");
        }
        Set<String> subjectSet = new HashSet<>(request.getSelectedSubjects());
        if (subjectSet.size() != 3 || !SUBJECT_SET.containsAll(subjectSet)) {
            throw new BusinessException("选科参数不合法");
        }
        if ("G1".equals(request.getGrade()) && !"EXPECTED".equals(request.getSubjectSelectionType())) {
            throw new BusinessException("高一学生选科类型必须为EXPECTED");
        }
        if (("G2".equals(request.getGrade()) || "G3".equals(request.getGrade()))
                && !"CONFIRMED".equals(request.getSubjectSelectionType())) {
            throw new BusinessException("高二高三选科类型必须为CONFIRMED");
        }
        if (request.getBasicLevel() == null || !BASIC_LEVEL_SET.contains(request.getBasicLevel())) {
            throw new BusinessException("基础水平参数不合法");
        }
        if (request.getPreferredResourceTypes() == null || request.getPreferredResourceTypes().isEmpty()) {
            throw new BusinessException("请至少选择一种资源偏好形式");
        }
        Set<String> resourceSet = new HashSet<>(request.getPreferredResourceTypes());
        if (!RESOURCE_TYPE_SET.containsAll(resourceSet)) {
            throw new BusinessException("资源偏好参数不合法");
        }
        if (request.getPreferredQuestionTypes() == null || request.getPreferredQuestionTypes().isEmpty()) {
            throw new BusinessException("请至少选择一种偏好题型");
        }
        Set<String> questionSet = new HashSet<>(request.getPreferredQuestionTypes());
        if (!QUESTION_TYPE_SET.containsAll(questionSet)) {
            throw new BusinessException("偏好题型参数不合法");
        }
        if (request.getStudyHabit() == null || !STUDY_HABIT_SET.contains(request.getStudyHabit())) {
            throw new BusinessException("学习习惯参数不合法");
        }
        if (request.getActiveTimeSlot() == null || !ACTIVE_TIME_SLOT_SET.contains(request.getActiveTimeSlot())) {
            throw new BusinessException("活跃时间段参数不合法");
        }
        if (request.getAvgDailyDuration() == null || !AVG_DAILY_DURATION_SET.contains(request.getAvgDailyDuration())) {
            throw new BusinessException("平均每日学习时长参数不合法");
        }
    }

    private void ensureStudentUser(Integer userId) {
        User user = userMapper.findById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!"student".equals(user.getRole())) {
            throw new BusinessException("当前用户不是学生身份");
        }
    }

    private List<String> parseStringList(String json) {
        try {
            if (json == null || json.trim().isEmpty()) {
                return Collections.emptyList();
            }
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
