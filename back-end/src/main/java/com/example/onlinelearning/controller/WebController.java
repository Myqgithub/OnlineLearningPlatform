//package com.example.onlinelearning.controller;
//
//import com.example.onlinelearning.common.Result;
//import com.example.onlinelearning.entity.*;
//import com.example.onlinelearning.security.JwtService;
//import com.example.onlinelearning.service.WebService;
//import com.google.code.kaptcha.Constants;
//import jakarta.annotation.Resource;
//import jakarta.servlet.http.HttpServletRequest;
//import org.springframework.web.bind.annotation.*;
//
//
//
//
//@RestController
//public class WebController {
//
//    @Resource
//    private WebService webService;
//    @Resource
//    private JwtService jwtService;
//
//
//    /**
//     * 默认请求接口
//     */
//    @GetMapping("/")
//    public Result hello() {
//        return Result.success();
//    }
//
//    /**
//     * 登录
//     */
//    @PostMapping("/login")
//    public Result login(@RequestBody User loginUser,
//                        @RequestParam("code") String validateCode,
//                        HttpServletRequest request) {
//
//        String kaptchaCode = (String) request.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
//        if (validateCode == null || validateCode.trim().isEmpty()) {
//            return Result.error("验证码不能为空");
//        }
//        if (kaptchaCode == null || !kaptchaCode.equalsIgnoreCase(validateCode)) {
//            request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//            return Result.error("验证码错误或已失效");
//        }
//        request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//
//        LoginResponse response = new LoginResponse();
//        User dbUser = webService.selectUserByUsername(loginUser.getUsername());
//        if (dbUser != null){
//            if (!loginUser.getPassword().equals(dbUser.getPassword())) {
//                return Result.error("密码错误！");
//            }
//            String token = jwtService.generateToken(dbUser);
//            response.setToken(token);
//            response.setRole(dbUser.getRoleName());
//            response.setUserId(dbUser.getUserId());
//            response.setUsername(dbUser.getUsername());
//        }else{
//            Admin dbAdmin = webService.selectAdminByUsername(loginUser.getUsername());
//            if(dbAdmin == null)
//                return Result.error("该用户不存在！");
//            if (!loginUser.getPassword().equals(dbAdmin.getPassword())) {
//                return Result.error("用户名或密码错误！");
//            }
//            String token = jwtService.generateToken(dbAdmin);
//            response.setToken(token);
//            response.setRole(dbAdmin.getRoleName());
//            response.setAdminId(dbAdmin.getAdminId());
//            response.setUsername(dbAdmin.getUsername());
//        }
//        return Result.success(response);
//    }
//
//
//    @PostMapping("/teacherRegister")
//    public Result teacherRegister(@RequestBody Teacher teacher,
//                           @RequestParam("code") String validateCode,
//                           HttpServletRequest request) {
//        String kaptchaCode = (String) request.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
//        if (validateCode == null || validateCode.trim().isEmpty()) {
//            return Result.error("验证码不能为空");
//        }
//        if (kaptchaCode == null) {
//            return Result.error("验证码已失效，请重新获取");
//        }
//        if (!kaptchaCode.equalsIgnoreCase(validateCode)) {
//            request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//            return Result.error("验证码错误");
//        }
//        request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//
//        if(webService.existsUsername(teacher.getUsername()))
//            return Result.error("该用户名已存在");
//        if(webService.existsPhone(teacher.getPhone()))
//            return Result.error("该号码已使用");
//        return webService.teacherRegister(teacher) == 1 ? Result.success() : Result.error("注册失败");
//    }
//
//    @PostMapping("/studentRegister")
//    public Result studentRegister(@RequestBody Student student,
//                                  @RequestParam("code") String validateCode,
//                                  HttpServletRequest request) {
//        String kaptchaCode = (String) request.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
//        if (validateCode == null || validateCode.trim().isEmpty()) {
//            return Result.error("验证码不能为空");
//        }
//        if (kaptchaCode == null) {
//            return Result.error("验证码已失效，请重新获取");
//        }
//        if (!kaptchaCode.equalsIgnoreCase(validateCode)) {
//            request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//            return Result.error("验证码错误");
//        }
//        request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//
//        if(webService.existsUsername(student.getUsername()))
//            return Result.error("该用户名已存在");
//        if(webService.existsPhone(student.getPhone()))
//            return Result.error("该号码已使用");
//        return webService.studentRegister(student) == 1 ? Result.success() : Result.error("注册失败");
//    }
//
//    @PostMapping("/findback")
//    public Result findBack(@RequestBody User user,
//                           @RequestParam("code") String validateCode,
//                           HttpServletRequest request) {
//        String kaptchaCode = (String) request.getSession().getAttribute(Constants.KAPTCHA_SESSION_KEY);
//        if (validateCode == null || validateCode.trim().isEmpty()) {
//            return Result.error("验证码不能为空");
//        }
//        if (kaptchaCode == null) {
//            return Result.error("验证码已失效，请重新获取");
//        }
//        if (!kaptchaCode.equalsIgnoreCase(validateCode)) {
//            request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//            return Result.error("验证码错误");
//        }
//        request.getSession().removeAttribute(Constants.KAPTCHA_SESSION_KEY);
//
//        if(!webService.existsUsername(user.getUsername()))
//            return Result.error("该用户名不存在");
//        if(!webService.existsUsernameAndPhone(user.getUsername(), user.getPhone()))
//            return Result.error("手机号错误");
//        return webService.updatePasswordByPhone(user.getPhone(), user.getPassword()) == 1 ? Result.success() : Result.error("修改失败");
//    }
//
//
//}
