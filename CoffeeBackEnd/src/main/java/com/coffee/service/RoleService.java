package com.coffee.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.entity.Role;

import java.util.List;

public interface RoleService extends IService<Role> {
    List<Role> getAllRoles();
    void addRole(Role role);
    void updateRole(Role role);
    void deleteRole(Long id);
    void assignPermissions(Long roleId, List<Long> permissionIds);
}
