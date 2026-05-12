package com.coffee.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.common.EmployeeContext;
import com.coffee.common.Result;
import com.coffee.dto.EmployeeDTO;
import com.coffee.dto.EmployeeLoginDTO;
import com.coffee.entity.Employee;
import com.coffee.entity.Permission;
import com.coffee.entity.Role;
import com.coffee.service.EmployeeService;
import com.coffee.service.PermissionService;
import com.coffee.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/employee")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final RoleService roleService;
    private final PermissionService permissionService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody EmployeeLoginDTO dto, 
                                              HttpServletRequest request) {
        String ip = request.getRemoteAddr();
        Map<String, Object> result = employeeService.login(dto, ip);
        return Result.success(result);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        String token = null;
        if (StringUtils.hasText(authHeader) && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
        }
        employeeService.logout(token);
        return Result.success();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Long employeeId = EmployeeContext.getEmployeeId();
        Map<String, Object> info = employeeService.getEmployeeInfo(employeeId);
        return Result.success(info);
    }

    @GetMapping("/menus")
    public Result<List<Permission>> getMenus() {
        Long employeeId = EmployeeContext.getEmployeeId();
        Employee employee = employeeService.getById(employeeId);
        List<Permission> permissions = permissionService.getPermissionsByRoleId(employee.getRoleId());
        List<Permission> menus = permissionService.buildMenuTree(permissions);
        return Result.success(menus);
    }

    @GetMapping("/roles")
    public Result<List<Role>> getRoles() {
        List<Role> roles = roleService.getAllRoles();
        return Result.success(roles);
    }

    @GetMapping("/list")
    public Result<Page<Employee>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long roleId,
            @RequestParam(required = false) String keyword) {
        Page<Employee> result = employeeService.getEmployeePage(page, size, status, roleId, keyword);
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<Void> add(@RequestBody EmployeeDTO dto) {
        employeeService.addEmployee(dto);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> update(@RequestBody EmployeeDTO dto) {
        employeeService.updateEmployee(dto);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return Result.success();
    }

    @PostMapping("/toggle/{id}")
    public Result<Void> toggle(@PathVariable Long id, @RequestParam Integer status) {
        employeeService.toggleStatus(id, status);
        return Result.success();
    }

    @PostMapping("/reset/{id}")
    public Result<Void> resetPassword(@PathVariable Long id) {
        employeeService.resetPassword(id);
        return Result.success();
    }
}
