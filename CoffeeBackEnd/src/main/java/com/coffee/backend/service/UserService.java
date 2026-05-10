package com.coffee.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.backend.dto.LoginDTO;
import com.coffee.backend.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    Map<String, Object> login(LoginDTO dto);
    void sendCode(String phone);
    User getCurrentUser();
    void logout(String token);
}
