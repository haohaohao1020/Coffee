package com.coffee.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.entity.Role;
import com.coffee.exception.BusinessException;
import com.coffee.mapper.RoleMapper;
import com.coffee.service.RoleService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {

    private final RoleMapper roleMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<Role> getAllRoles() {
        return roleMapper.selectList(
            new LambdaQueryWrapper<Role>()
                .orderByAsc(Role::getId)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(Role role) {
        Role exists = roleMapper.selectOne(
            new LambdaQueryWrapper<Role>()
                .eq(Role::getName, role.getName())
        );
        if (exists != null) {
            throw new BusinessException("角色名称已存在");
        }
        roleMapper.insert(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(Role role) {
        Role old = roleMapper.selectById(role.getId());
        if (old == null) {
            throw new BusinessException("角色不存在");
        }
        roleMapper.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        if (id <= 3) {
            throw new BusinessException("系统内置角色不可删除");
        }
        roleMapper.deleteById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        try {
            String json = objectMapper.writeValueAsString(permissionIds);
            role.setPermissions(json);
            roleMapper.updateById(role);
        } catch (Exception e) {
            throw new BusinessException("权限保存失败");
        }
    }
}
