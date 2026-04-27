package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.StudentPreferenceProfile;
import org.apache.ibatis.annotations.Param;

public interface StudentPreferenceProfileMapper {

    StudentPreferenceProfile findByUserId(@Param("userId") Integer userId);

    int insertProfile(StudentPreferenceProfile profile);

    int updateProfileSubmission(StudentPreferenceProfile profile);
}
