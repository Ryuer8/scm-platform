package com.scm.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scm.user.entity.Menu;
import com.scm.user.entity.Role;
import com.scm.user.entity.RoleMenu;
import com.scm.user.entity.User;
import com.scm.user.entity.UserRole;
import com.scm.user.mapper.MenuMapper;
import com.scm.user.mapper.UserMapper;
import com.scm.user.service.MenuService;
import com.scm.user.service.RoleMenuService;
import com.scm.user.service.RoleService;
import com.scm.user.service.UserRoleService;
import com.scm.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * 用户表 服务实现类
 * </p>
 *
 * @author scm
 * @since 2025-12-10
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private UserRoleService userRoleService;

    @Autowired
    private RoleService roleService;

    @Autowired
    private RoleMenuService roleMenuService;

    @Autowired
    private MenuService menuService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRoles(Long userId, List<Long> roleIds) {
        // 先删除用户现有角色
        QueryWrapper<UserRole> userRoleWrapper = new QueryWrapper<>();
        userRoleWrapper.eq("user_id", userId);
        userRoleService.remove(userRoleWrapper);

        // 添加新角色
        if (roleIds != null && !roleIds.isEmpty()) {
            List<UserRole> userRoles = roleIds.stream()
                    .map(roleId -> {
                        UserRole userRole = new UserRole();
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        return userRole;
                    })
                    .collect(Collectors.toList());
            return userRoleService.saveBatch(userRoles);
        }
        return true;
    }

    @Override
    public List<Role> getUserRoles(Long userId) {
        // 查询用户角色关联
        QueryWrapper<UserRole> userRoleWrapper = new QueryWrapper<>();
        userRoleWrapper.eq("user_id", userId);
        List<UserRole> userRoles = userRoleService.list(userRoleWrapper);

        if (userRoles.isEmpty()) {
            return Collections.emptyList();
        }

        // 查询角色信息
        List<Long> roleIds = userRoles.stream()
                .map(UserRole::getRoleId)
                .collect(Collectors.toList());
        return roleService.listByIds(roleIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignMenuPermissions(Long roleId, List<Long> menuIds) {
        // 先删除角色现有菜单权限
        QueryWrapper<RoleMenu> roleMenuWrapper = new QueryWrapper<>();
        roleMenuWrapper.eq("role_id", roleId);
        roleMenuService.remove(roleMenuWrapper);

        // 添加新菜单权限
        if (menuIds != null && !menuIds.isEmpty()) {
            List<RoleMenu> roleMenus = menuIds.stream()
                    .map(menuId -> {
                        RoleMenu roleMenu = new RoleMenu();
                        roleMenu.setRoleId(roleId);
                        roleMenu.setMenuId(menuId);
                        return roleMenu;
                    })
                    .collect(Collectors.toList());
            return roleMenuService.saveBatch(roleMenus);
        }
        return true;
    }

    @Override
    public List<Long> getRoleMenuPermissions(Long roleId) {
        // 查询角色菜单关联
        QueryWrapper<RoleMenu> roleMenuWrapper = new QueryWrapper<>();
        roleMenuWrapper.eq("role_id", roleId);
        List<RoleMenu> roleMenus = roleMenuService.list(roleMenuWrapper);

        return roleMenus.stream()
                .map(RoleMenu::getMenuId)
                .collect(Collectors.toList());
    }

    @Override
    public boolean hasPermission(Long userId, String permission) {
        // 获取用户所有权限
        List<String> permissions = getUserPermissions(userId);
        return permissions.contains(permission);
    }

    @Override
    public List<String> getUserPermissions(Long userId) {
        List<String> permissions = new ArrayList<>();

        // 获取用户角色
        List<Role> roles = getUserRoles(userId);
        if (roles.isEmpty()) {
            return permissions;
        }

        // 获取角色ID列表
        List<Long> roleIds = roles.stream()
                .map(Role::getId)
                .collect(Collectors.toList());

        // 查询角色菜单关联
        QueryWrapper<RoleMenu> roleMenuWrapper = new QueryWrapper<>();
        roleMenuWrapper.in("role_id", roleIds);
        List<RoleMenu> roleMenus = roleMenuService.list(roleMenuWrapper);

        if (roleMenus.isEmpty()) {
            return permissions;
        }

        // 获取菜单ID列表
        List<Long> menuIds = roleMenus.stream()
                .map(RoleMenu::getMenuId)
                .distinct()
                .collect(Collectors.toList());

        // 查询菜单信息
        List<Menu> menus = menuService.listByIds(menuIds);

        // 提取权限标识
        return menus.stream()
                .map(Menu::getPerms)
                .filter(perm -> perm != null && !perm.isEmpty())
                .distinct()
                .collect(Collectors.toList());
    }
}
