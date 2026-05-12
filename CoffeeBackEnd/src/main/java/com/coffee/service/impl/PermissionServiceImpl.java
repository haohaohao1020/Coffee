package com.coffee.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.entity.Permission;
import com.coffee.entity.Role;
import com.coffee.mapper.PermissionMapper;
import com.coffee.service.PermissionService;
import com.coffee.service.RoleService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl extends ServiceImpl<PermissionMapper, Permission> implements PermissionService {

    private final PermissionMapper permissionMapper;
    private final RoleService roleService;
    private final ObjectMapper objectMapper;

    @Override
    public List<Permission> getAllPermissions() {
        return permissionMapper.selectList(
            new LambdaQueryWrapper<Permission>()
                .orderByAsc(Permission::getSort)
        );
    }

    @Override
    public List<Permission> getPermissionsByRoleId(Long roleId) {
        Role role = roleService.getById(roleId);
        if (role == null || StrUtil.isBlank(role.getPermissions())) {
            return Collections.emptyList();
        }
        
        List<Long> permissionIds = parsePermissionIds(role.getPermissions());
        if (permissionIds.isEmpty()) {
            return Collections.emptyList();
        }
        
        return permissionMapper.selectList(
            new LambdaQueryWrapper<Permission>()
                .in(Permission::getId, permissionIds)
                .orderByAsc(Permission::getSort)
        );
    }

    @Override
    public List<Permission> buildMenuTree(List<Permission> permissions) {
        if (permissions == null || permissions.isEmpty()) {
            return Collections.emptyList();
        }
        
        Set<Long> menuIds = permissions.stream()
            .filter(p -> p.getType() == 1)
            .map(Permission::getId)
            .collect(Collectors.toSet());
        
        Set<Long> parentIds = permissions.stream()
            .map(Permission::getParentId)
            .collect(Collectors.toSet());
        
        for (Long parentId : parentIds) {
            if (parentId != null && parentId > 0 && !menuIds.contains(parentId)) {
                Permission parent = permissionMapper.selectById(parentId);
                if (parent != null && parent.getType() == 1) {
                    menuIds.add(parentId);
                }
            }
        }
        
        List<Permission> allMenus = permissionMapper.selectList(
            new LambdaQueryWrapper<Permission>()
                .eq(Permission::getType, 1)
                .in(Permission::getId, menuIds)
                .orderByAsc(Permission::getSort)
        );
        
        Map<Long, List<Permission>> parentMap = allMenus.stream()
            .collect(Collectors.groupingBy(Permission::getParentId));
        
        List<Permission> roots = parentMap.getOrDefault(0L, Collections.emptyList());
        buildTree(roots, parentMap);
        
        return roots;
    }

    @Override
    public List<String> getPermissionCodesByRoleId(Long roleId) {
        List<Permission> permissions = getPermissionsByRoleId(roleId);
        return permissions.stream()
            .map(Permission::getCode)
            .filter(StrUtil::isNotBlank)
            .collect(Collectors.toList());
    }

    private void buildTree(List<Permission> nodes, Map<Long, List<Permission>> parentMap) {
        for (Permission node : nodes) {
            List<Permission> children = parentMap.get(node.getId());
            if (children != null && !children.isEmpty()) {
                buildTree(children, parentMap);
            }
        }
    }

    private List<Long> parsePermissionIds(String permissionsJson) {
        if (StrUtil.isBlank(permissionsJson)) {
            return Collections.emptyList();
        }
        try {
            return objectMapper.readValue(permissionsJson, new TypeReference<List<Long>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
