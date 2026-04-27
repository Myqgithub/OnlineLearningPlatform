package com.example.onlinelearning.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

import java.io.IOException;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private static final String DEFAULT_AVATAR_PATH = "F:/OnlineLearningPlatform/uploads/avatars/default.png";

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/api/user/avatar/**")
                .addResourceLocations("file:F:/OnlineLearningPlatform/uploads/avatars/")
                .resourceChain(true)
                .addResolver(new PathResourceResolver() {
                    @Override
                    protected Resource getResource(String resourcePath, Resource location) throws IOException {
                        // 1. 先尝试返回用户上传的头像
                        Resource requestedResource = location.createRelative(resourcePath);

                        if (requestedResource.exists() && requestedResource.isReadable()) {
                            return requestedResource;
                        }

                        // 2. 如果用户头像不存在，则返回默认头像
                        Resource defaultAvatar = new FileSystemResource(DEFAULT_AVATAR_PATH);
                        if (defaultAvatar.exists() && defaultAvatar.isReadable()) {
                            return defaultAvatar;
                        }

                        // 3. 极端情况：默认头像也不存在时，返回 404（防止无限循环）
                        throw new IOException("默认头像文件不存在: " + DEFAULT_AVATAR_PATH);
                    }
                });

        registry.addResourceHandler("/api/learning-resource/covers/**")
                .addResourceLocations("file:F:/OnlineLearningPlatform/uploads/covers/");

        registry.addResourceHandler("/api/learning-resource/files/**")
                .addResourceLocations("file:F:/OnlineLearningPlatform/uploads/resources/");
    }
}