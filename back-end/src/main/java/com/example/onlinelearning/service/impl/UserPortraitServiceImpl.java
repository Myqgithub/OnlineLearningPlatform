package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.response.UserPortraitResponse;
import com.example.onlinelearning.entity.StudentPreferenceProfile;
import com.example.onlinelearning.entity.UserPortrait;
import com.example.onlinelearning.entity.UserTagWeight;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.StudentPreferenceProfileMapper;
import com.example.onlinelearning.mapper.UserPortraitMapper;
import com.example.onlinelearning.service.UserPortraitService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.annotation.Resource;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Slf4j
@Service
public class UserPortraitServiceImpl implements UserPortraitService {

    private static final double EXPLICIT_WEIGHT = 0.65;
    private static final double IMPLICIT_WEIGHT = 0.35;
    private static final int WINDOW_DAYS = 30;
    private static final int HALF_LIFE_DAYS = 7; // 时间衰减半衰期

    @Resource
    private StudentPreferenceProfileMapper studentPreferenceProfileMapper;

    @Resource
    private UserPortraitMapper userPortraitMapper;

    @Resource
    private ObjectMapper objectMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePortraitForUser(Integer userId) {
        if (userId == null) throw new BusinessException("userId不能为空");

        Map<String, Double> explicit = buildExplicitTagScores(userId);
        Map<String, Double> implicit = buildImplicitTagScores(userId);

        Map<String, Double> merged = mergeAndNormalize(explicit, implicit);

        persistTagWeights(userId, "EXPLICIT", explicit);
        persistTagWeights(userId, "IMPLICIT", implicit);
        persistTagWeights(userId, "MERGED", merged);

        String portraitJson = buildPortraitJson(userId, explicit, implicit, merged);
        userPortraitMapper.upsertUserPortrait(userId, portraitJson);
    }

    @Override
    public UserPortraitResponse getPortraitForUser(Integer userId) {
        if (userId == null) throw new BusinessException("userId不能为空");
        UserPortrait row = userPortraitMapper.selectUserPortrait(userId);
        if (row == null || row.getPortraitJson() == null) {
            return null;
        }
        try {
            Map<String, Object> map = objectMapper.readValue(row.getPortraitJson(), new TypeReference<Map<String, Object>>() {});
            UserPortraitResponse resp = new UserPortraitResponse();
            resp.setUserId(userId);
            resp.setTopSubjects(safeListOfMap(map.get("topSubjects")));
            resp.setTopResourceTypes(safeListOfMap(map.get("topResourceTypes")));
            resp.setTopQuestionTypes(safeListOfMap(map.get("topQuestionTypes")));
            resp.setExplicit(safeMap(map.get("explicit")));
            resp.setImplicit(safeMap(map.get("implicit")));
            resp.setUpdatedAt(row.getUpdatedAt() == null ? null : row.getUpdatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            return resp;
        } catch (Exception e) {
            log.warn("画像JSON解析失败 userId={}", userId, e);
            return null;
        }
    }

    private Map<String, Double> buildExplicitTagScores(Integer userId) {
        StudentPreferenceProfile profile = studentPreferenceProfileMapper.findByUserId(userId);
        if (profile == null || !"SUBMITTED".equals(profile.getStatus())) {
            return Collections.emptyMap();
        }

        Map<String, Double> scores = new HashMap<>();

        List<String> selectedSubjects = parseStringList(profile.getSelectedSubjectsJson());
        for (String s : selectedSubjects) {
            // PHYSICS/CHEMISTRY/... -> SUBJECT_x
            String tag = "SUBJECT_" + mapSubjectToNumber(s);
            if (tag != null) scores.put(tag, 1.0);
        }

        List<String> preferredResourceTypes = parseStringList(profile.getPreferredResourceTypesJson());
        for (String t : preferredResourceTypes) {
            scores.put("RESOURCE_TYPE_" + t.toLowerCase(), 1.0);
        }

        List<String> preferredQuestionTypes = parseStringList(profile.getPreferredQuestionTypesJson());
        for (String q : preferredQuestionTypes) {
            scores.put("QUESTION_TYPE_" + q, 1.0);
        }

        if (profile.getBasicLevel() != null) {
            scores.put("BASIC_LEVEL_" + profile.getBasicLevel(), 1.0);
        }
        if (profile.getActiveTimeSlot() != null) {
            scores.put("ACTIVE_TIME_" + profile.getActiveTimeSlot(), 1.0);
        }
        if (profile.getAvgDailyDuration() != null) {
            scores.put("AVG_DAILY_DURATION_" + profile.getAvgDailyDuration(), 1.0);
        }

        return normalize01(scores);
    }

    private Map<String, Double> buildImplicitTagScores(Integer userId) {
        Date since = daysAgo(WINDOW_DAYS);
        Map<String, Double> scores = new HashMap<>();

        double lambda = Math.log(2.0) / HALF_LIFE_DAYS; // exp(-lambda * days)

        List<Map<String, Object>> subjectStats = userPortraitMapper.aggregateImplicitSubjectStatsDecayed(userId, since, lambda);
        for (Map<String, Object> row : subjectStats) {
            Integer subject = asInt(row.get("subject"));
            double viewScore = asDouble(row.get("viewScore"));
            double studySecondsScore = asDouble(row.get("studySecondsScore"));

            if (subject == null) continue;
            double score = viewScore * 1.0 + (studySecondsScore / 60.0) * 2.0; // 学习时长权重更高
            scores.put("SUBJECT_" + subject, score);
        }

        List<Map<String, Object>> typeStats = userPortraitMapper.aggregateImplicitResourceTypeStatsDecayed(userId, since, lambda);
        for (Map<String, Object> row : typeStats) {
            String resourceType = row.get("resourceType") == null ? null : String.valueOf(row.get("resourceType"));
            double viewScore = asDouble(row.get("viewScore"));
            double studySecondsScore = asDouble(row.get("studySecondsScore"));
            if (resourceType == null) continue;
            double score = viewScore * 1.0 + (studySecondsScore / 60.0) * 2.0;
            scores.put("RESOURCE_TYPE_" + resourceType, score);
        }

        // 练习正确率：把薄弱点转为隐式标签（WEAK_*），用于“补弱推荐”
        Map<String, Double> weak = buildWeaknessTagScores(userId, since);
        scores.putAll(weak);

        return normalize01(scores);
    }

    private Map<String, Double> buildWeaknessTagScores(Integer userId, Date since) {
        Map<String, Double> out = new HashMap<>();

        List<Map<String, Object>> bySubject = userPortraitMapper.aggregateExerciseAccuracyBySubject(userId, since);
        for (Map<String, Object> row : bySubject) {
            Integer subject = asInt(row.get("subject"));
            int attempts = asInt(row.get("attempts"));
            int correctCount = asInt(row.get("correctCount"));
            if (subject == null || attempts <= 0) continue;
            double acc = correctCount * 1.0 / attempts;
            double weakness = (1.0 - acc) * Math.log(1.0 + attempts);
            if (weakness > 0) {
                out.put("WEAK_SUBJECT_" + subject, weakness);
            }
        }

        List<Map<String, Object>> byType = userPortraitMapper.aggregateExerciseAccuracyByQuestionType(userId, since);
        for (Map<String, Object> row : byType) {
            String type = row.get("exerciseType") == null ? null : String.valueOf(row.get("exerciseType"));
            int attempts = asInt(row.get("attempts"));
            int correctCount = asInt(row.get("correctCount"));
            if (type == null || attempts <= 0) continue;
            double acc = correctCount * 1.0 / attempts;
            double weakness = (1.0 - acc) * Math.log(1.0 + attempts);
            if (weakness > 0) {
                out.put("WEAK_QUESTION_TYPE_" + type, weakness);
            }
        }

        return out;
    }

    private Map<String, Double> mergeAndNormalize(Map<String, Double> explicit, Map<String, Double> implicit) {
        Map<String, Double> merged = new HashMap<>();
        Set<String> keys = new HashSet<>();
        keys.addAll(explicit.keySet());
        keys.addAll(implicit.keySet());

        for (String k : keys) {
            double e = explicit.getOrDefault(k, 0.0);
            double i = implicit.getOrDefault(k, 0.0);
            double m = EXPLICIT_WEIGHT * e + IMPLICIT_WEIGHT * i;
            merged.put(k, m);
        }
        return normalize01(merged);
    }

    private void persistTagWeights(Integer userId, String source, Map<String, Double> scores) {
        for (Map.Entry<String, Double> e : scores.entrySet()) {
            String tagKey = e.getKey();
            UserTagWeight row = new UserTagWeight();
            row.setUserId(userId);
            row.setTagType(inferTagType(tagKey));
            row.setTagKey(tagKey);
            row.setWeight(e.getValue());
            row.setSource(source);
            userPortraitMapper.upsertUserTagWeight(row);
        }
    }

    private String buildPortraitJson(Integer userId,
                                    Map<String, Double> explicit,
                                    Map<String, Double> implicit,
                                    Map<String, Double> merged) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("userId", userId);
        out.put("windowDays", WINDOW_DAYS);
        out.put("halfLifeDays", HALF_LIFE_DAYS);
        out.put("weights", Map.of("explicit", EXPLICIT_WEIGHT, "implicit", IMPLICIT_WEIGHT));

        out.put("topSubjects", topN(merged, "SUBJECT_", 3));
        out.put("topResourceTypes", topN(merged, "RESOURCE_TYPE_", 3));
        out.put("topQuestionTypes", topN(merged, "QUESTION_TYPE_", 3));
        out.put("weakSubjects", topN(implicit, "WEAK_SUBJECT_", 3));
        out.put("weakQuestionTypes", topN(implicit, "WEAK_QUESTION_TYPE_", 3));

        out.put("explicit", Map.of(
                "tags", topN(explicit, "", 20)
        ));
        out.put("implicit", Map.of(
                "tags", topN(implicit, "", 20)
        ));

        try {
            return objectMapper.writeValueAsString(out);
        } catch (Exception e) {
            throw new BusinessException("画像序列化失败");
        }
    }

    private List<Map<String, Object>> topN(Map<String, Double> scores, String prefix, int n) {
        List<Map<String, Object>> list = new ArrayList<>();
        scores.entrySet().stream()
                .filter(e -> prefix == null || prefix.isEmpty() || e.getKey().startsWith(prefix))
                .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                .limit(n)
                .forEach(e -> {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("tag", e.getKey());
                    row.put("weight", round4(e.getValue()));
                    list.add(row);
                });
        return list;
    }

    private Map<String, Double> normalize01(Map<String, Double> raw) {
        if (raw == null || raw.isEmpty()) return Collections.emptyMap();
        double max = raw.values().stream().mapToDouble(v -> v == null ? 0.0 : v).max().orElse(0.0);
        if (max <= 0) return raw;
        Map<String, Double> out = new HashMap<>();
        for (Map.Entry<String, Double> e : raw.entrySet()) {
            double v = e.getValue() == null ? 0.0 : e.getValue();
            out.put(e.getKey(), v / max);
        }
        return out;
    }

    private List<String> parseStringList(String json) {
        try {
            if (json == null || json.trim().isEmpty()) return Collections.emptyList();
            return objectMapper.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private Integer mapSubjectToNumber(String subject) {
        if (subject == null) return null;
        switch (subject) {
            case "PHYSICS": return 4;
            case "CHEMISTRY": return 5;
            case "BIOLOGY": return 6;
            case "POLITICS": return 7;
            case "HISTORY": return 8;
            case "GEOGRAPHY": return 9;
            default: return null;
        }
    }

    private String inferTagType(String tagKey) {
        if (tagKey == null) return "OTHER";
        if (tagKey.startsWith("SUBJECT_")) return "SUBJECT";
        if (tagKey.startsWith("RESOURCE_TYPE_")) return "RESOURCE_TYPE";
        if (tagKey.startsWith("QUESTION_TYPE_")) return "QUESTION_TYPE";
        if (tagKey.startsWith("KEYWORD_")) return "KEYWORD";
        return "OTHER";
    }

    private Date daysAgo(int days) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_YEAR, -days);
        return cal.getTime();
    }

    private Integer asInt(Object v) {
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).intValue();
        try {
            return Integer.parseInt(String.valueOf(v));
        } catch (Exception e) {
            return 0;
        }
    }

    private double asDouble(Object v) {
        if (v == null) return 0.0;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(v));
        } catch (Exception e) {
            return 0.0;
        }
    }

    private double round4(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }

    private List<Map<String, Object>> safeListOfMap(Object v) {
        if (!(v instanceof List)) return Collections.emptyList();
        List<?> list = (List<?>) v;
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object item : list) {
            if (item instanceof Map) {
                out.add(coerceMap((Map<?, ?>) item));
            }
        }
        return out;
    }

    private Map<String, Object> safeMap(Object v) {
        if (v instanceof Map) {
            return coerceMap((Map<?, ?>) v);
        }
        return Collections.emptyMap();
    }

    private Map<String, Object> coerceMap(Map<?, ?> raw) {
        Map<String, Object> out = new LinkedHashMap<>();
        for (Map.Entry<?, ?> e : raw.entrySet()) {
            out.put(String.valueOf(e.getKey()), e.getValue());
        }
        return out;
    }
}

