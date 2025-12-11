package com.scm.common.utils;

import com.scm.common.constant.SystemConstant;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.Map;

/**
 * JWT工具类
 */
@Slf4j
public class JwtUtils {

    /**
     * 生成Token
     * @param subject 用户标识
     * @param claims 自定义声明
     * @param expireTime 过期时间（毫秒）
     * @return Token字符串
     */
    public static String generateToken(String subject, Map<String, Object> claims, Long expireTime) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + expireTime))
                .signWith(SignatureAlgorithm.HS256, SystemConstant.USER_TOKEN_KEY)
                .compact();
    }

    /**
     * 生成Token
     * @param subject 用户标识
     * @param expireTime 过期时间（毫秒）
     * @return Token字符串
     */
    public static String generateToken(String subject, Long expireTime) {
        return generateToken(subject, null, expireTime);
    }

    /**
     * 生成默认过期时间的Token
     * @param subject 用户标识
     * @return Token字符串
     */
    public static String generateToken(String subject) {
        return generateToken(subject, SystemConstant.DEFAULT_TOKEN_EXPIRE_TIME);
    }

    /**
     * 解析Token
     * @param token Token字符串
     * @return Claims对象
     */
    public static Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .setSigningKey(SystemConstant.USER_TOKEN_KEY)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("解析Token失败：", e);
            return null;
        }
    }

    /**
     * 验证Token是否有效
     * @param token Token字符串
     * @return 是否有效
     */
    public static boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(SystemConstant.USER_TOKEN_KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            log.error("验证Token失败：", e);
            return false;
        }
    }

    /**
     * 从Token中获取用户标识
     * @param token Token字符串
     * @return 用户标识
     */
    public static String getSubject(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getSubject() : null;
    }

    /**
     * 从Token中获取自定义声明
     * @param token Token字符串
     * @param key 声明键
     * @param <T> 声明值类型
     * @return 声明值
     */
    @SuppressWarnings("unchecked")
    public static <T> T getClaim(String token, String key) {
        Claims claims = parseToken(token);
        return claims != null ? (T) claims.get(key) : null;
    }

    /**
     * 获取Token过期时间
     * @param token Token字符串
     * @return 过期时间
     */
    public static Date getExpiration(String token) {
        Claims claims = parseToken(token);
        return claims != null ? claims.getExpiration() : null;
    }
}