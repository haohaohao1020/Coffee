package com.coffee.security;

import cn.hutool.core.util.StrUtil;
import com.coffee.common.EmployeeContext;
import com.coffee.entity.Employee;
import com.coffee.exception.BusinessException;
import com.coffee.service.EmployeeService;
import com.coffee.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@Component
@RequiredArgsConstructor
public class AdminJwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final EmployeeService employeeService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String authHeader = request.getHeader("Authorization");

        if ("OPTIONS".equals(request.getMethod())) {
            return true;
        }

        String uri = request.getRequestURI();
        if (isPublicUri(uri)) {
            return true;
        }

        if (!StringUtils.hasText(authHeader) || !authHeader.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录或登录已过期");
        }

        String token = authHeader.substring(7);
        if (token.startsWith("EMP_")) {
            token = token.substring(4);
        }
        
        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(401, "未登录或登录已过期");
        }

        Long employeeId = jwtUtils.getUserIdFromToken(token);
        String username = jwtUtils.getPhoneFromToken(token);
        
        Employee employee = employeeService.getById(employeeId);
        if (employee == null || employee.getStatus() != 1) {
            throw new BusinessException(401, "账号不存在或已被禁用");
        }

        EmployeeContext.setEmployeeId(employeeId);
        EmployeeContext.setEmployeeName(username);
        EmployeeContext.setRoleId(employee.getRoleId());

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        EmployeeContext.clear();
    }

    private boolean isPublicUri(String uri) {
        return uri.contains("/admin/employee/login") 
                || uri.contains("/error");
    }
}
