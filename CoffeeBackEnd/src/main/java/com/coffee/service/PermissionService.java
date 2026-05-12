package com.coffee.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.entity.Permission;

import java.util.List;

public interface PermissionService extends IService<Permission> {
    List<Permission> getAllPermissions();
    List<Permission> getPermissionsByRoleId(Long roleId);
    List<Permission> buildMenuTree(List<Permission> permissions);
    List<String> getPermissionCodesByRoleId(Long roleId);
}
