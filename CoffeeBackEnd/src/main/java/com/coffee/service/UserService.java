package com.coffee.service;

import com.coffee.dto.LoginDTO;
import com.coffee.dto.SendCodeDTO;
import com.coffee.entity.User;

public interface UserService {
    void sendCode(SendCodeDTO dto);
    Object login(LoginDTO dto);
    User getUserInfo();
    void logout();
}
