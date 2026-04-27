package com.example.onlinelearning.mapper;

import com.example.onlinelearning.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface UserMapper {

    User findByUsername(@Param("username") String username);

    User findByPhone(@Param("phone") String phone);

    User findByUsernameAndPhone(
            @Param("username") String username,
            @Param("phone") String phone
    );

    // 可选：如果支持邮箱登录
    // User findByEmail(@Param("email") String email);

    // 后续可能用到的
    User findById(@Param("userId") Integer userId);

    List<User> findAllUsers(@Param("offset") int offset, @Param("size") int size, @Param("role") String role);

    int insertUser(User user);

    int updatePasswordById(
            @Param("userId") Integer userId,
            @Param("passwordHash") String passwordHash
    );

    int updateUserInfo(User user);

    int deleteById(@Param("userId") Integer userId);
}