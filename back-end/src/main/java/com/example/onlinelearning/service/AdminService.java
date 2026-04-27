package com.example.onlinelearning.service;

import com.example.onlinelearning.dto.request.AdminInsertAdminRequest;
import com.example.onlinelearning.dto.request.AdminUpdateInfoRequest;
import com.example.onlinelearning.dto.request.AdminUpdateUserRequest;
import com.example.onlinelearning.dto.response.AdminLoadInfoResponse;
import com.example.onlinelearning.dto.response.AdminLoadUsersResponse;

import java.util.List;

public interface AdminService {

    AdminLoadInfoResponse getAdminLoadInfo(Integer userId);

    void updateAdminInfo(Integer userId, AdminUpdateInfoRequest request);

    List<AdminLoadUsersResponse> getAllUsers(Integer page, Integer size, String role);

    Integer insertAdmin(AdminInsertAdminRequest request);

    void updateUser(AdminUpdateUserRequest request);

    void deleteUser(Integer userId);
}
