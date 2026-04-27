package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.RecommendFeedback;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RecommendFeedbackMapper {
    int upsert(@Param("userId") Integer userId,
               @Param("resourceId") Long resourceId,
               @Param("action") String action,
               @Param("scene") String scene,
               @Param("requestId") String requestId);

    List<Long> listResourceIdsByAction(@Param("userId") Integer userId,
                                       @Param("action") String action,
                                       @Param("days") Integer days,
                                       @Param("limit") Integer limit);

    List<RecommendFeedback> listRecentByUser(@Param("userId") Integer userId,
                                            @Param("days") Integer days,
                                            @Param("limit") Integer limit);
}

