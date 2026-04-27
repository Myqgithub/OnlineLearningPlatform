package com.example.onlinelearning.controller;

import com.example.onlinelearning.common.Result;
import com.example.onlinelearning.dto.request.UserUpdatePasswordRequest;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.security.JwtTokenProvider;
import com.example.onlinelearning.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

@Slf4j
@RestController
@RequestMapping("/api/user")
public class UserController {

    private final JwtTokenProvider jwtTokenProvider;

    @Value("${file.avatar-upload-dir:F:/OnlineLearningPlatform/uploads/avatars}")
    private String avatarUploadDir;

    public UserController(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Autowired
    private UserService userService;

    @PostMapping("/updatePassword")
    public Result<Integer> findBack(@RequestBody UserUpdatePasswordRequest updateRequest,
                                    HttpServletRequest httpRequest) {
        Integer userId = userService.updatePassword(updateRequest, httpRequest);
        return Result.success(userId);
    }

    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(
            @RequestParam("avatar") MultipartFile file,
            HttpServletRequest httpRequest) {

        if (file == null || file.isEmpty()) {
            throw new BusinessException(400, "请选择要上传的头像文件");
        }

        // 从token获取username
        String token = httpRequest.getHeader("Authorization").replace("Bearer ", "");
        String username = jwtTokenProvider.getUsernameFromToken(token);
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException(401, "无法获取用户信息");
        }

        try {
            // 确保目录存在
            File dir = new File(avatarUploadDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                if (!created) {
                    log.error("创建头像目录失败: {}", avatarUploadDir);
                    throw new BusinessException(500, "服务器存储目录创建失败");
                }
            }

            // 文件名固定为 username.png （全部转成 png 格式，覆盖旧文件）
            String fileName = username + ".png";
            Path targetPath = Paths.get(avatarUploadDir, fileName);

            // 直接使用 transferTo 或 Files.copy 都可以，这里用 Files.copy 更灵活
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            // 返回给前端的访问路径
            String avatarUrl = "/api/user/avatar/" + fileName;

            log.info("用户 {} 上传头像成功: {}", username, avatarUrl);
            return Result.success(avatarUrl);

        } catch (IOException e) {
            log.error("保存头像文件失败", e);
            throw new BusinessException(500, "头像上传失败，请稍后重试");
        }
    }
}