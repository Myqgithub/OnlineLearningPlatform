package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.response.UserPortraitResponse;

public interface UserPortraitService {
    void updatePortraitForUser(Integer userId);

    UserPortraitResponse getPortraitForUser(Integer userId);
}

