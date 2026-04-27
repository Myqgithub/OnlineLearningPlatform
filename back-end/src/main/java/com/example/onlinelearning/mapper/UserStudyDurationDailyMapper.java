package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.UserStudyDurationDaily;
import org.apache.ibatis.annotations.Param;

import java.util.Date;

public interface UserStudyDurationDailyMapper {
    int upsertAddSeconds(@Param("userId") Integer userId,
                         @Param("resourceId") Long resourceId,
                         @Param("resourceType") String resourceType,
                         @Param("studyDate") Date studyDate,
                         @Param("seconds") Integer seconds);

    UserStudyDurationDaily selectOne(@Param("userId") Integer userId,
                                    @Param("resourceId") Long resourceId,
                                    @Param("resourceType") String resourceType,
                                    @Param("studyDate") Date studyDate);
}

