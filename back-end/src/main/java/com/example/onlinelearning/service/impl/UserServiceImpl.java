package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.request.UserUpdatePasswordRequest;
import com.example.onlinelearning.entity.User;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.UserMapper;
import com.example.onlinelearning.security.JwtTokenProvider;
import com.example.onlinelearning.service.UserService;
import com.google.code.kaptcha.Constants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Slf4j
@Service
public class UserServiceImpl implements UserService {

    private static final String AVATAR_UPLOAD_DIR = "F:/OnlineLearningPlatform/uploads/avatars/";
    private static final String AVATAR_ACCESS_PREFIX = "/api/user/avatar/";

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final JwtTokenProvider jwtTokenProvider;

    public UserServiceImpl(JwtTokenProvider jwtTokenProvider) {
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updatePassword(UserUpdatePasswordRequest updateRequest, HttpServletRequest httpRequest) {
        String captcha = updateRequest.getCaptcha();
        if (captcha == null || captcha.trim().isEmpty()) {
            throw new BusinessException("验证码不能为空");
        }

        String kaptchaCode = (String) httpRequest.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
        if (kaptchaCode == null || !kaptchaCode.equalsIgnoreCase(captcha)) {
            httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
            throw new BusinessException("验证码错误或已失效");
        }
        httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);

        String token = httpRequest.getHeader("Authorization").replace("Bearer ", "");
        String username = jwtTokenProvider.getUsernameFromToken(token);
        if (username == null || username.trim().isEmpty()) {
            throw new BusinessException(401, "无法获取用户信息");
        }
        User user = userMapper.findByUsername(username);
        if (user == null) {
            throw new BusinessException("用户名不存在");
        }

        if (!passwordEncoder.matches(updateRequest.getOldPassword(), user.getPasswordHash())) {
            throw new BusinessException("旧密码错误");
        }

        String newPasswordHash = passwordEncoder.encode(updateRequest.getNewPassword());

        int rows = userMapper.updatePasswordById(
                user.getUserId(),
                newPasswordHash
        );

        if (rows == 0) {
            log.warn("密码修改失败，用户ID：{}", user.getUserId());
            throw new BusinessException("密码修改失败，请稍后重试");
        }

        log.info("用户 {} 密码修改成功", user.getUsername());
        return user.getUserId();
    }

}
