package com.scm.user.controller;

import com.scm.user.constant.UserConstant;
import com.scm.user.constant.TenantConstant;
import com.scm.user.entity.Tenant;
import com.scm.user.entity.User;
import com.scm.user.entity.Role;
import com.scm.user.service.TenantService;
import com.scm.user.service.UserService;
import com.scm.user.service.RoleService;
import com.scm.user.service.LoginAttemptService;
import com.scm.user.service.PasswordResetService;
import com.scm.user.context.TenantContext;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.boot.SpringBootVersion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PathVariable;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.servlet.http.HttpServletRequest;

/**
 * 用于存储应用启动时间的静态类
 */
class ApplicationStartup {
    private static final long START_TIME = System.currentTimeMillis();
    
    public static long getStartTime() {
        return START_TIME;
    }
}

/**
 * <p>
 * 用户表 前端控制器
 * </p>
 *
 * @author scm
 * @since 2025-12-10
 */
@Tag(name = "用户管理", description = "用户管理相关的RESTful API")
@RestController
@RequestMapping("/user")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private TenantService tenantService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;
    
    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private LoginAttemptService loginAttemptService;
    
    @Autowired
    private PasswordResetService passwordResetService;

    /**
     * JWT密钥，从配置文件读取
     */
    @Value("${jwt.secret}")
    private String jwtSecret;

    /**
     * JWT过期时间，从配置文件读取
     */
    @Value("${jwt.expire-time:3600}")
    private Long jwtExpireTime;
    
    /**
     * 数据库URL，从配置文件读取
     */
    @Value("${spring.datasource.url}")
    private String dbUrl;
    
    /**
     * 数据库用户名，从配置文件读取
     */
    @Value("${spring.datasource.username}")
    private String dbUsername;
    
    /**
     * 数据库驱动，从配置文件读取
     */
    @Value("${spring.datasource.driver-class-name}")
    private String dbDriver;
    
    /**
     * MyBatis-Plus下划线转驼峰配置，从配置文件读取
     */
    @Value("${mybatis-plus.configuration.map-underscore-to-camel-case:true}")
    private Boolean mapUnderscoreToCamelCase;

    /**
     * 用户登录接口
     */
    @Operation(summary = "用户登录", description = "用户登录并获取JWT令牌")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "登录成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "登录失败，参数错误或用户名密码错误", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(
            @Parameter(description = "登录请求数据", required = true, schema = @Schema(example = "{\"username\": \"admin\", \"password\": \"123456\"}"))
            @RequestBody Map<String, String> loginData,
            @Parameter(description = "HTTP请求", hidden = true) HttpServletRequest request) {
        logger.info("===== 登录请求开始 =====");
        logger.debug("登录请求参数: {}", loginData);
        
        // 1. 参数校验
        if (loginData == null) {
            logger.error("登录请求参数为空");
            return ResponseEntity.badRequest().body(buildErrorResponse(400, "登录请求参数不能为空"));
        }
        
        String username = loginData.get("username");
        String password = loginData.get("password");
        
        if (username == null || username.trim().isEmpty()) {
            logger.error("用户名为空");
            return ResponseEntity.badRequest().body(buildErrorResponse(400, "用户名不能为空"));
        }
        
        if (password == null || password.trim().isEmpty()) {
            logger.error("密码为空");
            return ResponseEntity.badRequest().body(buildErrorResponse(400, "密码不能为空"));
        }
        
        username = username.trim();
        logger.info("登录用户名: {}", username);
        
        // 2. 获取客户端IP地址
        String clientIp = getClientIp(request);
        logger.info("客户端IP地址: {}", clientIp);
        
        // 3. 检查用户是否被锁定
        String userKey = "user:" + username;
        String ipKey = "ip:" + clientIp;
        
        if (loginAttemptService.isLocked(userKey) || loginAttemptService.isLocked(ipKey)) {
            logger.warn("用户或IP已被锁定: 用户名={}, IP={}", username, clientIp);
            return ResponseEntity.badRequest().body(buildErrorResponse(400, "账号已被锁定，请15分钟后重试"));
        }
        
        try {
            // 获取租户ID（从请求头或使用默认值）
            Long tenantId = null;
            String tenantIdHeader = request.getHeader("X-Tenant-Id");
            if (tenantIdHeader != null && !tenantIdHeader.isEmpty()) {
                try {
                    tenantId = Long.parseLong(tenantIdHeader);
                    logger.debug("从请求头获取租户ID: {}", tenantId);
                } catch (NumberFormatException e) {
                    logger.warn("请求头中X-Tenant-Id格式错误: {}, 使用默认租户ID 1", tenantIdHeader);
                    tenantId = 1L;
                }
            } else {
                // 如果没有提供租户ID，使用默认值1
                tenantId = 1L;
                logger.debug("未提供租户ID，使用默认租户ID: {}", tenantId);
            }
            
            // 设置租户ID到上下文
            TenantContext.setTenantId(tenantId);
            logger.debug("已设置租户ID到TenantContext: {}", tenantId);
            
            // 4. 查找用户
            logger.info("[步骤1/5] 开始根据用户名查询用户: {}", username);
            User user = userService.lambdaQuery()
                    .eq(User::getUsername, username)
                    .one();
            
            if (user == null) {
                logger.info("[用户不存在] 未查询到用户: {}", username);
                // 记录登录失败尝试
                loginAttemptService.loginFailed(userKey);
                loginAttemptService.loginFailed(ipKey);
                int remainingAttempts = loginAttemptService.getRemainingAttempts(userKey);
                if (remainingAttempts <= 0) {
                    return ResponseEntity.badRequest().body(buildErrorResponse(400, "账号已被锁定，请15分钟后重试"));
                }
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "用户名或密码错误，剩余尝试次数: " + remainingAttempts));
            }
            
            // 输出用户信息（屏蔽敏感字段）
            String passwordHash = user.getPassword() != null ? 
                (user.getPassword().length() > 20 ? user.getPassword().substring(0, 20) + "..." : user.getPassword() + "...") : 
                "null...";
            logger.debug("[用户查询成功] 用户详细信息: id={}, username={}, status={}, roleCode={}, realName={}, passwordHash={}, tenantId={}", 
                user.getId(), 
                user.getUsername(), 
                user.getStatus(),
                user.getRoleCode(),
                user.getRealName(),
                passwordHash,
                user.getTenantId()
            );
            
            logger.info("[用户查询成功] 用户ID: {}", user.getId());
            
            // 5. 验证密码
            logger.info("[步骤2/5] 开始验证密码");
            String dbPasswordHash = user.getPassword() != null ? 
                (user.getPassword().length() > 20 ? user.getPassword().substring(0, 20) + "..." : user.getPassword() + "...") : 
                "null...";
            logger.debug("[密码验证详情] 输入明文密码: {}, 数据库加密密码: {}", 
                password, 
                dbPasswordHash
            );
            
            boolean passwordMatch = passwordEncoder.matches(password, user.getPassword());
            logger.debug("[密码验证结果] passwordEncoder.matches() 返回: {}", passwordMatch);
            
            if (!passwordMatch) {
                logger.info("[密码验证失败] 密码不匹配");
                // 记录登录失败尝试
                loginAttemptService.loginFailed(userKey);
                loginAttemptService.loginFailed(ipKey);
                int remainingAttempts = loginAttemptService.getRemainingAttempts(userKey);
                if (remainingAttempts <= 0) {
                    return ResponseEntity.badRequest().body(buildErrorResponse(400, "账号已被锁定，请15分钟后重试"));
                }
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "用户名或密码错误，剩余尝试次数: " + remainingAttempts));
            }
            logger.info("[密码验证成功] 密码匹配");
            
            // 6. 验证用户状态
            logger.info("[步骤3/5] 开始验证用户状态");
            Integer status = user.getStatus();
            logger.debug("[状态验证详情] 用户状态值: {}, 禁用状态常量: {}, 启用状态常量: {}", 
                status, 
                UserConstant.STATUS_DISABLED, 
                UserConstant.STATUS_ENABLED
            );
            
            if (status == null) {
                logger.warn("[状态验证失败] 用户状态为空，默认视为禁用: {}", username);
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "用户已禁用"));
            } 
            
            if (status == UserConstant.STATUS_DISABLED) {
                logger.info("[状态验证失败] 用户已禁用: {}, 状态值: {}", username, status);
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "用户已禁用"));
            }
            
            logger.info("[状态验证成功] 用户状态正常，状态值: {}", status);
            
            // 7. 更新最后登录时间
            logger.info("[步骤4/5] 开始更新最后登录时间");
            try {
                user.setLastLoginTime(java.time.LocalDateTime.now());
                boolean updateSuccess = userService.updateById(user);
                if (updateSuccess) {
                    logger.info("[登录时间更新成功] 用户最后登录时间已更新");
                } else {
                    logger.warn("[登录时间更新失败] 用户最后登录时间更新失败，但不影响登录流程");
                }
            } catch (Exception e) {
                logger.warn("[登录时间更新异常] 更新最后登录时间失败，不影响登录流程", e);
            }
            
            // 8. 生成JWT令牌
            logger.info("[步骤5/5] 开始生成JWT令牌");
            String token = generateToken(user);
            logger.info("[JWT生成成功] JWT令牌: {}", token.substring(0, 20) + "...");
            
            // 9. 登录成功，清除登录尝试记录
            loginAttemptService.loginSucceeded(userKey);
            loginAttemptService.loginSucceeded(ipKey);
            
            // 10. 构建用户信息（只返回必要字段）
            logger.debug("[构建响应] 开始构建用户信息");
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", user.getId());
            userInfo.put("username", user.getUsername());
            userInfo.put("tenantId", user.getTenantId());
            userInfo.put("status", user.getStatus());
            
            // 添加可选字段
            if (user.getPhone() != null) {
                userInfo.put("phone", user.getPhone());
                logger.debug("[构建响应] 添加可选字段: phone={}", user.getPhone());
            }
            if (user.getRealName() != null) {
                userInfo.put("realName", user.getRealName());
                logger.debug("[构建响应] 添加可选字段: realName={}", user.getRealName());
            }
            if (user.getEmail() != null) {
                userInfo.put("email", user.getEmail());
                logger.debug("[构建响应] 添加可选字段: email={}", user.getEmail());
            }
            
            // 11. 构建响应
            logger.debug("[构建响应] 开始构建完整响应数据");
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("token", token);
            responseData.put("user", userInfo);
            
            logger.info("===== 登录成功 ===== 返回用户信息: {}", userInfo);
            return ResponseEntity.ok(buildSuccessResponse("登录成功", responseData));
            
        } catch (Exception e) {
            logger.error("===== 登录过程发生异常 =====", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "登录失败: " + e.getMessage()));
        } finally {
            // 清除租户ID上下文
            TenantContext.clear();
            logger.debug("已清除TenantContext中的租户ID");
        }
    }

    /**
     * 租户注册接口
     */
    @Operation(summary = "租户注册", description = "注册新的租户及其管理员用户")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "租户注册成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "注册失败，参数错误或租户编码已存在", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/register/tenant")
    @Transactional(rollbackFor = Exception.class)
    public ResponseEntity<Map<String, Object>> registerTenant(
            @Parameter(description = "租户注册请求数据", required = true, schema = @Schema(example = "{\"tenantName\": \"测试租户\", \"tenantCode\": \"test\", \"username\": \"admin\", \"password\": \"123456\", \"contactName\": \"联系人\", \"contactPhone\": \"13800138000\"}"))
            @RequestBody Map<String, Object> registerData) {
        logger.info("租户注册请求: {}", registerData);
        
        try {
            // 参数校验
            if (registerData == null || registerData.get("tenantName") == null || registerData.get("tenantCode") == null ||
                registerData.get("username") == null || registerData.get("password") == null) {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "必填参数不能为空"));
            }

            String tenantCode = (String) registerData.get("tenantCode");
            // 检查租户编码唯一性
            boolean exists = tenantService.lambdaQuery()
                    .eq(Tenant::getTenantCode, tenantCode)
                    .exists();
            if (exists) {
                logger.error("租户编码已存在: {}", tenantCode);
                return ResponseEntity.badRequest().body(buildErrorResponse(400, TenantConstant.TENANT_CODE_UNIQUE_MSG));
            }

            // 创建租户
            Tenant tenant = new Tenant();
            tenant.setTenantName((String) registerData.get("tenantName"));
            tenant.setTenantCode(tenantCode);
            tenant.setContactName((String) registerData.get("contactName"));
            tenant.setContactPhone((String) registerData.get("contactPhone"));
            tenant.setStatus(TenantConstant.STATUS_ENABLED);

            boolean tenantSaved = tenantService.save(tenant);
            if (!tenantSaved) {
                logger.error("租户注册失败: {}", registerData.get("tenantName"));
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "租户注册失败"));
            }

            // 创建租户管理员用户
            User adminUser = new User();
            adminUser.setTenantId(tenant.getId());
            adminUser.setUsername((String) registerData.get("username"));
            adminUser.setPassword(passwordEncoder.encode((String) registerData.get("password")));
            adminUser.setPhone((String) registerData.get("phone"));
            adminUser.setStatus(UserConstant.STATUS_ENABLED);

            boolean userSaved = userService.save(adminUser);
            if (!userSaved) {
                logger.error("租户管理员创建失败: {}", registerData.get("tenantName"));
                throw new RuntimeException("用户创建失败");
            }

            // 构建响应用户信息
            Map<String, Object> userInfo = new HashMap<>();
            userInfo.put("id", adminUser.getId());
            userInfo.put("username", adminUser.getUsername());
            userInfo.put("tenantId", adminUser.getTenantId());
            userInfo.put("phone", adminUser.getPhone());
            userInfo.put("status", adminUser.getStatus());
            
            Map<String, Object> responseData = new HashMap<>();
            responseData.put("tenant", tenant);
            responseData.put("user", userInfo);

            logger.info("租户注册成功: {}", registerData.get("tenantName"));
            return ResponseEntity.ok(buildSuccessResponse("租户注册成功", responseData));
        } catch (Exception e) {
            logger.error("租户注册失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "租户注册失败: " + e.getMessage()));
        }
    }

    /**
     * 生成JWT令牌
     */
    private String generateToken(User user) {
        logger.debug("生成JWT令牌，用户ID: {}", user.getId());
        
        long expireTime = System.currentTimeMillis() + jwtExpireTime * 1000;
        Date expireDate = new Date(expireTime);

        return Jwts.builder()
                .setSubject(user.getId().toString())
                .setExpiration(expireDate)
                .setIssuedAt(new Date())
                .claim("username", user.getUsername())
                .claim("tenantId", user.getTenantId())
                .signWith(SignatureAlgorithm.HS256, jwtSecret.getBytes(StandardCharsets.UTF_8))
                .compact();
    }
    
    /**
     * 构建错误响应
     */
    private Map<String, Object> buildErrorResponse(int code, String message) {
        Map<String, Object> error = new HashMap<>();
        error.put("code", code);
        error.put("message", message);
        return error;
    }
    
    /**
     * 为admin用户生成BCrypt密码并更新
     * 仅用于测试和调试
     */
    @PostMapping("/admin/generate-password")
    public ResponseEntity<Map<String, Object>> generateAdminPassword(@RequestBody Map<String, String> request, HttpServletRequest httpRequest) {
        logger.info("===== 生成admin用户BCrypt密码 =====");
        
        // 参数校验
        if (request == null || !request.containsKey("password")) {
            return ResponseEntity.badRequest().body(buildErrorResponse(400, "请求参数缺少password字段"));
        }
        
        String plainPassword = request.get("password");
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(buildErrorResponse(400, "密码不能为空"));
        }
        
        try {
            // 设置租户ID（使用默认值1，因为admin用户通常在租户1中）
            TenantContext.setTenantId(1L);
            logger.debug("已设置租户ID到TenantContext: 1");
            
            // 1. 生成BCrypt密码
            String encodedPassword = passwordEncoder.encode(plainPassword);
            logger.info("生成的BCrypt密码: {}", encodedPassword);
            
            // 2. 查询admin用户
            User adminUser = userService.lambdaQuery()
                    .eq(User::getUsername, "admin")
                    .one();
            
            if (adminUser == null) {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "admin用户不存在"));
            }
            
            // 3. 更新密码
            adminUser.setPassword(encodedPassword);
            boolean updateSuccess = userService.updateById(adminUser);
            
            if (updateSuccess) {
                logger.info("admin用户密码更新成功");
                Map<String, Object> response = new HashMap<>();
                response.put("code", 200);
                response.put("message", "admin用户密码更新成功");
                response.put("username", "admin");
                response.put("plainPassword", plainPassword);
                response.put("bcryptPassword", encodedPassword);
                return ResponseEntity.ok(response);
            } else {
                logger.error("admin用户密码更新失败");
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "admin用户密码更新失败"));
            }
            
        } catch (Exception e) {
            logger.error("生成admin用户BCrypt密码失败", e);
            return ResponseEntity.badRequest().body(buildErrorResponse(400, "生成密码失败: " + e.getMessage()));
        } finally {
            // 清除租户ID上下文
            TenantContext.clear();
            logger.debug("已清除TenantContext中的租户ID");
        }
    }
    
    /**
     * 构建成功响应
     */
    private Map<String, Object> buildSuccessResponse(String message, Map<String, Object> data) {
        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", message);
        if (data != null) {
            response.putAll(data);
        }
        return response;
    }

    /**
     * 纯测试接口，用于检测网关路由和基础服务连通性
     */
    @GetMapping("/test")
    public String test() {
        return "User Service is OK. Time: " + System.currentTimeMillis();
    }
    
    /**
     * 临时生成BCrypt密码的接口
     */
    @GetMapping("/generate-password")
    public String generatePassword() {
        String password = "123456";
        String encodedPassword = passwordEncoder.encode(password);
        return "BCrypt password for '123456': " + encodedPassword;
    }
    
    /**
     * 从请求中获取客户端IP地址
     */
    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 如果有多个IP地址，取第一个非unknown的IP
        if (ip != null && ip.indexOf(",") != -1) {
            String[] ips = ip.split(",");
            for (String s : ips) {
                if (!"unknown".equalsIgnoreCase(s)) {
                    ip = s.trim();
                    break;
                }
            }
        }
        return ip;
    }
    
    /**
     * 从数据库URL中提取数据库名称
     */
    private String extractDatabaseName(String url) {
        // 处理MySQL URL格式：jdbc:mysql://host:port/database
        if (url.contains("jdbc:mysql:")) {
            int lastSlashIndex = url.lastIndexOf("/");
            int queryIndex = url.indexOf("?", lastSlashIndex);
            if (lastSlashIndex != -1) {
                if (queryIndex != -1) {
                    return url.substring(lastSlashIndex + 1, queryIndex);
                } else {
                    return url.substring(lastSlashIndex + 1);
                }
            }
        }
        
        return "";
    }
    
    /**
     * 为用户分配角色
     */
    @Operation(summary = "为用户分配角色", description = "为指定用户分配一个或多个角色")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "角色分配成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "分配失败，参数错误", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/assign-roles")
    public ResponseEntity<Map<String, Object>> assignRoles(
            @Parameter(description = "角色分配请求数据", required = true, schema = @Schema(example = "{\"userId\": 1, \"roleIds\": [1, 2]}"))
            @RequestBody Map<String, Object> request) {
        logger.info("用户角色分配请求: {}", request);
        
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            List<Long> roleIds = (List<Long>) request.get("roleIds");
            
            boolean success = userService.assignRoles(userId, roleIds);
            if (success) {
                return ResponseEntity.ok(buildSuccessResponse("角色分配成功", null));
            } else {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "角色分配失败"));
            }
        } catch (Exception e) {
            logger.error("角色分配失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "角色分配失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取用户角色列表
     */
    @Operation(summary = "获取用户角色列表", description = "获取指定用户的所有角色信息")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "获取成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "参数错误", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/roles/{userId}")
    public ResponseEntity<Map<String, Object>> getUserRoles(
            @Parameter(description = "用户ID", required = true, schema = @Schema(type = "integer", format = "int64", example = "1"))
            @PathVariable Long userId) {
        logger.info("获取用户角色列表请求: userId={}", userId);
        
        try {
            List<Role> roles = userService.getUserRoles(userId);
            Map<String, Object> data = new HashMap<>();
            data.put("roles", roles);
            return ResponseEntity.ok(buildSuccessResponse("获取成功", data));
        } catch (Exception e) {
            logger.error("获取用户角色列表失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 为角色分配菜单权限
     */
    @Operation(summary = "为角色分配菜单权限", description = "为指定角色分配一个或多个菜单权限")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "权限分配成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "分配失败，参数错误", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/roles/assign-permissions")
    public ResponseEntity<Map<String, Object>> assignMenuPermissions(
            @Parameter(description = "角色权限分配请求数据", required = true, schema = @Schema(example = "{\"roleId\": 1, \"menuIds\": [1, 2, 3]}"))
            @RequestBody Map<String, Object> request) {
        logger.info("角色菜单权限分配请求: {}", request);
        
        try {
            Long roleId = Long.parseLong(request.get("roleId").toString());
            List<Long> menuIds = (List<Long>) request.get("menuIds");
            
            boolean success = userService.assignMenuPermissions(roleId, menuIds);
            if (success) {
                return ResponseEntity.ok(buildSuccessResponse("权限分配成功", null));
            } else {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "权限分配失败"));
            }
        } catch (Exception e) {
            logger.error("权限分配失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "权限分配失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取角色菜单权限列表
     */
    @Operation(summary = "获取角色菜单权限列表", description = "获取指定角色的所有菜单权限ID列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "获取成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "参数错误", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/roles/{roleId}/permissions")
    public ResponseEntity<Map<String, Object>> getRoleMenuPermissions(
            @Parameter(description = "角色ID", required = true, schema = @Schema(type = "integer", format = "int64", example = "1"))
            @PathVariable Long roleId) {
        logger.info("获取角色菜单权限列表请求: roleId={}", roleId);
        
        try {
            List<Long> menuIds = userService.getRoleMenuPermissions(roleId);
            Map<String, Object> data = new HashMap<>();
            data.put("menuIds", menuIds);
            return ResponseEntity.ok(buildSuccessResponse("获取成功", data));
        } catch (Exception e) {
            logger.error("获取角色菜单权限列表失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 获取用户权限列表
     */
    @Operation(summary = "获取用户权限列表", description = "获取指定用户的所有权限标识列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "获取成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "参数错误", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/permissions/{userId}")
    public ResponseEntity<Map<String, Object>> getUserPermissions(
            @Parameter(description = "用户ID", required = true, schema = @Schema(type = "integer", format = "int64", example = "1"))
            @PathVariable Long userId) {
        logger.info("获取用户权限列表请求: userId={}", userId);
        
        try {
            List<String> permissions = userService.getUserPermissions(userId);
            Map<String, Object> data = new HashMap<>();
            data.put("permissions", permissions);
            return ResponseEntity.ok(buildSuccessResponse("获取成功", data));
        } catch (Exception e) {
            logger.error("获取用户权限列表失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "获取失败: " + e.getMessage()));
        }
    }
    
    /**
     * 验证用户权限
     */
    @Operation(summary = "验证用户权限", description = "验证指定用户是否拥有特定权限")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "验证成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "参数错误", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @GetMapping("/check-permission")
    public ResponseEntity<Map<String, Object>> checkPermission(
            @Parameter(description = "用户ID", required = true, schema = @Schema(type = "integer", format = "int64", example = "1"))
            Long userId,
            @Parameter(description = "权限标识", required = true, schema = @Schema(example = "user:list"))
            String permission) {
        logger.info("验证用户权限请求: userId={}, permission={}", userId, permission);
        
        try {
            boolean hasPermission = userService.hasPermission(userId, permission);
            Map<String, Object> data = new HashMap<>();
            data.put("hasPermission", hasPermission);
            return ResponseEntity.ok(buildSuccessResponse("验证成功", data));
        } catch (Exception e) {
            logger.error("验证用户权限失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "验证失败: " + e.getMessage()));
        }
    }
    
    /**
     * 密码验证调试接口
     * 用于验证BCrypt密码编码和解码是否正常工作
     */
    @GetMapping("/debug-password")
    public Map<String, Object> debugPassword(String plainPassword, String encodedPassword) {
        logger.info("===== 密码验证调试开始 =====");
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 参数验证
            logger.info("[步骤1/3] 参数验证");
            if (plainPassword == null || plainPassword.isEmpty()) {
                logger.error("[参数错误] plainPassword参数不能为空");
                result.put("code", 400);
                result.put("message", "plainPassword参数不能为空");
                return result;
            }
            
            logger.debug("[参数验证通过] plainPassword: {}", plainPassword);
            
            if (encodedPassword == null || encodedPassword.isEmpty()) {
                // 如果没有提供encodedPassword，则自动生成一个
                logger.info("[参数处理] 未提供encodedPassword，自动生成一个新的BCrypt密码");
                encodedPassword = passwordEncoder.encode(plainPassword);
                result.put("generatedEncodedPassword", encodedPassword);
                logger.debug("[密码生成] 为plainPassword={}生成的BCrypt密码: {}", 
                    plainPassword, 
                    encodedPassword.substring(0, 20) + "..."
                );
            } else {
                logger.debug("[参数验证通过] encodedPassword: {}", encodedPassword.substring(0, 20) + "...");
            }
            
            // 2. 执行密码验证
            logger.info("[步骤2/3] 执行密码验证");
            boolean matches = passwordEncoder.matches(plainPassword, encodedPassword);
            logger.debug("[验证结果] passwordEncoder.matches() 返回: {}", matches);
            
            // 3. 输出详细信息
            logger.info("[步骤3/3] 构建调试结果");
            result.put("code", 200);
            result.put("message", "密码验证调试完成");
            result.put("plainPassword", plainPassword);
            result.put("encodedPassword", encodedPassword);
            result.put("passwordMatchResult", matches);
            result.put("isEncodedPasswordBCrypt", encodedPassword.startsWith("$2a$"));
            result.put("encodedPasswordLength", encodedPassword.length());
            result.put("timestamp", new Date());
            result.put("debugInfo", "该接口用于调试BCrypt密码验证功能，可验证明文密码与加密密码是否匹配");
            
            logger.debug("===== 密码验证调试完成 ===== 结果: plainPassword={}, encodedPassword={}, matchResult={}, isBCrypt={}", 
                plainPassword, 
                encodedPassword.substring(0, 20) + "...", 
                matches,
                encodedPassword.startsWith("$2a$")
            );
                
        } catch (Exception e) {
            logger.error("===== 密码验证调试发生异常 =====", e);
            result.put("code", 500);
            result.put("message", "密码调试失败: " + e.getMessage());
            result.put("errorDetail", e.getMessage());
        }
        
        return result;
    }
    
    /**
     * 综合诊断接口
     * 用于全面排查登录问题
     */
    @GetMapping("/diagnosis")
    public ResponseEntity<Map<String, Object>> diagnosis() {
        logger.info("===== 综合诊断接口开始 =====");
        Map<String, Object> response = new HashMap<>();
        
        // 初始化问题和建议列表
        List<String> issues = new ArrayList<>();
        List<String> suggestions = new ArrayList<>();
        
        try {
            // 初始化响应结构
            response.put("code", 200);
            response.put("timestamp", new Date().toString());
            
            // 1. 环境信息
            Map<String, Object> environment = new HashMap<>();
            // 服务运行时间（毫秒）
            long uptime = System.currentTimeMillis() - ApplicationStartup.getStartTime();
            // 转换为可读格式
            long hours = uptime / (1000 * 60 * 60);
            long minutes = (uptime % (1000 * 60 * 60)) / (1000 * 60);
            long seconds = (uptime % (1000 * 60)) / 1000;
            String uptimeStr = hours + "小时 " + minutes + "分钟 " + seconds + "秒";
            
            environment.put("serviceUptime", uptimeStr);
            environment.put("serviceUptimeMs", uptime);
            environment.put("jdkVersion", System.getProperty("java.version"));
            environment.put("springBootVersion", SpringBootVersion.getVersion());
            response.put("environment", environment);
            
            // 2. 配置验证
            Map<String, Object> configCheck = new HashMap<>();
            
            // JWT配置
            Map<String, Object> jwtConfig = new HashMap<>();
            jwtConfig.put("secretConfigured", jwtSecret != null && !jwtSecret.isEmpty());
            jwtConfig.put("secretLength", jwtSecret != null ? jwtSecret.length() : 0);
            jwtConfig.put("expireTime", jwtExpireTime);
            jwtConfig.put("expireTimeUnit", "seconds");
            configCheck.put("jwt", jwtConfig);
            
            // 数据库配置
            Map<String, Object> dbConfig = new HashMap<>();
            dbConfig.put("urlConfigured", dbUrl != null && !dbUrl.isEmpty());
            dbConfig.put("usernameConfigured", dbUsername != null && !dbUsername.isEmpty());
            dbConfig.put("driverConfigured", dbDriver != null && !dbDriver.isEmpty());
            dbConfig.put("databaseName", dbUrl != null ? extractDatabaseName(dbUrl) : "");
            configCheck.put("database", dbConfig);
            
            // MyBatis-Plus配置
            Map<String, Object> mybatisConfig = new HashMap<>();
            mybatisConfig.put("mapUnderscoreToCamelCase", mapUnderscoreToCamelCase);
            mybatisConfig.put("mapUnderscoreToCamelCaseValid", mapUnderscoreToCamelCase != null && mapUnderscoreToCamelCase);
            configCheck.put("mybatisPlus", mybatisConfig);
            
            response.put("configCheck", configCheck);
            
            // 3. 数据库连接测试
            Map<String, Object> databaseTest = new HashMap<>();
            
            try {
                logger.info("[数据库连接测试] 开始测试数据库连接");
                
                // 测试简单查询
                String testSql = "SELECT COUNT(*) AS user_count FROM sys_user";
                Map<String, Object> result = jdbcTemplate.queryForMap(testSql);
                Long userCount = ((Number) result.get("user_count")).longValue();
                
                databaseTest.put("connected", true);
                databaseTest.put("querySuccess", true);
                databaseTest.put("userTableCount", userCount);
                databaseTest.put("testQuery", testSql);
                databaseTest.put("error", "");
                
                logger.info("[数据库连接测试] 数据库连接成功，sys_user表共有 {} 条记录", userCount);
                
            } catch (Exception e) {
                logger.error("[数据库连接测试] 数据库连接失败", e);
                databaseTest.put("connected", false);
                databaseTest.put("querySuccess", false);
                databaseTest.put("userTableCount", 0);
                databaseTest.put("testQuery", "SELECT COUNT(*) AS user_count FROM sys_user");
                databaseTest.put("error", e.getMessage());
                
                issues.add("数据库连接失败: " + e.getMessage());
                suggestions.add("检查数据库连接配置和网络连接");
            }
            
            response.put("databaseTest", databaseTest);
            
            // 4. BCrypt密码验证测试
            Map<String, Object> passwordTest = new HashMap<>();
            
            try {
                logger.info("[BCrypt密码验证测试] 开始测试BCrypt密码功能");
                
                // 测试1: 对"123456"进行编码
                String plainPassword = "123456";
                String encodedPassword = passwordEncoder.encode(plainPassword);
                
                passwordTest.put("plainPassword", plainPassword);
                passwordTest.put("encodedPassword", encodedPassword);
                passwordTest.put("encoderWorking", true);
                
                logger.debug("[BCrypt密码验证测试] 对'{}'的编码结果: {}", plainPassword, encodedPassword);
                
                // 测试2: 获取admin用户的密码并对比
                User adminUser = userService.lambdaQuery()
                        .eq(User::getUsername, "admin")
                        .select(User::getUsername, User::getPassword)
                        .one();
                
                if (adminUser != null && adminUser.getPassword() != null && !adminUser.getPassword().isEmpty()) {
                    String adminPassword = adminUser.getPassword();
                    boolean passwordMatch = passwordEncoder.matches(plainPassword, adminPassword);
                    
                    passwordTest.put("adminUserExists", true);
                    passwordTest.put("adminPasswordHash", adminPassword.substring(0, 20) + "...");
                    passwordTest.put("passwordMatchesAdmin", passwordMatch);
                    
                    logger.debug("[BCrypt密码验证测试] admin用户密码匹配结果: {}", passwordMatch);
                    
                    if (!passwordMatch) {
                        issues.add("admin用户密码与'123456'不匹配");
                        suggestions.add("使用/admin/generate-password接口生成新的BCrypt密码并更新数据库");
                    }
                } else {
                    passwordTest.put("adminUserExists", false);
                    passwordTest.put("adminPasswordHash", "");
                    passwordTest.put("passwordMatchesAdmin", false);
                    
                    logger.warn("[BCrypt密码验证测试] admin用户不存在或密码为空");
                    issues.add("admin用户不存在或密码为空");
                    suggestions.add("确保admin用户存在且密码已正确设置");
                }
                
                passwordTest.put("error", "");
                
            } catch (Exception e) {
                logger.error("[BCrypt密码验证测试] BCrypt密码测试失败", e);
                passwordTest.put("encoderWorking", false);
                passwordTest.put("adminUserExists", false);
                passwordTest.put("passwordMatchesAdmin", false);
                passwordTest.put("error", e.getMessage());
                
                issues.add("BCrypt密码测试失败: " + e.getMessage());
                suggestions.add("检查passwordEncoder配置");
            }
            
            response.put("passwordTest", passwordTest);
            
            // 5. 用户查询测试
            Map<String, Object> userQueryTest = new HashMap<>();
            
            try {
                logger.info("[用户查询测试] 开始测试用户查询功能");
                
                // 模拟执行userService.lambdaQuery().eq(User::getUsername, "admin").one()
                User adminUser = userService.lambdaQuery()
                        .eq(User::getUsername, "admin")
                        .one();
                
                if (adminUser != null) {
                    userQueryTest.put("querySuccess", true);
                    userQueryTest.put("userExists", true);
                    userQueryTest.put("userId", adminUser.getId());
                    userQueryTest.put("username", adminUser.getUsername());
                    userQueryTest.put("realName", adminUser.getRealName());
                    userQueryTest.put("status", adminUser.getStatus());
                    userQueryTest.put("tenantId", adminUser.getTenantId());
                    userQueryTest.put("isDeleted", adminUser.getIsDeleted());
                    
                    // 屏蔽敏感信息
                    String passwordHash = adminUser.getPassword() != null ? 
                        adminUser.getPassword().substring(0, 20) + "..." : "";
                    userQueryTest.put("passwordHash", passwordHash);
                    
                    logger.debug("[用户查询测试] 查询成功，用户ID: {}", adminUser.getId());
                    
                    // 检查用户状态
                    if (adminUser.getStatus() != null && adminUser.getStatus() != 1) {
                        issues.add("admin用户状态异常: " + adminUser.getStatus());
                        suggestions.add("确保admin用户状态为启用(1)");
                    }
                    
                    // 检查用户是否被删除
                    if (adminUser.getIsDeleted() != null && adminUser.getIsDeleted() != 0) {
                        issues.add("admin用户已被标记为删除");
                        suggestions.add("将admin用户的is_deleted字段设置为0");
                    }
                    
                } else {
                    userQueryTest.put("querySuccess", true);
                    userQueryTest.put("userExists", false);
                    
                    logger.warn("[用户查询测试] 未查询到admin用户");
                    issues.add("未查询到admin用户");
                    suggestions.add("确保admin用户存在于sys_user表中");
                }
                
                userQueryTest.put("error", "");
                
            } catch (Exception e) {
                logger.error("[用户查询测试] 用户查询失败", e);
                userQueryTest.put("querySuccess", false);
                userQueryTest.put("userExists", false);
                userQueryTest.put("error", e.getMessage());
                
                issues.add("用户查询失败: " + e.getMessage());
                suggestions.add("检查User实体类映射和数据库结构");
            }
            
            response.put("userQueryTest", userQueryTest);
            
            // 6. JWT密钥验证
            Map<String, Object> jwtTest = new HashMap<>();
            
            try {
                logger.info("[JWT密钥验证] 开始测试JWT密钥功能");
                
                boolean secretConfigured = jwtSecret != null && !jwtSecret.isEmpty();
                jwtTest.put("secretConfigured", secretConfigured);
                jwtTest.put("secretLength", jwtSecret != null ? jwtSecret.length() : 0);
                
                if (secretConfigured) {
                    // 测试JWT生成功能
                    try {
                        // 创建一个测试用户对象
                        User testUser = new User();
                        testUser.setId(1L);
                        testUser.setUsername("test_user");
                        testUser.setTenantId(1L);
                        
                        // 生成测试令牌
                        String testToken = generateToken(testUser);
                        
                        jwtTest.put("tokenGenerationWorking", true);
                        jwtTest.put("testToken", testToken.substring(0, 20) + "...");
                        
                        logger.debug("[JWT密钥验证] JWT生成成功: {}", testToken.substring(0, 20) + "...");
                        
                        // 检查密钥长度是否足够安全
                        if (jwtSecret.length() < 16) {
                            issues.add("JWT密钥长度不足(建议至少16个字符)");
                            suggestions.add("在application.yml中增加jwt.secret的长度，提高安全性");
                        }
                        
                    } catch (Exception e) {
                        logger.error("[JWT密钥验证] JWT生成失败", e);
                        jwtTest.put("tokenGenerationWorking", false);
                        jwtTest.put("tokenGenerationError", e.getMessage());
                        
                        issues.add("JWT生成失败: " + e.getMessage());
                        suggestions.add("检查JWT密钥格式和长度");
                    }
                } else {
                    logger.warn("[JWT密钥验证] JWT密钥未配置");
                    issues.add("JWT密钥未配置");
                    suggestions.add("在application.yml中配置jwt.secret");
                    jwtTest.put("tokenGenerationWorking", false);
                }
                
                jwtTest.put("error", "");
                
            } catch (Exception e) {
                logger.error("[JWT密钥验证] JWT测试失败", e);
                jwtTest.put("secretConfigured", false);
                jwtTest.put("tokenGenerationWorking", false);
                jwtTest.put("error", e.getMessage());
                
                issues.add("JWT测试失败: " + e.getMessage());
                suggestions.add("检查JWT相关配置");
            }
            
            response.put("jwtTest", jwtTest);
            
            // 7. 整理问题和建议
            logger.info("[综合诊断] 诊断完成，共发现 {} 个问题", issues.size());
            response.put("issuesCount", issues.size());
            response.put("suggestionsCount", suggestions.size());
            
            // 将问题和建议添加到响应
            response.put("issues", issues);
            response.put("suggestions", suggestions);
            
            logger.info("===== 综合诊断接口完成 =====");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("===== 综合诊断接口发生异常 =====", e);
            response.put("code", 500);
            response.put("message", "诊断失败: " + e.getMessage());
            return ResponseEntity.status(500).body(response);
        }
    }
    
    /**
     * 发送密码重置验证码
     */
    @Operation(summary = "发送密码重置验证码", description = "向用户邮箱发送密码重置验证码")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "验证码发送成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "发送失败，邮箱错误或不存在", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/reset-password/send-code")
    public ResponseEntity<Map<String, Object>> sendResetCode(
            @Parameter(description = "密码重置请求数据", required = true, schema = @Schema(example = "{\"email\": \"test@example.com\"}"))
            @RequestBody Map<String, Object> request) {
        logger.info("密码重置验证码请求: {}", request);
        
        try {
            if (request == null || request.get("email") == null) {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "邮箱不能为空"));
            }
            
            String email = (String) request.get("email");
            boolean success = passwordResetService.sendResetCode(email);
            
            if (success) {
                return ResponseEntity.ok(buildSuccessResponse("验证码发送成功", null));
            } else {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "验证码发送失败，请检查邮箱是否正确"));
            }
        } catch (Exception e) {
            logger.error("发送密码重置验证码失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "发送验证码失败: " + e.getMessage()));
        }
    }
    
    /**
     * 验证密码重置验证码
     */
    @Operation(summary = "验证密码重置验证码", description = "验证用户提供的密码重置验证码是否有效")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "验证码验证成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "验证码无效或已过期", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/reset-password/verify-code")
    public ResponseEntity<Map<String, Object>> verifyResetCode(
            @Parameter(description = "验证码验证请求数据", required = true, schema = @Schema(example = "{\"email\": \"test@example.com\", \"code\": \"123456\"}"))
            @RequestBody Map<String, Object> request) {
        logger.info("密码重置验证码验证请求: {}", request);
        
        try {
            if (request == null || request.get("email") == null || request.get("code") == null) {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "邮箱和验证码不能为空"));
            }
            
            String email = (String) request.get("email");
            String code = (String) request.get("code");
            boolean success = passwordResetService.verifyResetCode(email, code);
            
            if (success) {
                return ResponseEntity.ok(buildSuccessResponse("验证码验证成功", null));
            } else {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "验证码无效或已过期"));
            }
        } catch (Exception e) {
            logger.error("验证密码重置验证码失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "验证验证码失败: " + e.getMessage()));
        }
    }
    
    /**
     * 重置密码
     */
    @Operation(summary = "重置密码", description = "使用验证码重置用户密码")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "密码重置成功", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "400", description = "重置失败，验证码错误或参数无效", content = @Content(mediaType = "application/json")),
        @ApiResponse(responseCode = "500", description = "服务器内部错误", content = @Content(mediaType = "application/json"))
    })
    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(
            @Parameter(description = "密码重置请求数据", required = true, schema = @Schema(example = "{\"email\": \"test@example.com\", \"code\": \"123456\", \"newPassword\": \"newpassword123\"}"))
            @RequestBody Map<String, Object> request) {
        logger.info("密码重置请求: {}", request);
        
        try {
            if (request == null || request.get("email") == null || request.get("code") == null || request.get("newPassword") == null) {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "邮箱、验证码和新密码不能为空"));
            }
            
            String email = (String) request.get("email");
            String code = (String) request.get("code");
            String newPassword = (String) request.get("newPassword");
            
            // 密码长度校验
            if (newPassword.length() < 6) {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "新密码长度不能少于6位"));
            }
            
            boolean success = passwordResetService.resetPassword(email, code, newPassword);
            
            if (success) {
                return ResponseEntity.ok(buildSuccessResponse("密码重置成功", null));
            } else {
                return ResponseEntity.badRequest().body(buildErrorResponse(400, "密码重置失败，请检查验证码是否正确"));
            }
        } catch (Exception e) {
            logger.error("密码重置失败", e);
            return ResponseEntity.status(500).body(buildErrorResponse(500, "密码重置失败: " + e.getMessage()));
        }
    }
}
