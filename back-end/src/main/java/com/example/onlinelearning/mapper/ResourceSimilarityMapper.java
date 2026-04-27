package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.ResourceSimilarity;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ResourceSimilarityMapper {

    int deleteByWindowDays(@Param("windowDays") Integer windowDays);

    int refreshSimilarity(@Param("windowDays") Integer windowDays);

    List<ResourceSimilarity> listNeighbors(@Param("resourceIdA") Long resourceIdA,
                                          @Param("windowDays") Integer windowDays,
                                          @Param("limit") Integer limit);
}

