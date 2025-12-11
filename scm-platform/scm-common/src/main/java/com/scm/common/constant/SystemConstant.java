package com.scm.common.constant;

/**
 * 系统常量类
 */
public class SystemConstant {

    /**
     * 用户Token密钥
     */
    public static final String USER_TOKEN_KEY = "scm-platform-secret-key-2024";

    /**
     * 默认Token过期时间（24小时）
     */
    public static final Long DEFAULT_TOKEN_EXPIRE_TIME = 24 * 60 * 60 * 1000L;

    /**
     * Token在请求头中的名称
     */
    public static final String TOKEN_HEADER_NAME = "Authorization";

    /**
     * Token前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * 成功状态码
     */
    public static final Integer SUCCESS_CODE = 200;

    /**
     * 失败状态码
     */
    public static final Integer FAIL_CODE = 500;

    /**
     * 参数错误状态码
     */
    public static final Integer PARAM_ERROR_CODE = 400;

    /**
     * 未授权状态码
     */
    public static final Integer UNAUTHORIZED_CODE = 401;

    /**
     * 禁止访问状态码
     */
    public static final Integer FORBIDDEN_CODE = 403;

    /**
     * 资源不存在状态码
     */
    public static final Integer NOT_FOUND_CODE = 404;

    /**
     * 系统错误状态码
     */
    public static final Integer SYSTEM_ERROR_CODE = 500;

    /**
     * Redis缓存前缀
     */
    public static final String REDIS_CACHE_PREFIX = "scm:cache:";

    /**
     * Redis锁前缀
     */
    public static final String REDIS_LOCK_PREFIX = "scm:lock:";

    /**
     * 用户信息在Session中的键
     */
    public static final String USER_SESSION_KEY = "userSession";

    /**
     * 当前登录用户在ThreadLocal中的键
     */
    public static final String CURRENT_USER_KEY = "currentUser";
}
