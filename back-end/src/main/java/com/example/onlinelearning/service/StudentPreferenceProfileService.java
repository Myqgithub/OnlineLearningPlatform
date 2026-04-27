package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.StudentPreferenceSubmitRequest;
import com.example.onlinelearning.dto.response.StudentPreferenceDetailResponse;
import com.example.onlinelearning.dto.response.StudentPreferenceStatusResponse;

public interface StudentPreferenceProfileService {

    void initializeProfileForNewStudent(Integer userId);

    StudentPreferenceStatusResponse getPreferenceStatus(Integer userId);

    StudentPreferenceDetailResponse getPreferenceDetail(Integer userId);

    void submitPreference(Integer userId, StudentPreferenceSubmitRequest request);
}
