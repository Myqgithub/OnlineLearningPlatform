package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.AdminDeleteUserRequest;
import com.example.onlinelearning.dto.request.AdminInsertAdminRequest;
import com.example.onlinelearning.dto.request.AdminUpdateInfoRequest;
import com.example.onlinelearning.dto.request.AdminUpdateUserRequest;
import com.example.onlinelearning.dto.response.AdminLoadInfoResponse;
import com.example.onlinelearning.dto.response.AdminLoadUsersResponse;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Resource
    private AdminService adminService;

    /*
    * 用户管理
    * */
    @GetMapping("/loadUsers")
    public Result<List<AdminLoadUsersResponse>> getAllUsers(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String role) {

        // 校验当前用户是否为管理员
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        if (!"admin".equals(securityUser.getRole())) {
            throw new BusinessException(403, "无权限访问，仅限管理员");
        }

        // 调用 service
        List<AdminLoadUsersResponse> users = adminService.getAllUsers(page, size, role);

        return Result.success(users);
    }

    @PostMapping("/insertAdmin")
    public Result<Integer> insertAdmin(@RequestBody AdminInsertAdminRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        if (!"admin".equals(securityUser.getRole())) {
            throw new BusinessException(403, "无权限添加，仅限管理员");
        }

        Integer userId = adminService.insertAdmin(request);
        return Result.success(userId);
    }

    @PostMapping("/updateUser")
    public Result<String> updateUser(@RequestBody AdminUpdateUserRequest request) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        if (!"admin".equals(securityUser.getRole())) {
            throw new BusinessException(403, "无权限编辑，仅限管理员");
        }

        adminService.updateUser(request);
        return Result.success("用户信息更新成功");
    }

    @PostMapping("/deleteUser")
    public Result<String> deleteUser(@RequestBody AdminDeleteUserRequest request) {
        // 从 SecurityContext 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        if (!"admin".equals(securityUser.getRole())) {
            throw new BusinessException(403, "无权限删除，仅限管理员");
        }

        // 调用 service 更新
        adminService.deleteUser(request.getUserId());

        return Result.success("用户删除成功");
    }

    /*
    * 个人中心
    * */
    @GetMapping("/loadInfo")
    public Result<AdminLoadInfoResponse> loadAdminInfo() {
        // 从 SecurityContext 获取当前登录用户
        System.out.println("before getuserid");
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        // 调用 service 获取教师信息
        System.out.println("before service");
        AdminLoadInfoResponse info = adminService.getAdminLoadInfo(userId);

        return Result.success(info);
    }

    @PostMapping("/updateInfo")
    public Result<String> updateAdminInfo(@RequestBody AdminUpdateInfoRequest request) {
        // 从 SecurityContext 获取当前登录用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        Integer userId = securityUser.getUserId();

        // 调用 service 更新
        adminService.updateAdminInfo(userId, request);

        return Result.success("个人信息更新成功");
    }
}
