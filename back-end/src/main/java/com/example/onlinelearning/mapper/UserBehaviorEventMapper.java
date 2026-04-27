package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.UserBehaviorEvent;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface UserBehaviorEventMapper {
    int insert(UserBehaviorEvent record);

    int insertBatch(@Param("list") List<UserBehaviorEvent> list);
}

