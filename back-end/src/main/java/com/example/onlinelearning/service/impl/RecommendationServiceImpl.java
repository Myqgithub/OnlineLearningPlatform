package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.response.RecommendResourceItem;
import com.example.onlinelearning.dto.response.RecommendReasonItem;
import com.example.onlinelearning.entity.LearningResource;
import com.example.onlinelearning.entity.ResourceSimilarity;
import com.example.onlinelearning.entity.UserResourceInteraction;
import com.example.onlinelearning.entity.UserTagWeight;
import com.example.onlinelearning.mapper.LearningResourceMapper;
import com.example.onlinelearning.mapper.RecommendFeedbackMapper;
import com.example.onlinelearning.mapper.ResourceSimilarityMapper;
import com.example.onlinelearning.mapper.ResourceTagMapper;
import com.example.onlinelearning.mapper.UserSimilarityMapper;
import com.example.onlinelearning.mapper.UserPortraitMapper;
import com.example.onlinelearning.mapper.UserResourceInteractionMapper;
import com.example.onlinelearning.service.RecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RecommendationServiceImpl implements RecommendationService {

    private static final int WINDOW_DAYS = 30;
    private static final int USER_POSITIVE_LIMIT = 50;
    private static final int NEIGHBOR_LIMIT_PER_ITEM = 80;
    private static final int CANDIDATE_MULTIPLIER = 2; // Top-2N
    private static final int USER_CF_NEIGHBOR_LIMIT = 60;
    private static final int USER_CF_NEIGHBOR_POSITIVE_LIMIT = 30;
    private static final int DISLIKE_DAYS = 90;
    private static final int DISLIKE_LIMIT = 400;

    @Resource
    private UserResourceInteractionMapper userResourceInteractionMapper;
    @Resource
    private ResourceSimilarityMapper resourceSimilarityMapper;
    @Resource
    private LearningResourceMapper learningResourceMapper;
    @Resource
    private UserPortraitMapper userPortraitMapper;
    @Resource
    private ResourceTagMapper resourceTagMapper;
    @Resource
    private RecommendFeedbackMapper recommendFeedbackMapper;
    @Resource
    private UserSimilarityMapper userSimilarityMapper;

    @Override
    public List<RecommendResourceItem> recommendResourcesForUser(Integer userId, Integer size) {
        int n = (size == null || size <= 0) ? 10 : Math.min(size, 50);

        Map<String, Double> userVec = loadUserPortraitVector(userId);

        // 召回：ItemCF + UserCF（两者都基于 user_resource_interaction 的隐式正反馈）
        List<UserResourceInteraction> positives = userResourceInteractionMapper.listPositiveByUser(userId, WINDOW_DAYS, USER_POSITIVE_LIMIT);
        Set<Long> alreadyInteracted = new HashSet<>(userResourceInteractionMapper.listInteractedResourceIdsByUser(userId, WINDOW_DAYS));

        // 负反馈：不感兴趣资源直接过滤，并对相似标签做降权（实时生效）
        Set<Long> dislikedIds = loadDislikedIds(userId);
        if (!dislikedIds.isEmpty()) {
            alreadyInteracted.addAll(dislikedIds);
        }
        Map<String, Double> dislikeVec = buildDislikeVector(dislikedIds);

        Map<Long, Double> itemCfScores = Collections.emptyMap();
        Map<Long, Double> userCfScores = Collections.emptyMap();
        Map<Long, Integer> userCfReasonNeighbor = Collections.emptyMap();
        Map<Long, Long> itemCfReasonSource = Collections.emptyMap();
        Map<Long, Double> itemCfReasonSim = Collections.emptyMap();

        if (positives != null && !positives.isEmpty()) {
            // 尽量使用离线表 resource_similarity（sql.sql 已建表）
            ItemCfPack itemPack = itemCfRankWithReason(positives, alreadyInteracted, n * CANDIDATE_MULTIPLIER);
            itemCfScores = itemPack.scores;
            itemCfReasonSource = itemPack.topSourceByItem;
            itemCfReasonSim = itemPack.topSourceSimByItem;

            UserCfPack userCfPack = userCfRank(userId, positives, alreadyInteracted, n * CANDIDATE_MULTIPLIER);
            userCfScores = userCfPack.scores;
            userCfReasonNeighbor = userCfPack.topNeighborByItem;
        }

        // 动态融合召回：根据交互量调权（冷启动更偏画像/内容；活跃用户更偏CF）
        CfWeightPack weightPack = dynamicWeights(positives == null ? 0 : positives.size(), userVec);
        Map<Long, Double> cfScores = blendCfScores(itemCfScores, userCfScores, weightPack.wItemCf, weightPack.wUserCf);

        List<Long> candidateIds;
        if (!cfScores.isEmpty()) {
            candidateIds = cfScores.entrySet().stream()
                    .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                    .limit(n * CANDIDATE_MULTIPLIER)
                    .map(Map.Entry::getKey)
                    .collect(Collectors.toList());
        } else {
            // 冷启动：用画像/内容直接召回（热门兜底）
            List<LearningResource> hot = learningResourceMapper.selectHotResources(Math.max(50, n * 6));
            candidateIds = hot.stream()
                    .map(LearningResource::getResourceId)
                    .filter(id -> id != null && (alreadyInteracted == null || !alreadyInteracted.contains(id)))
                    .collect(Collectors.toList());
        }

        if (candidateIds.isEmpty()) return Collections.emptyList();

        // 去重并保持顺序
        LinkedHashSet<Long> uniq = new LinkedHashSet<>(candidateIds);
        candidateIds = new ArrayList<>(uniq);

        List<LearningResource> resources = learningResourceMapper.selectByIds(candidateIds);
        Map<Long, LearningResource> resourceMap = resources.stream()
                .collect(Collectors.toMap(LearningResource::getResourceId, r -> r, (a, b) -> a));

        Map<Long, LearningResource> sourceResourceMap = new HashMap<>();
        if (itemCfReasonSource != null && !itemCfReasonSource.isEmpty()) {
            Set<Long> sourceIds = new HashSet<>(itemCfReasonSource.values());
            if (!sourceIds.isEmpty()) {
                List<LearningResource> src = learningResourceMapper.selectByIds(new ArrayList<>(sourceIds));
                for (LearningResource r : src) {
                    if (r != null && r.getResourceId() != null) sourceResourceMap.put(r.getResourceId(), r);
                }
            }
        }

        // 取自定义标签（可用于“理由”展示）
        Map<Long, List<Map<String, Object>>> tagRowsByResource = new HashMap<>();
        try {
            List<Map<String, Object>> tagRows = resourceTagMapper.listTagNamesByResourceIds(candidateIds);
            for (Map<String, Object> row : tagRows) {
                Long rid = asLong(row.get("resourceId"));
                if (rid == null) continue;
                tagRowsByResource.computeIfAbsent(rid, k -> new ArrayList<>()).add(row);
            }
        } catch (Exception e) {
            // tag 表不是必须，失败则忽略
            log.debug("加载资源标签失败", e);
        }

        // 负反馈标签集合：用于更精细的标签降权（基于 resource_tag）
        Set<String> dislikedTagNames = loadDislikedTagNames(dislikedIds);

        List<RecommendResourceItem> items = new ArrayList<>();
        for (Long rid : candidateIds) {
            LearningResource r = resourceMap.get(rid);
            if (r == null) continue;

            double cf = cfScores.getOrDefault(rid, 0.0);
            Map<String, Double> itemVec = buildItemVector(r);
            double sim = cosine(userVec, itemVec);
            double dislikePenalty = (dislikeVec == null || dislikeVec.isEmpty()) ? 0.0 : cosine(dislikeVec, itemVec);
            double tagPenalty = calcTagPenalty(dislikedTagNames, tagRowsByResource.get(rid));

            double cfPart = cfScores.isEmpty() ? 0.0 : normalize01(cf, cfScores);
            double finalScore = (cfScores.isEmpty()
                    ? (weightPack.wPortrait * sim)
                    : (weightPack.wCf * cfPart + weightPack.wPortrait * sim));
            if (dislikePenalty > 0) {
                finalScore = finalScore - 0.25 * dislikePenalty;
            }
            if (tagPenalty > 0) {
                finalScore = finalScore - 0.15 * tagPenalty;
            }

            Integer topNeighbor = userCfReasonNeighbor == null ? null : userCfReasonNeighbor.get(rid);
            Long srcRid = itemCfReasonSource == null ? null : itemCfReasonSource.get(rid);
            LearningResource srcRes = (srcRid == null) ? null : sourceResourceMap.get(srcRid);
            Double srcSim = itemCfReasonSim == null ? null : itemCfReasonSim.get(rid);
            ReasonPack reasonPack = buildReasonPack(userVec, r, tagRowsByResource.get(rid), topNeighbor, srcRes, srcSim, weightPack);

            RecommendResourceItem it = new RecommendResourceItem();
            it.setResource(r);
            it.setCfScore(round4(cf));
            it.setPortraitSim(round4(sim));
            it.setFinalScore(round4(finalScore));
            it.setReason(reasonPack.reasonText);
            it.setReasons(reasonPack.reasons);
            items.add(it);
        }

        // 论文 2.2-7)：基于用户画像相似度对 Top-2N 做二次筛选得到 Top-N
        items.sort((a, b) -> Double.compare(
                b.getFinalScore() == null ? 0.0 : b.getFinalScore(),
                a.getFinalScore() == null ? 0.0 : a.getFinalScore()
        ));

        return items.stream().limit(n).collect(Collectors.toList());
    }

    private static class UserCfPack {
        private Map<Long, Double> scores;
        private Map<Long, Integer> topNeighborByItem;
    }

    private static class CfWeightPack {
        private double wCf;
        private double wPortrait;
        private double wItemCf;
        private double wUserCf;
    }

    private CfWeightPack dynamicWeights(int positiveCount, Map<String, Double> userVec) {
        CfWeightPack p = new CfWeightPack();

        // 画像/内容相似度在多数场景都可用：给一个最小权重，避免CF噪声完全主导
        double wPortrait;
        double wCf;
        if (positiveCount <= 0) {
            wPortrait = 1.0;
            wCf = 0.0;
        } else if (positiveCount < 3) {
            wPortrait = 0.75;
            wCf = 0.25;
        } else if (positiveCount < 10) {
            wPortrait = 0.45;
            wCf = 0.55;
        } else {
            wPortrait = 0.30;
            wCf = 0.70;
        }

        // 若画像为空（比如用户没做问卷且画像任务未跑），则让CF更主导
        if (userVec == null || userVec.isEmpty()) {
            wPortrait = Math.min(wPortrait, 0.15);
            wCf = 1.0 - wPortrait;
        }

        p.wPortrait = wPortrait;
        p.wCf = wCf;

        // CF 内部：ItemCF vs UserCF
        // 默认 ItemCF 稳定些（你已有离线邻居表），UserCF 做补充
        double wItem = 0.6;
        double wUser = 0.4;
        if (positiveCount < 3) {
            // 正反馈太少时，ItemCF 依赖的“用户已喜欢的资源”不足，略提高 UserCF（借助相似用户扩展）
            wItem = 0.45;
            wUser = 0.55;
        }
        p.wItemCf = wItem;
        p.wUserCf = wUser;
        return p;
    }

    private Set<Long> loadDislikedIds(Integer userId) {
        if (userId == null) return Collections.emptySet();
        try {
            List<Long> ids = recommendFeedbackMapper.listResourceIdsByAction(userId, "DISLIKE", DISLIKE_DAYS, DISLIKE_LIMIT);
            if (ids == null || ids.isEmpty()) return Collections.emptySet();
            return new HashSet<>(ids);
        } catch (Exception e) {
            log.debug("加载不感兴趣列表失败（忽略负反馈）", e);
            return Collections.emptySet();
        }
    }

    private Map<String, Double> buildDislikeVector(Set<Long> dislikedIds) {
        if (dislikedIds == null || dislikedIds.isEmpty()) return Collections.emptyMap();
        try {
            List<LearningResource> list = learningResourceMapper.selectByIds(new ArrayList<>(dislikedIds));
            if (list == null || list.isEmpty()) return Collections.emptyMap();
            Map<String, Double> vec = new HashMap<>();
            for (LearningResource r : list) {
                Map<String, Double> v = buildItemVector(r);
                for (Map.Entry<String, Double> e : v.entrySet()) {
                    if (e.getKey() == null || e.getValue() == null) continue;
                    vec.put(e.getKey(), vec.getOrDefault(e.getKey(), 0.0) + e.getValue());
                }
            }
            return vec;
        } catch (Exception e) {
            log.debug("构建负反馈向量失败（忽略负反馈降权）", e);
            return Collections.emptyMap();
        }
    }

    private UserCfPack userCfRank(Integer userId,
                                  List<UserResourceInteraction> myPositives,
                                  Set<Long> alreadyInteracted,
                                  int limit) {
        UserCfPack pack = new UserCfPack();
        pack.scores = Collections.emptyMap();
        pack.topNeighborByItem = Collections.emptyMap();

        // 1) 优先走离线 user_similarity；若表为空再降级走在线 coCount 召回
        List<Integer> neighborIds = new ArrayList<>();
        Map<Integer, Double> neighborSim = new HashMap<>();
        try {
            List<com.example.onlinelearning.entity.UserSimilarity> nbs = userSimilarityMapper.listNeighbors(userId, WINDOW_DAYS, USER_CF_NEIGHBOR_LIMIT);
            if (nbs != null && !nbs.isEmpty()) {
                for (com.example.onlinelearning.entity.UserSimilarity nb : nbs) {
                    if (nb == null || nb.getUserIdB() == null) continue;
                    neighborIds.add(nb.getUserIdB());
                    neighborSim.put(nb.getUserIdB(), nb.getSimilarity() == null ? 0.0 : nb.getSimilarity());
                }
            }
        } catch (Exception ignore) {
            // fallback below
        }
        if (neighborIds.isEmpty()) {
            List<Map<String, Object>> coRows;
            try {
                coRows = userResourceInteractionMapper.listTopCoPositiveUsers(userId, WINDOW_DAYS, USER_CF_NEIGHBOR_LIMIT);
            } catch (Exception e) {
                log.debug("UserCF 召回相似用户失败（降级跳过UserCF）", e);
                return pack;
            }
            if (coRows == null || coRows.isEmpty()) return pack;
            for (Map<String, Object> row : coRows) {
                if (row == null) continue;
                Object v = row.get("userId");
                if (v == null) continue;
                try {
                    neighborIds.add(((Number) v).intValue());
                } catch (Exception ignore2) {
                    try {
                        neighborIds.add(Integer.parseInt(String.valueOf(v)));
                    } catch (Exception ignore3) {
                        // skip
                    }
                }
            }
            if (neighborIds.isEmpty()) return pack;
        }

        // 2) 取邻居用户的正反馈资源（每用户TopK）
        List<UserResourceInteraction> neighborPositives;
        try {
            neighborPositives = userResourceInteractionMapper.listPositiveByUsers(neighborIds, WINDOW_DAYS, USER_CF_NEIGHBOR_POSITIVE_LIMIT);
        } catch (Exception e) {
            log.debug("UserCF 加载邻居正反馈失败（降级跳过UserCF）", e);
            return pack;
        }
        if (neighborPositives == null || neighborPositives.isEmpty()) return pack;

        // 4) 邻居向量聚合
        Map<Integer, Map<Long, Double>> nbVec = new HashMap<>();
        for (UserResourceInteraction ur : neighborPositives) {
            if (ur == null || ur.getUserId() == null || ur.getResourceId() == null) continue;
            double s = interactionStrength(ur);
            if (s <= 0) continue;
            nbVec.computeIfAbsent(ur.getUserId(), k -> new HashMap<>())
                    .put(ur.getResourceId(), Math.max(nbVec.get(ur.getUserId()).getOrDefault(ur.getResourceId(), 0.0), s));
        }
        if (nbVec.isEmpty()) return pack;

        // 5) 聚合候选资源分：优先用离线相似度，否则用在线余弦
        Map<Long, Double> out = new HashMap<>();
        Map<Long, Integer> topNeighbor = new HashMap<>();
        Map<Long, Double> topNeighborContrib = new HashMap<>();

        Map<Long, Double> myVec = null;

        for (Map.Entry<Integer, Map<Long, Double>> e : nbVec.entrySet()) {
            Integer nbId = e.getKey();
            Map<Long, Double> v = e.getValue();
            if (v == null || v.isEmpty()) continue;

            double sim = neighborSim.getOrDefault(nbId, 0.0);
            if (sim <= 0.0) {
                if (myVec == null) {
                    myVec = new HashMap<>();
                    for (UserResourceInteraction ur : myPositives) {
                        if (ur == null || ur.getResourceId() == null) continue;
                        double s = interactionStrength(ur);
                        if (s <= 0) continue;
                        myVec.put(ur.getResourceId(), Math.max(myVec.getOrDefault(ur.getResourceId(), 0.0), s));
                    }
                }
                sim = cosineLongKey(myVec, v);
            }
            if (sim <= 0.0) continue;

            for (Map.Entry<Long, Double> it : v.entrySet()) {
                Long rid = it.getKey();
                if (rid == null) continue;
                if (alreadyInteracted != null && alreadyInteracted.contains(rid)) continue;
                double rvk = it.getValue() == null ? 0.0 : it.getValue();
                if (rvk <= 0) continue;

                double contrib = sim * rvk;
                out.put(rid, out.getOrDefault(rid, 0.0) + contrib);

                double best = topNeighborContrib.getOrDefault(rid, 0.0);
                if (contrib > best) {
                    topNeighborContrib.put(rid, contrib);
                    topNeighbor.put(rid, nbId);
                }
            }
        }

        if (out.isEmpty()) return pack;
        if (out.size() > limit) {
            out = out.entrySet().stream()
                    .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                    .limit(limit)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        }

        pack.scores = out;
        pack.topNeighborByItem = topNeighbor;
        return pack;
    }

    private Set<String> loadDislikedTagNames(Set<Long> dislikedIds) {
        if (dislikedIds == null || dislikedIds.isEmpty()) return Collections.emptySet();
        try {
            List<Map<String, Object>> rows = resourceTagMapper.listTagNamesByResourceIds(new ArrayList<>(dislikedIds));
            if (rows == null || rows.isEmpty()) return Collections.emptySet();
            Set<String> out = new HashSet<>();
            for (Map<String, Object> row : rows) {
                if (row == null) continue;
                Object tn = row.get("tagName");
                if (tn == null) continue;
                String s = String.valueOf(tn).trim();
                if (!s.isEmpty()) out.add(s);
            }
            return out;
        } catch (Exception e) {
            return Collections.emptySet();
        }
    }

    private double calcTagPenalty(Set<String> dislikedTagNames, List<Map<String, Object>> candidateTagRows) {
        if (dislikedTagNames == null || dislikedTagNames.isEmpty()) return 0.0;
        if (candidateTagRows == null || candidateTagRows.isEmpty()) return 0.0;
        int hit = 0;
        for (Map<String, Object> row : candidateTagRows) {
            if (row == null) continue;
            Object tn = row.get("tagName");
            if (tn == null) continue;
            if (dislikedTagNames.contains(String.valueOf(tn))) {
                hit++;
            }
        }
        return Math.min(1.0, hit / 3.0);
    }

    private Map<Long, Double> blendCfScores(Map<Long, Double> itemCfScores,
                                            Map<Long, Double> userCfScores,
                                            double wItem,
                                            double wUser) {
        if ((itemCfScores == null || itemCfScores.isEmpty()) && (userCfScores == null || userCfScores.isEmpty())) {
            return Collections.emptyMap();
        }
        if (itemCfScores == null || itemCfScores.isEmpty()) return userCfScores;
        if (userCfScores == null || userCfScores.isEmpty()) return itemCfScores;

        // 对两路分别做 max 归一化，再融合，避免量纲差异导致某一路被“淹没”
        double itemMax = itemCfScores.values().stream().mapToDouble(x -> x == null ? 0.0 : x).max().orElse(0.0);
        double userMax = userCfScores.values().stream().mapToDouble(x -> x == null ? 0.0 : x).max().orElse(0.0);
        if (itemMax <= 0 && userMax <= 0) return Collections.emptyMap();

        Map<Long, Double> out = new HashMap<>();

        for (Map.Entry<Long, Double> e : itemCfScores.entrySet()) {
            Long k = e.getKey();
            double v = e.getValue() == null ? 0.0 : e.getValue();
            if (k == null || v <= 0 || itemMax <= 0) continue;
            out.put(k, out.getOrDefault(k, 0.0) + wItem * (v / itemMax));
        }
        for (Map.Entry<Long, Double> e : userCfScores.entrySet()) {
            Long k = e.getKey();
            double v = e.getValue() == null ? 0.0 : e.getValue();
            if (k == null || v <= 0 || userMax <= 0) continue;
            out.put(k, out.getOrDefault(k, 0.0) + wUser * (v / userMax));
        }
        return out;
    }

    private double interactionStrength(UserResourceInteraction ur) {
        if (ur == null) return 0.0;
        double base = 1.0;
        if (ur.getScore() != null && ur.getScore() > 0) {
            base = 1.0 + Math.log(1.0 + ur.getScore());
        }
        // 轻量“时间衰减”可后续加：这里先保持简洁稳定
        return base;
    }

    private double cosineLongKey(Map<Long, Double> u, Map<Long, Double> v) {
        if (u == null || v == null || u.isEmpty() || v.isEmpty()) return 0.0;
        double dot = 0.0;
        double uu = 0.0;
        double vv = 0.0;

        // 遍历更小的集合
        Map<Long, Double> a = u.size() <= v.size() ? u : v;
        Map<Long, Double> b = u.size() <= v.size() ? v : u;
        for (Map.Entry<Long, Double> e : a.entrySet()) {
            Double bw = b.get(e.getKey());
            if (bw == null) continue;
            double aw = e.getValue() == null ? 0.0 : e.getValue();
            dot += aw * bw;
        }
        for (Double x : u.values()) {
            if (x != null) uu += x * x;
        }
        for (Double x : v.values()) {
            if (x != null) vv += x * x;
        }
        if (uu <= 0 || vv <= 0) return 0.0;
        return dot / (Math.sqrt(uu) * Math.sqrt(vv));
    }

    private static class ItemCfPack {
        private Map<Long, Double> scores;
        private Map<Long, Long> topSourceByItem;
        private Map<Long, Double> topSourceSimByItem;
    }

    private ItemCfPack itemCfRankWithReason(List<UserResourceInteraction> positives,
                                            Set<Long> alreadyInteracted,
                                            int limit) {
        ItemCfPack pack = new ItemCfPack();
        pack.scores = Collections.emptyMap();
        pack.topSourceByItem = Collections.emptyMap();
        pack.topSourceSimByItem = Collections.emptyMap();

        Map<Long, Double> out = new HashMap<>();
        Map<Long, Long> topSource = new HashMap<>();
        Map<Long, Double> topContrib = new HashMap<>();
        Map<Long, Double> topSim = new HashMap<>();

        // 探测相似度表是否可用
        try {
            Long probe = positives == null || positives.isEmpty() ? null : positives.get(0).getResourceId();
            if (probe != null) {
                List<ResourceSimilarity> probeNeighbors = resourceSimilarityMapper.listNeighbors(probe, WINDOW_DAYS, 1);
                if (probeNeighbors == null || probeNeighbors.isEmpty()) {
                    return pack;
                }
            }
        } catch (Exception e) {
            return pack;
        }

        for (UserResourceInteraction ur : positives) {
            Long j = ur.getResourceId();
            if (j == null) continue;

            double ruj = 1.0;
            if (ur.getScore() != null && ur.getScore() > 0) {
                ruj = 1.0 + Math.log(1.0 + ur.getScore());
            }

            List<ResourceSimilarity> neighbors = resourceSimilarityMapper.listNeighbors(j, WINDOW_DAYS, NEIGHBOR_LIMIT_PER_ITEM);
            for (ResourceSimilarity nb : neighbors) {
                Long i = nb.getResourceIdB();
                if (i == null) continue;
                if (alreadyInteracted != null && alreadyInteracted.contains(i)) continue;

                double sij = nb.getSimilarity() == null ? 0.0 : nb.getSimilarity();
                if (sij <= 0) continue;

                double contrib = sij * ruj;
                out.put(i, out.getOrDefault(i, 0.0) + contrib);

                double best = topContrib.getOrDefault(i, 0.0);
                if (contrib > best) {
                    topContrib.put(i, contrib);
                    topSource.put(i, j);
                    topSim.put(i, sij);
                }
            }
        }

        if (out.isEmpty()) return pack;
        if (out.size() > limit) {
            out = out.entrySet().stream()
                    .sorted((a, b) -> Double.compare(b.getValue(), a.getValue()))
                    .limit(limit)
                    .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
        }

        pack.scores = out;
        pack.topSourceByItem = topSource;
        pack.topSourceSimByItem = topSim;
        return pack;
    }

    private Map<String, Double> loadUserPortraitVector(Integer userId) {
        Map<String, Double> vec = new HashMap<>();

        // 优先读取 MERGED；如果还没刷新画像，也能返回空，后面会走热门兜底
        List<UserTagWeight> merged = userPortraitMapper.listUserTagWeights(userId, "MERGED");
        if (merged != null) {
            for (UserTagWeight w : merged) {
                if (w == null || w.getTagKey() == null || w.getWeight() == null) continue;
                vec.put(w.getTagKey(), w.getWeight());
            }
        }

        // 把“薄弱点”标签映射到 SUBJECT_，让余弦相似度能命中资源学科（补弱推荐）
        Map<String, Double> weakToSubject = new HashMap<>();
        for (Map.Entry<String, Double> e : vec.entrySet()) {
            String k = e.getKey();
            if (k != null && k.startsWith("WEAK_SUBJECT_")) {
                String subjectKey = k.replace("WEAK_", "");
                weakToSubject.put(subjectKey, Math.max(weakToSubject.getOrDefault(subjectKey, 0.0), e.getValue() * 0.5));
            }
        }
        vec.putAll(weakToSubject);

        return vec;
    }

    private Map<String, Double> buildItemVector(LearningResource r) {
        Map<String, Double> vec = new HashMap<>();
        if (r == null) return vec;

        if (r.getSubject() != null) {
            vec.put("SUBJECT_" + r.getSubject(), 1.0);
        }
        if (r.getResourceType() != null) {
            vec.put("RESOURCE_TYPE_" + r.getResourceType(), 1.0);
        }
        if (r.getDifficulty() != null) {
            vec.put("DIFFICULTY_" + r.getDifficulty(), 1.0);
        }
        return vec;
    }

    private double cosine(Map<String, Double> u, Map<String, Double> v) {
        if (u == null || v == null || u.isEmpty() || v.isEmpty()) return 0.0;

        double dot = 0.0;
        double uu = 0.0;
        for (Map.Entry<String, Double> e : v.entrySet()) {
            Double uw = u.get(e.getKey());
            if (uw == null) continue;
            double vw = (e.getValue() == null ? 0.0 : e.getValue());
            dot += uw * vw;
            uu += uw * uw; // 只在重叠维度累计用户范数，避免被无关标签稀释
        }

        double vv = 0.0;
        for (Double x : v.values()) {
            if (x != null) vv += x * x;
        }

        if (uu <= 0 || vv <= 0) return 0.0;
        return dot / (Math.sqrt(uu) * Math.sqrt(vv));
    }

    private double normalize01(double v, Map<Long, Double> all) {
        if (all == null || all.isEmpty()) return 0.0;
        double max = all.values().stream().mapToDouble(x -> x == null ? 0.0 : x).max().orElse(0.0);
        if (max <= 0) return 0.0;
        return v / max;
    }

    private ReasonPack buildReasonPack(Map<String, Double> userVec,
                                       LearningResource r,
                                       List<Map<String, Object>> tagRows,
                                       Integer topNeighborUserId,
                                       LearningResource itemCfSource,
                                       Double itemCfSourceSim,
                                       CfWeightPack weightPack) {
        List<String> texts = new ArrayList<>();
        List<RecommendReasonItem> reasons = new ArrayList<>();

        if (topNeighborUserId != null) {
            texts.add("相似用户也喜欢");
            reasons.add(reason("USER_CF", "相似用户也喜欢", null, null, null));
            reasons.add(reason("USER_CF_DETAIL", "相似用户ID：" + topNeighborUserId, "USER_ID", String.valueOf(topNeighborUserId), null));
        }

        if (itemCfSource != null && itemCfSource.getResourceId() != null) {
            String title = itemCfSource.getTitle() == null ? ("资源#" + itemCfSource.getResourceId()) : itemCfSource.getTitle();
            texts.add("因为你学过：" + title);
            reasons.add(reason("ITEM_CF", "因为你学过相似资源", null, null, null));
            reasons.add(reason(
                    "ITEM_CF_DETAIL",
                    "与你学过的《" + title + "》相似",
                    "RESOURCE_ID",
                    String.valueOf(itemCfSource.getResourceId()),
                    itemCfSourceSim == null ? null : round4(itemCfSourceSim)
            ));
        }

        if (r != null && r.getSubject() != null) {
            String k = "SUBJECT_" + r.getSubject();
            double w = userVec == null ? 0.0 : userVec.getOrDefault(k, 0.0);
            if (w > 0.0) {
                texts.add("匹配你的学科偏好");
                reasons.add(reason("SUBJECT_MATCH", "匹配你的学科偏好", k, null, w));
            }
        }
        if (r != null && r.getResourceType() != null) {
            String k = "RESOURCE_TYPE_" + r.getResourceType();
            double w = userVec == null ? 0.0 : userVec.getOrDefault(k, 0.0);
            if (w > 0.0) {
                texts.add("符合你常学的资源类型");
                reasons.add(reason("RESOURCE_TYPE_MATCH", "符合你常学的资源类型", k, null, w));
            }
        }
        if (r != null && r.getDifficulty() != null) {
            String k = "DIFFICULTY_" + r.getDifficulty();
            double w = userVec == null ? 0.0 : userVec.getOrDefault(k, 0.0);
            if (w > 0.0) {
                texts.add("难度贴合你的水平");
                reasons.add(reason("DIFFICULTY_MATCH", "难度贴合你的水平", k, null, w));
            }
        }

        if (tagRows != null && !tagRows.isEmpty()) {
            // 取最多3个标签作为理由
            int cnt = 0;
            for (Map<String, Object> row : tagRows) {
                if (row == null) continue;
                Object tagName = row.get("tagName");
                if (tagName == null) continue;
                texts.add("标签：" + String.valueOf(tagName));
                reasons.add(reason("TAG", "标签：" + String.valueOf(tagName), null, String.valueOf(tagName), null));
                cnt++;
                if (cnt >= 3) break;
            }
        }

        ReasonPack pack = new ReasonPack();
        pack.reasons = reasons;
        if (weightPack != null) {
            reasons.add(reason("WEIGHTS",
                    "融合权重：CF=" + round2(weightPack.wCf) + "，画像=" + round2(weightPack.wPortrait)
                            + "（ItemCF=" + round2(weightPack.wItemCf) + "，UserCF=" + round2(weightPack.wUserCf) + "）",
                    null, null, null));
        }
        pack.reasonText = texts.isEmpty() ? "为你推荐" : String.join("，", texts);
        return pack;
    }

    private double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private RecommendReasonItem reason(String type, String text, String tagKey, String tagName, Double weight) {
        RecommendReasonItem r = new RecommendReasonItem();
        r.setType(type);
        r.setText(text);
        r.setTagKey(tagKey);
        r.setTagName(tagName);
        r.setWeight(weight == null ? null : round4(weight));
        return r;
    }

    private static class ReasonPack {
        private String reasonText;
        private List<RecommendReasonItem> reasons;
    }

    private double round4(double v) {
        return Math.round(v * 10000.0) / 10000.0;
    }

    private Long asLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try {
            return Long.parseLong(String.valueOf(v));
        } catch (Exception e) {
            return null;
        }
    }
}

