package com.example.onlinelearning.service.impl;

import com.example.onlinelearning.dto.request.FindBackRequest;
import com.example.onlinelearning.dto.request.LoginRequest;
import com.example.onlinelearning.dto.request.StudentRegisterRequest;
import com.example.onlinelearning.dto.request.TeacherRegisterRequest;
import com.example.onlinelearning.dto.response.LoginResponse;
import com.example.onlinelearning.entity.Student;
import com.example.onlinelearning.entity.Teacher;
import com.example.onlinelearning.entity.User;
import com.example.onlinelearning.exception.BusinessException;
import com.example.onlinelearning.mapper.StudentMapper;
import com.example.onlinelearning.mapper.TeacherMapper;
import com.example.onlinelearning.mapper.UserMapper;
import com.example.onlinelearning.security.JwtTokenProvider;
import com.example.onlinelearning.security.SecurityUser;
import com.example.onlinelearning.service.AuthService;
import com.example.onlinelearning.service.StudentPreferenceProfileService;
import com.google.code.kaptcha.Constants;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class AuthServiceImpl implements AuthService {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtTokenProvider jwtTokenProvider;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private TeacherMapper teacherMapper;

    @Autowired
    private StudentMapper studentMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private StudentPreferenceProfileService studentPreferenceProfileService;

    @Override
    public LoginResponse login(LoginRequest loginRequest, HttpServletRequest httpRequest) {
        // 验证码校验
        String captcha = loginRequest.getCaptcha();
        if (captcha == null || captcha.trim().isEmpty()) {
            throw new BusinessException("验证码不能为空");
        }
        String kaptchaCode = (String) httpRequest.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
        if (kaptchaCode == null || !kaptchaCode.equalsIgnoreCase(captcha)) {
            httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
            throw new BusinessException("验证码错误或已失效");
        }
        // 校验通过，清除验证码
        httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);

        try {
            // 使用 Spring Security 进行认证（会调用 UserDetailsServiceImpl）
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getUsername(),
                            loginRequest.getPassword()
                    )
            );

            // 认证成功后，把认证信息放入 SecurityContext
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // 获取用户信息
            SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
            User user = securityUser.getUser();

            // 生成 JWT
            String token = jwtTokenProvider.generateToken(
                    user.getUserId(),
                    user.getUsername(),
                    user.getRole()
            );

            // 构建响应
            LoginResponse response = new LoginResponse();
            response.setUserId(user.getUserId());
            response.setUsername(user.getUsername());
            response.setRealName(user.getRealName());
            response.setRole(user.getRole());
            response.setToken(token);

            log.info("用户登录成功: {}", user.getUsername());
            return response;

        } catch (BadCredentialsException e) {
            log.warn("登录失败 - 密码错误: {}", loginRequest.getUsername());
            throw new BusinessException("用户名或密码错误");
        } catch (Exception e) {
            log.error("登录异常", e);
            throw new BusinessException("登录失败，请稍后重试");
        }
    }

    /**
     * 教师注册
     * @param registerRequest 注册信息
     * @param httpRequest 用于获取 session 中的验证码
     * @return 新插入的用户ID（成功），0 或 抛异常（失败）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int teacherRegister(TeacherRegisterRequest registerRequest, HttpServletRequest httpRequest) {
        String captcha = registerRequest.getCaptcha();
        if (captcha == null || captcha.trim().isEmpty()) {
            throw new BusinessException("验证码不能为空");
        }

        String kaptchaCode = (String) httpRequest.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
        if (kaptchaCode == null || !kaptchaCode.equalsIgnoreCase(captcha)) {
            httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
            throw new BusinessException("验证码错误或已失效");
        }
        httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);

        if (userMapper.findByUsername(registerRequest.getUsername()) != null) {
            throw new BusinessException("用户名已被注册");
        }
        if (userMapper.findByPhone(registerRequest.getPhone()) != null) {
            throw new BusinessException("手机号已被注册");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPhone(registerRequest.getPhone());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole("teacher");
        user.setEmail(null);
        user.setRealName(null);
        user.setGender(null);
        user.setAge(null);
        user.setProvince(null);
        user.setCity(null);
        user.setArea(null);

        int rows = userMapper.insertUser(user);
        if (rows == 0) {
            throw new BusinessException("用户注册失败");
        }

        Integer userId = user.getUserId();

        Teacher teacher = new Teacher();
        teacher.setUserId(userId);
        teacher.setSchool(registerRequest.getSchool());
        teacher.setSubject(registerRequest.getSubject());
        teacher.setYears(registerRequest.getYears());
        teacher.setTitle(registerRequest.getTitle());
        teacher.setDescription(null);

        rows = teacherMapper.insertTeacher(teacher);
        if (rows == 0) {
            throw new BusinessException("教师信息保存失败");
        }

        log.info("教师注册成功: username={}, userId={}", user.getUsername(), userId);

        return userId;
    }

    /**
     * 学生注册
     * @param registerRequest 注册信息
     * @param httpRequest 用于获取 session 中的验证码
     * @return 新插入的用户ID（成功），0 或 抛异常（失败）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int studentRegister(StudentRegisterRequest registerRequest, HttpServletRequest httpRequest) {
        String captcha = registerRequest.getCaptcha();
        if (captcha == null || captcha.trim().isEmpty()) {
            throw new BusinessException("验证码不能为空");
        }

        String kaptchaCode = (String) httpRequest.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
        if (kaptchaCode == null || !kaptchaCode.equalsIgnoreCase(captcha)) {
            httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
            throw new BusinessException("验证码错误或已失效");
        }
        httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);

        if (userMapper.findByUsername(registerRequest.getUsername()) != null) {
            throw new BusinessException("用户名已被注册");
        }
        if (userMapper.findByPhone(registerRequest.getPhone()) != null) {
            throw new BusinessException("手机号已被注册");
        }

        User user = new User();
        user.setUsername(registerRequest.getUsername());
        user.setPhone(registerRequest.getPhone());
        user.setPasswordHash(passwordEncoder.encode(registerRequest.getPassword()));
        user.setRole("student");
        user.setEmail(null);
        user.setRealName(null);
        user.setGender(null);
        user.setAge(null);
        user.setProvince(null);
        user.setCity(null);
        user.setArea(null);

        int rows = userMapper.insertUser(user);
        if (rows == 0) {
            throw new BusinessException("用户注册失败");
        }

        Integer userId = user.getUserId();

        Student student = new Student();
        student.setUserId(userId);
        student.setSchool(registerRequest.getSchool());
        student.setGrade(null);

        rows = studentMapper.insertStudent(student);
        if (rows == 0) {
            throw new BusinessException("学生信息保存失败");
        }

        studentPreferenceProfileService.initializeProfileForNewStudent(userId);

        log.info("学生注册成功: username={}, userId={}", user.getUsername(), userId);

        return userId;
    }

    /**
     * 找回密码
     * @param findBackRequest 修改信息
     * @param httpRequest 用于获取 session 中的验证码
     * @return 修改密码用户的ID（成功），0 或 抛异常（失败）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int findBack(FindBackRequest findBackRequest, HttpServletRequest httpRequest) {
        String captcha = findBackRequest.getCaptcha();
        if (captcha == null || captcha.trim().isEmpty()) {
            throw new BusinessException("验证码不能为空");
        }

        String kaptchaCode = (String) httpRequest.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
        if (kaptchaCode == null || !kaptchaCode.equalsIgnoreCase(captcha)) {
            httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
            throw new BusinessException("验证码错误或已失效");
        }
        httpRequest.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);

        User user = userMapper.findByUsernameAndPhone(
                findBackRequest.getUsername(),
                findBackRequest.getPhone()
        );

        if (user == null) {
            throw new BusinessException("用户名或手机号不正确");
        }

        String newPasswordHash = passwordEncoder.encode(findBackRequest.getPassword());

        int rows = userMapper.updatePasswordById(
                user.getUserId(),
                newPasswordHash
        );

        if (rows == 0) {
            log.warn("密码更新失败，用户ID：{}", user.getUserId());
            throw new BusinessException("密码重置失败，请稍后重试");
        }

        log.info("用户 {} 密码重置成功", user.getUsername());
        return user.getUserId();
    }
}