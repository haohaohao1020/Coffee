package com.coffee.backend.controller;

import com.coffee.backend.common.Result;
import com.coffee.backend.dto.LoginDTO;
import com.coffee.backend.entity.User;
import com.coffee.backend.exception.BusinessException;
import com.coffee.backend.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Data
class SendCodeRequest {
    private String phone;
}

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final UserService userService;

    @PostMapping("/sendCode")
    public Result<Void> sendCode(@RequestBody(required = false) SendCodeRequest request,
                                 @RequestParam(required = false) String phone) {
        String targetPhone = phone;
        if (request != null && request.getPhone() != null) {
            targetPhone = request.getPhone();
        }
        
        if (targetPhone == null || !targetPhone.matches("^1\\d{10}$")) {
            throw new BusinessException("手机号格式不正确");
        }
        
        userService.sendCode(targetPhone);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginDTO dto) {
        Map<String, Object> result = userService.login(dto);
        return Result.success(result);
    }

    @GetMapping("/info")
    public Result<User> getInfo() {
        User user = userService.getCurrentUser();
        return Result.success(user);
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring(7);
            userService.logout(token);
        }
        return Result.success();
    }

    @GetMapping("/record")
    public Result<Map<String, Object>> getRecord(@RequestParam(required = false) String type) {
        User user = userService.getCurrentUser();
        Map<String, Object> result = new HashMap<>();
        
        if ("spending".equals(type)) {
            result.put("totalSpent", user.getTotalSpent());
            result.put("count", 52);
            result.put("avg", 70.77);
        } else {
            result.put("count", 52);
            result.put("avg", 70.77);
            result.put("fav", "拿铁咖啡");
            result.put("totalSpent", user.getTotalSpent());
        }
        
        return Result.success(result);
    }

    @GetMapping("/service")
    public Result<Map<String, Object>> getService() {
        Map<String, Object> result = new HashMap<>();
        result.put("phone", "400-888-8888");
        result.put("time", "08:00 - 22:00");
        result.put("email", "service@coffee-time.com");
        return Result.success(result);
    }
}
