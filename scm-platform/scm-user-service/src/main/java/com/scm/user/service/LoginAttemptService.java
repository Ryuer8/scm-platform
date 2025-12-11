package com.scm.user.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * 登录尝试服务类，用于实现防暴力破解机制
 */
@Service
public class LoginAttemptService {

    @Autowired
    private RedisTemplate<String, Integer> redisTemplate;

    /**
     * 登录尝试次数上限
     */
    @Value("${security.login.maxAttempts:5}")
    private int maxAttempts;

    /**
     * 账户锁定时间（分钟）
     */
    @Value("${security.login.lockTime:15}")
    private int lockTime;

    /**
     * 记录登录失败尝试
     */
    public void loginFailed(String key) {
        String redisKey = "login:attempts:" + key;
        Integer attempts = redisTemplate.opsForValue().get(redisKey);
        if (attempts == null) {
            redisTemplate.opsForValue().set(redisKey, 1, lockTime, TimeUnit.MINUTES);
        } else {
            redisTemplate.opsForValue().increment(redisKey);
        }
    }

    /**
     * 清除登录尝试记录
     */
    public void loginSucceeded(String key) {
        String redisKey = "login:attempts:" + key;
        redisTemplate.delete(redisKey);
    }

    /**
     * 检查用户是否被锁定
     */
    public boolean isLocked(String key) {
        String redisKey = "login:attempts:" + key;
        Integer attempts = redisTemplate.opsForValue().get(redisKey);
        return attempts != null && attempts >= maxAttempts;
    }

    /**
     * 解锁用户
     */
    public void unlock(String key) {
        String redisKey = "login:attempts:" + key;
        redisTemplate.delete(redisKey);
    }

    /**
     * 获取剩余尝试次数
     */
    public int getRemainingAttempts(String key) {
        String redisKey = "login:attempts:" + key;
        Integer attempts = redisTemplate.opsForValue().get(redisKey);
        if (attempts == null) {
            return maxAttempts;
        }
        int remaining = maxAttempts - attempts;
        return remaining > 0 ? remaining : 0;
    }
}