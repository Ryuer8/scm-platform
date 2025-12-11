package com.scm.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.scm.user.entity.User;

/**
 * <p>
 * 用户表 Mapper 接口
 * </p>
 *
 * @author scm
 * @since 2025-12-10
 */
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 通过邮箱查询用户
     * @param email 用户邮箱
     * @return 用户信息
     */
    @InterceptorIgnore(tenantLine = "true")
    User selectOneByEmail(String email);
}
