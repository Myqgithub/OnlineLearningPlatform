//package com.example.onlinelearning.service;
//
//import com.example.onlinelearning.entity.Admin;
//import com.example.onlinelearning.entity.User;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.userdetails.UserDetailsService;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.stereotype.Service;
//
//@Service
//public class UserDetailsServiceImpl implements UserDetailsService {
//
//    @Autowired
//    private WebService webService;
//
//    @Override
//    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
//        User user = webService.selectUserByUsername(username);
//        if (user != null) {
//            return user;
//        }
//        Admin admin = webService.selectAdminByUsername(username);
//        if (admin != null){
//            return admin;
//        }
//        throw new UsernameNotFoundException("用户不存在: " + username);
//    }
//}