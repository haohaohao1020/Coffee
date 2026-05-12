package com.coffee.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.dto.EmployeeDTO;
import com.coffee.dto.EmployeeLoginDTO;
import com.coffee.entity.Employee;

import java.util.Map;

public interface EmployeeService extends IService<Employee> {
    Map<String, Object> login(EmployeeLoginDTO dto, String ip);
    void logout(String token);
    Map<String, Object> getEmployeeInfo(Long id);
    Page<Employee> getEmployeePage(Integer page, Integer size, Integer status, Long roleId, String keyword);
    void addEmployee(EmployeeDTO dto);
    void updateEmployee(EmployeeDTO dto);
    void deleteEmployee(Long id);
    void toggleStatus(Long id, Integer status);
    void resetPassword(Long id);
}
