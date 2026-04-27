package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.UserPortrait;
import com.example.onlinelearning.entity.UserTagWeight;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;
import java.util.Map;

public interface UserPortraitMapper {

    int upsertUserTagWeight(UserTagWeight row);

    List<UserTagWeight> listUserTagWeights(@Param("userId") Integer userId, @Param("source") String source);

    int upsertUserPortrait(@Param("userId") Integer userId, @Param("portraitJson") String portraitJson);

    UserPortrait selectUserPortrait(@Param("userId") Integer userId);

    List<Map<String, Object>> aggregateImplicitSubjectStats(@Param("userId") Integer userId, @Param("since") Date since);

    List<Map<String, Object>> aggregateImplicitResourceTypeStats(@Param("userId") Integer userId, @Param("since") Date since);

    List<Map<String, Object>> aggregateImplicitSubjectStatsDecayed(@Param("userId") Integer userId,
                                                                   @Param("since") Date since,
                                                                   @Param("lambda") Double lambda);

    List<Map<String, Object>> aggregateImplicitResourceTypeStatsDecayed(@Param("userId") Integer userId,
                                                                        @Param("since") Date since,
                                                                        @Param("lambda") Double lambda);

    List<Map<String, Object>> aggregateExerciseAccuracyBySubject(@Param("userId") Integer userId, @Param("since") Date since);

    List<Map<String, Object>> aggregateExerciseAccuracyByQuestionType(@Param("userId") Integer userId, @Param("since") Date since);
}

