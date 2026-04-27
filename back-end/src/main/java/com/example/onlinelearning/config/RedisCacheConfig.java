package com.example.onlinelearning.config;

import com.example.onlinelearning.dto.response.AdminLoadInfoResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

@Configuration
@EnableCaching
public class RedisCacheConfig {

    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory redisConnectionFactory) {
        // 全局默认配置（用简单序列化或后续扩展）
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofMinutes(30))
                .disableCachingNullValues()
                .prefixCacheNameWith("learning:cache:");

        // 配置 ObjectMapper（支持 LocalDateTime 等）
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // 为 adminInfo 专门创建一个带类型的 JSON 序列化器
        Jackson2JsonRedisSerializer<AdminLoadInfoResponse> adminSerializer =
                new Jackson2JsonRedisSerializer<>(objectMapper, AdminLoadInfoResponse.class);

        // 只针对 "adminInfo" 这个缓存名应用专用序列化器
        RedisCacheConfiguration adminConfig = defaultConfig.serializeValuesWith(
                RedisSerializationContext.SerializationPair.fromSerializer(adminSerializer)
        );

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(defaultConfig)  // 其他缓存用默认
                .withCacheConfiguration("adminInfo", adminConfig)  // 必须匹配 @Cacheable(value = "adminInfo")
                .build();
    }
}