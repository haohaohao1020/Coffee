package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.entity.Permission;
import com.coffee.entity.Role;
import com.coffee.service.PermissionService;
import com.coffee.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/role")
@RequiredArgsConstructor
public class AdminRoleController {

    private final RoleService roleService;
    private final PermissionService permissionService;

    @GetMapping("/list")
    public Result<List<Role>> getRoleList() {
        List<Role> roles = roleService.getAllRoles();
        return Result.success(roles);
    }

    @GetMapping("/permissions")
    public Result<List<Permission>> getAllPermissions() {
        List<Permission> permissions = permissionService.getAllPermissions();
        return Result.success(permissions);
    }

    @GetMapping("/permissionIds/{roleId}")
    public Result<List<Long>> getPermissionIds(@PathVariable Long roleId) {
        List<Permission> permissions = permissionService.getPermissionsByRoleId(roleId);
        return Result.success(
            permissions.stream().map(Permission::getId).collect(java.util.stream.Collectors.toList())
        );
    }

    @PostMapping("/add")
    public Result<Void> addRole(@RequestBody Role role) {
        roleService.addRole(role);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateRole(@RequestBody Role role) {
        roleService.updateRole(role);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    public Result<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }

    @PostMapping("/assignPermissions")
    public Result<Void> assignPermissions(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Long> permissionIds = (List<Long>) params.get("permissionIds");
        roleService.assignPermissions(roleId, permissionIds);
        return Result.success();
    }
}
