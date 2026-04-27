package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.UserResourceInteraction;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserResourceInteractionMapper {
    int refreshWindow(@Param("windowDays") Integer windowDays,
                      @Param("positiveStudySecondsThreshold") Integer positiveStudySecondsThreshold);

    List<UserResourceInteraction> listPositiveByUser(@Param("userId") Integer userId,
                                                     @Param("windowDays") Integer windowDays,
                                                     @Param("limit") Integer limit);

    List<Long> listInteractedResourceIdsByUser(@Param("userId") Integer userId,
                                               @Param("windowDays") Integer windowDays);

    /**
     * UserCF：基于共同正反馈资源（positive=1）召回相似用户（候选邻居）。
     * 返回 row: { userId: int, coCount: long }
     */
    List<java.util.Map<String, Object>> listTopCoPositiveUsers(@Param("userId") Integer userId,
                                                               @Param("windowDays") Integer windowDays,
                                                               @Param("limit") Integer limit);

    /**
     * UserCF：批量取相似用户的正反馈资源（可按每用户取TopK降低计算量）。
     * 返回 UserResourceInteraction 列表（包含 userId/resourceId/score/lastInteractionTime）。
     */
    List<UserResourceInteraction> listPositiveByUsers(@Param("userIds") List<Integer> userIds,
                                                      @Param("windowDays") Integer windowDays,
                                                      @Param("perUserLimit") Integer perUserLimit);
}

