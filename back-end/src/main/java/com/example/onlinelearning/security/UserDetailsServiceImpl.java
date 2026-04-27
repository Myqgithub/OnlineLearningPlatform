package com.example.onlinelearning.security;

import com.example.onlinelearning.entity.User;
import com.example.onlinelearning.mapper.UserMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * 自定义 UserDetailsService，从数据库加载用户
 */
@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // username 可以是 用户名、手机号、邮箱 中的任意一种
        // 这里我们优先用 username 查询，如果没有再考虑其他方式（可根据需求扩展）

        User user = userMapper.findByUsername(username);

        // 如果按用户名没找到，可以继续尝试手机号或邮箱（可选扩展）
        if (user == null) {
            user = userMapper.findByPhone(username);
        }
        if (user == null) {
            // 如果项目支持邮箱登录，可以再加
            // user = userMapper.findByEmail(username);
        }

        if (user == null) {
            log.warn("用户不存在: {}", username);
            throw new UsernameNotFoundException("用户名或手机号不存在");
        }

        // 转换为 SecurityUser
        return new SecurityUser(user);
    }
}