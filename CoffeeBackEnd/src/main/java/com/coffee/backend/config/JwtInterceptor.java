package com.coffee.backend.config;

import com.coffee.backend.common.Result;
import com.coffee.backend.common.UserContext;
import com.coffee.backend.utils.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Arrays;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtInterceptor implements HandlerInterceptor {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    private static final List<String> WHITE_LIST = Arrays.asList(
            "/user/login",
            "/user/sendCode",
            "/store/info",
            "/goods/categories",
            "/goods/list",
            "/goods/detail",
            "/goods/hot",
            "/goods/new",
            "/activity/current"
    );

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        
        if (WHITE_LIST.stream().anyMatch(uri::startsWith)) {
            return true;
        }

        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            sendError(response, 401, "请先登录");
            return false;
        }

        String token = authorization.substring(7);
        try {
            if (!jwtUtils.validateToken(token) || jwtUtils.isTokenExpired(token)) {
                sendError(response, 401, "登录已过期，请重新登录");
                return false;
            }

            Long userId = jwtUtils.getUserIdFromToken(token);
            
            String blacklistKey = "token:blacklist:" + token;
            if (Boolean.TRUE.equals(redisTemplate.hasKey(blacklistKey))) {
                sendError(response, 401, "登录已过期，请重新登录");
                return false;
            }

            UserContext.setUserId(userId);
            return true;
        } catch (Exception e) {
            sendError(response, 401, "登录已过期，请重新登录");
            return false;
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    private void sendError(HttpServletResponse response, Integer code, String message) throws Exception {
        response.setContentType("application/json;charset=UTF-8");
        response.setStatus(200);
        response.getWriter().write(objectMapper.writeValueAsString(Result.error(code, message)));
    }
}
