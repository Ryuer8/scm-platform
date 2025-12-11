package com.scm.user.service.impl;

import com.scm.user.context.TenantContext;
import com.scm.user.entity.User;
import com.scm.user.mapper.UserMapper;
import com.scm.user.service.PasswordResetService;
import com.scm.user.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;
import java.util.Random;

/**
 * 密码重置服务实现类
 */
@Service
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final Logger logger = LoggerFactory.getLogger(PasswordResetServiceImpl.class);
    
    @Autowired
    private JavaMailSender javaMailSender;
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BCryptPasswordEncoder bCryptPasswordEncoder;
    
    @Value("${spring.mail.username}")
    private String fromEmail;
    
    @Value("${security.reset.maxAttempts:3}")
    private int maxAttempts;
    
    @Value("${security.reset.codeExpireTime:15}")
    private int codeExpireTime;
    
    // 开发环境下是否实际发送邮件（true：实际发送，false：仅日志输出）
    private boolean sendActualEmail = false;
    
    /**
     * 生成随机验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
    
    /**
     * 获取Redis中的验证码键
     */
    private String getCodeKey(String email) {
        return "password_reset:code:" + email;
    }
    
    /**
     * 获取Redis中的尝试次数键
     */
    private String getAttemptKey(String email) {
        return "password_reset:attempt:" + email;
    }
    
    @Override
    public boolean sendResetCode(String email) {
        // 检查用户是否存在
        User user = userMapper.selectOneByEmail(email);
        if (user == null) {
            logger.warn("[密码重置] 用户不存在，邮箱: {}", email);
            return false;
        }
        
        // 生成验证码
        String code = generateCode();
        
        try {
            if (sendActualEmail) {
                // 实际发送邮件
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(email);
                message.setSubject("SCM系统 - 密码重置验证码");
                message.setText("您的密码重置验证码是：" + code + "，有效期为" + codeExpireTime + "分钟。");
                javaMailSender.send(message);
                logger.info("[密码重置] 验证码已发送到邮箱: {}, 验证码: {}", email, code);
            } else {
                // 开发环境下，仅将验证码输出到日志
                logger.info("[密码重置] 开发环境 - 验证码已生成并存储到Redis，实际未发送邮件。邮箱: {}, 验证码: {}", email, code);
            }
            
            // 存储验证码到Redis，设置过期时间
            redisTemplate.opsForValue().set(getCodeKey(email), code, codeExpireTime, TimeUnit.MINUTES);
            // 重置尝试次数
            redisTemplate.delete(getAttemptKey(email));
            
            logger.info("[密码重置] 验证码发送成功，邮箱: {}", email);
            return true;
        } catch (Exception e) {
            logger.error("[密码重置] 发送验证码失败，邮箱: {}", email, e);
            return false;
        }
    }
    
    @Override
    public boolean verifyResetCode(String email, String code) {
        // 检查尝试次数
        String attemptKey = getAttemptKey(email);
        Integer attempts = redisTemplate.opsForValue().get(attemptKey) != null ? Integer.parseInt(redisTemplate.opsForValue().get(attemptKey)) : 0;
        if (attempts >= maxAttempts) {
            logger.warn("[密码重置] 验证码验证次数超过限制，邮箱: {}", email);
            return false;
        }
        
        // 获取存储的验证码
        String storedCode = redisTemplate.opsForValue().get(getCodeKey(email));
        if (storedCode == null) {
            logger.warn("[密码重置] 验证码已过期，邮箱: {}", email);
            return false;
        }
        
        // 验证验证码
        if (storedCode.equals(code)) {
            logger.info("[密码重置] 验证码验证成功，邮箱: {}", email);
            return true;
        } else {
            // 增加尝试次数
            redisTemplate.opsForValue().increment(attemptKey);
            redisTemplate.expire(attemptKey, codeExpireTime, TimeUnit.MINUTES);
            logger.warn("[密码重置] 验证码验证失败，邮箱: {}", email);
            return false;
        }
    }
    
    @Override
    public boolean resetPassword(String email, String code, String newPassword) {
        // 验证验证码
        if (!verifyResetCode(email, code)) {
            return false;
        }
        
        try {
            // 获取用户信息
            User user = userMapper.selectOneByEmail(email);
            if (user == null) {
                return false;
            }
            
            // 设置租户ID到TenantContext，确保updateById操作能正确处理多租户
            Long tenantId = user.getTenantId();
            TenantContext.setTenantId(tenantId);
            
            // 更新密码
            logger.info("密码重置前的密码: {}", user.getPassword());
            logger.info("新密码明文: {}", newPassword);
            String encodedPassword = bCryptPasswordEncoder.encode(newPassword);
            logger.info("BCrypt加密后的密码: {}", encodedPassword);
            logger.info("加密后密码长度: {}", encodedPassword.length());
            logger.info("是否BCrypt格式: {}", encodedPassword.startsWith("$2a$") || encodedPassword.startsWith("$2b$") || encodedPassword.startsWith("$2y$"));
            user.setPassword(encodedPassword);
            int updateCount = userMapper.updateById(user);
            logger.info("更新记录数: {}", updateCount);
            // 更新后再次查询用户信息，确认密码是否正确存储
            User updatedUser = userMapper.selectOneByEmail(email);
            if (updatedUser != null) {
                logger.info("更新后查询到的密码: {}", updatedUser.getPassword());
                logger.info("更新后密码长度: {}", updatedUser.getPassword().length());
                logger.info("更新后是否BCrypt格式: {}", updatedUser.getPassword().startsWith("$2a$") || updatedUser.getPassword().startsWith("$2b$") || updatedUser.getPassword().startsWith("$2y$"));
            }
            
            // 删除验证码和尝试次数记录
            redisTemplate.delete(getCodeKey(email));
            redisTemplate.delete(getAttemptKey(email));
            
            logger.info("[密码重置] 密码重置成功，邮箱: {}", email);
            return true;
        } catch (Exception e) {
            logger.error("[密码重置] 密码重置失败，邮箱: {}", email, e);
            return false;
        } finally {
            // 清除租户ID，避免线程安全问题
            TenantContext.clear();
        }
    }
}
