package com.scm.gateway.filters;

import com.scm.common.constant.SystemConstant;
import com.scm.common.result.R;
import com.scm.common.utils.JwtUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 全局认证过滤器
 * 用于校验JWT Token
 */
@Slf4j
@Component
public class AuthFilter implements GlobalFilter, Ordered {

    /**
     * 路径匹配器
     */
    private static final AntPathMatcher PATH_MATCHER = new AntPathMatcher();

    /**
     * 白名单路径，不需要鉴权
     */
    private static final List<String> WHITE_LIST = new ArrayList<>();

    // 初始化白名单
    static {
        // 登录、注册接口
        WHITE_LIST.add("/api/user/login");
        WHITE_LIST.add("/api/user/register");
        WHITE_LIST.add("/api/user/register/tenant");
        WHITE_LIST.add("/api/user/send-code");
        WHITE_LIST.add("/api/user/reset-password");
        // 测试接口
        WHITE_LIST.add("/api/user/test");
        
        // 公开访问的产品接口
        WHITE_LIST.add("/api/product/list");
        WHITE_LIST.add("/api/product/detail/**");
        
        // 健康检查接口
        WHITE_LIST.add("/actuator/health");
        WHITE_LIST.add("/health");
        
        // Swagger文档接口
        WHITE_LIST.add("/swagger-ui/**");
        WHITE_LIST.add("/swagger-resources/**");
        WHITE_LIST.add("/v3/api-docs/**");
        WHITE_LIST.add("/doc.html");
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();
        
        // 获取请求路径
        String path = request.getPath().value();
        log.debug("请求路径: {}", path);
        
        // 检查是否在白名单中
        if (isWhiteList(path)) {
            log.debug("路径在白名单中，直接放行: {}", path);
            return chain.filter(exchange);
        }
        
        // 从请求头中获取Token
        String token = getTokenFromHeader(request);
        log.debug("从请求头获取到Token: {}", token);
        
        // 验证Token
        if (token == null || !JwtUtils.validateToken(token)) {
            log.debug("Token无效或不存在，返回401未授权");
            return unauthorizedResponse(response);
        }
        
        // Token有效，继续执行后续过滤器
        log.debug("Token验证通过，继续执行");
        return chain.filter(exchange);
    }

    /**
     * 检查路径是否在白名单中
     * @param path 请求路径
     * @return 是否在白名单中
     */
    private boolean isWhiteList(String path) {
        for (String whitePath : WHITE_LIST) {
            if (PATH_MATCHER.match(whitePath, path)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 从请求头中获取Token
     * @param request 请求对象
     * @return Token字符串
     */
    private String getTokenFromHeader(ServerHttpRequest request) {
        HttpHeaders headers = request.getHeaders();
        String token = headers.getFirst(SystemConstant.TOKEN_HEADER_NAME);
        if (token != null && token.startsWith(SystemConstant.TOKEN_PREFIX)) {
            return token.substring(SystemConstant.TOKEN_PREFIX.length());
        }
        return null;
    }

    /**
     * 返回未授权响应
     * @param response 响应对象
     * @return Mono<Void>
     */
    private Mono<Void> unauthorizedResponse(ServerHttpResponse response) {
        // 设置响应状态码
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        // 设置响应类型
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        
        // 构造响应体
        R<String> result = R.error(SystemConstant.UNAUTHORIZED_CODE, "未授权访问，请先登录");
        ObjectMapper objectMapper = new ObjectMapper();
        byte[] bytes;
        try {
            bytes = objectMapper.writeValueAsBytes(result);
        } catch (JsonProcessingException e) {
            log.error("JSON序列化失败: {}", e.getMessage());
            bytes = "{\"code\":401,\"msg\":\"未授权访问\",\"data\":null}".getBytes(StandardCharsets.UTF_8);
        }
        
        // 写入响应体
        DataBuffer buffer = response.bufferFactory().wrap(bytes);
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        // 过滤器执行顺序，数值越小越先执行
        return 0;
    }
}