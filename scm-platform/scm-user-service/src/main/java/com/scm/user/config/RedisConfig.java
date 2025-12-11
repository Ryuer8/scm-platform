package com.scm.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;

import java.lang.Integer;

/**
 * Redis配置类
 * 定义RedisTemplate Bean，用于Redis操作
 */
@Configuration
public class RedisConfig {

    /**
     * 配置RedisTemplate<String, Object>
     * 使用StringRedisSerializer序列化key
     * 使用GenericJackson2JsonRedisSerializer序列化value
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
        
        // 设置连接工厂
        redisTemplate.setConnectionFactory(connectionFactory);
        
        // 设置key序列化器
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        
        // 设置value序列化器
        redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        // 设置hash key序列化器
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        
        // 设置hash value序列化器
        redisTemplate.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
        
        // 初始化RedisTemplate
        redisTemplate.afterPropertiesSet();
        
        return redisTemplate;
    }

    /**
     * 配置RedisTemplate<String, Integer>
     * 用于登录尝试记录等需要Integer类型的操作
     */
    @Bean
    public RedisTemplate<String, Integer> integerRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Integer> redisTemplate = new RedisTemplate<>();
        
        // 设置连接工厂
        redisTemplate.setConnectionFactory(connectionFactory);
        
        // 设置key序列化器
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        
        // 设置value序列化器
        redisTemplate.setValueSerializer(new Jackson2JsonRedisSerializer<>(Integer.class));
        
        // 设置hash key序列化器
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        
        // 设置hash value序列化器
        redisTemplate.setHashValueSerializer(new Jackson2JsonRedisSerializer<>(Integer.class));
        
        // 初始化RedisTemplate
        redisTemplate.afterPropertiesSet();
        
        return redisTemplate;
    }

    /**
     * 配置RedisTemplate<String, String>
     * 用于密码重置等需要String类型的操作
     */
    @Bean
    public RedisTemplate<String, String> customStringRedisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, String> redisTemplate = new RedisTemplate<>();
        
        // 设置连接工厂
        redisTemplate.setConnectionFactory(connectionFactory);
        
        // 设置key序列化器
        redisTemplate.setKeySerializer(new StringRedisSerializer());
        
        // 设置value序列化器
        redisTemplate.setValueSerializer(new StringRedisSerializer());
        
        // 设置hash key序列化器
        redisTemplate.setHashKeySerializer(new StringRedisSerializer());
        
        // 设置hash value序列化器
        redisTemplate.setHashValueSerializer(new StringRedisSerializer());
        
        // 初始化RedisTemplate
        redisTemplate.afterPropertiesSet();
        
        return redisTemplate;
    }
}
