package com.coffee.security;

import com.coffee.common.UserContext;
import com.coffee.exception.BusinessException;
import com.coffee.utils.JwtUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;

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
        if (!jwtUtils.validateToken(token)) {
            throw new BusinessException(401, "未登录或登录已过期");
        }

        Long userId = jwtUtils.getUserIdFromToken(token);
        String phone = jwtUtils.getPhoneFromToken(token);
        UserContext.setUserId(userId);
        UserContext.setPhone(phone);

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private boolean isPublicUri(String uri) {
        return uri.contains("/user/login") 
                || uri.contains("/user/sendCode")
                || uri.contains("/store/info")
                || uri.contains("/goods/")
                || uri.contains("/activity/")
                || uri.contains("/error");
    }
}
