package com.scm.user.controller;

import com.scm.user.entity.User;
import com.scm.user.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * 诊断控制器，用于调试和排查问题
 */
@RestController
@RequestMapping("/diagnosis")
public class DiagnosisController {

    private static final Logger logger = LoggerFactory.getLogger(DiagnosisController.class);

    @Autowired
    private UserMapper userMapper;

    /**
     * 获取用户密码信息（仅用于调试）
     */
    @GetMapping("/user-password")
    public Map<String, Object> getUserPasswordInfo() {
        Map<String, Object> response = new HashMap<>();
        try {
            // 查询用户信息
            User user = userMapper.selectOneByEmail("test@example.com");
            if (user != null) {
                response.put("userId", user.getId());
                response.put("username", user.getUsername());
                response.put("email", user.getEmail());
                response.put("tenantId", user.getTenantId());
                response.put("passwordHash", user.getPassword());
                response.put("passwordHashLength", user.getPassword() != null ? user.getPassword().length() : 0);
                response.put("isBcryptFormat", user.getPassword() != null && user.getPassword().startsWith("$2a$") || user.getPassword().startsWith("$2b$") || user.getPassword().startsWith("$2y$"));
            } else {
                response.put("error", "用户不存在");
            }
        } catch (Exception e) {
            logger.error("获取用户密码信息失败", e);
            response.put("error", e.getMessage());
        }
        return response;
    }
}
