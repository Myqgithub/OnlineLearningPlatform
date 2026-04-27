package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.UserSimilarity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserSimilarityMapper {
    int deleteByWindowDays(@Param("windowDays") Integer windowDays);

    int refreshSimilarity(@Param("windowDays") Integer windowDays);

    List<UserSimilarity> listNeighbors(@Param("userIdA") Integer userIdA,
                                       @Param("windowDays") Integer windowDays,
                                       @Param("limit") Integer limit);
}

