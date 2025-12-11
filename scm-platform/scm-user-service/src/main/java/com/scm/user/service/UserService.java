package com.scm.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scm.user.entity.User;
import com.scm.user.entity.Role;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 用户表 服务类
 * </p>
 *
 * @author scm
 * @since 2025-12-10
 */
public interface UserService extends IService<User> {
    /**
     * 为用户分配角色
     * @param userId 用户ID
     * @param roleIds 角色ID列表
     * @return 是否成功
     */
    boolean assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户的角色列表
     * @param userId 用户ID
     * @return 角色列表
     */
    List<Role> getUserRoles(Long userId);

    /**
     * 为角色分配菜单权限
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     * @return 是否成功
     */
    boolean assignMenuPermissions(Long roleId, List<Long> menuIds);

    /**
     * 获取角色的菜单权限列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> getRoleMenuPermissions(Long roleId);

    /**
     * 验证用户是否有指定权限
     * @param userId 用户ID
     * @param permission 权限标识
     * @return 是否有权限
     */
    boolean hasPermission(Long userId, String permission);

    /**
     * 获取用户的所有权限
     * @param userId 用户ID
     * @return 权限标识列表
     */
    List<String> getUserPermissions(Long userId);
}
