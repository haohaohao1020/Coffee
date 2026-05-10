package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.dto.LoginDTO;
import com.coffee.dto.SendCodeDTO;
import com.coffee.entity.User;
import com.coffee.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/sendCode")
    public Result<Void> sendCode(@RequestBody @Valid SendCodeDTO dto) {
        userService.sendCode(dto);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return Result.success();
    }

    @PostMapping("/login")
    public Result<Object> login(@RequestBody @Valid LoginDTO dto) {
        Object result = userService.login(dto);
        return Result.success(result);
    }

    @GetMapping("/info")
    public Result<Object> getUserInfo() {
        User user = userService.getUserInfo();
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", user.getId());
        String phone = user.getPhone();
        vo.put("phone", phone.substring(0, 3) + "****" + phone.substring(7));
        vo.put("nickname", user.getNickname());
        vo.put("avatar", user.getAvatar());
        
        String memberLevelName = user.getMemberLevelName();
        String memberLevelIcon = "🥉";
        if (user.getMemberLevel() >= 3) {
            memberLevelIcon = "🥇";
        } else if (user.getMemberLevel() >= 2) {
            memberLevelIcon = "🥈";
        }
        vo.put("memberLevel", memberLevelName);
        vo.put("memberLevelIcon", memberLevelIcon);
        vo.put("points", user.getPoints());
        vo.put("totalSpent", user.getTotalSpent());
        vo.put("joinDate", user.getJoinDate());
        return Result.success(vo);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        userService.logout();
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        return Result.success();
    }
}
