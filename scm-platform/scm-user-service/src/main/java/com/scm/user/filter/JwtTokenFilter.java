package com.scm.user.filter;

import com.scm.user.context.TenantContext;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/**
 * JWT令牌过滤器，用于验证JWT令牌并提取租户ID
 */
@Component
public class JwtTokenFilter extends OncePerRequestFilter {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // 获取请求头中的Authorization字段
        String authorizationHeader = request.getHeader("Authorization");
        
        // 如果Authorization头存在且以Bearer开头
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            // 提取JWT令牌
            String token = authorizationHeader.substring(7);
            try {
                // 解析JWT令牌
                Claims claims = Jwts.parser()
                        .setSigningKey(jwtSecret.getBytes(StandardCharsets.UTF_8))
                        .parseClaimsJws(token)
                        .getBody();
                
                // 从claims中获取租户ID
                Object tenantIdObj = claims.get("tenantId");
                if (tenantIdObj != null) {
                    Long tenantId = Long.parseLong(tenantIdObj.toString());
                    // 设置到租户上下文
                    TenantContext.setTenantId(tenantId);
                }
            } catch (Exception e) {
                // JWT解析失败，不设置租户ID
            }
        }
        
        try {
            // 继续执行过滤器链
            filterChain.doFilter(request, response);
        } finally {
            // 清除租户上下文，避免线程复用导致的问题
            TenantContext.clear();
        }
    }
}