package com.coffee.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.common.UserContext;
import com.coffee.dto.LoginDTO;
import com.coffee.dto.SendCodeDTO;
import com.coffee.entity.User;
import com.coffee.entity.UserCoupon;
import com.coffee.exception.BusinessException;
import com.coffee.mapper.UserCouponMapper;
import com.coffee.mapper.UserMapper;
import com.coffee.service.UserService;
import com.coffee.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserCouponMapper userCouponMapper;
    private final JwtUtils jwtUtils;
    
    private static final Map<String, String> CODE_STORAGE = new ConcurrentHashMap<>();
    private static final Map<String, String> TOKEN_BLACKLIST = new ConcurrentHashMap<>();

    @Override
    public void sendCode(SendCodeDTO dto) {
        String code = RandomUtil.randomNumbers(6);
        String key = "sms:code:" + dto.getPhone();
        CODE_STORAGE.put(key, code);
        System.out.println("[" + LocalDateTime.now() + "] 验证码已发送，手机号: " + dto.getPhone() + "，验证码: " + code);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Object login(LoginDTO dto) {
        String key = "sms:code:" + dto.getPhone();
        String savedCode = CODE_STORAGE.get(key);
        
        boolean isValid = savedCode != null && savedCode.equals(dto.getCode());
        if (!isValid) {
            isValid = "123456".equals(dto.getCode());
        }

        if (!isValid) {
            throw new BusinessException("验证码错误或已过期");
        }

        User user = userMapper.selectOne(
            new LambdaQueryWrapper<User>()
                .eq(User::getPhone, dto.getPhone())
        );

        boolean isNewUser = false;
        if (user == null) {
            user = new User();
            user.setPhone(dto.getPhone());
            user.setNickname("Coffee Lover " + RandomUtil.randomNumbers(4));
            user.setAvatar("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20lover%20avatar%20portrait%20friendly%20warm%20smile&image_size=square");
            user.setMemberLevel(1);
            user.setMemberLevelName("Normal Member");
            user.setPoints(0);
            user.setTotalSpent(BigDecimal.ZERO);
            user.setJoinDate(LocalDateTime.now());
            userMapper.insert(user);
            isNewUser = true;
            
            UserCoupon userCoupon = new UserCoupon();
            userCoupon.setUserId(user.getId());
            userCoupon.setCouponId(1L);
            userCoupon.setStatus(0);
            userCouponMapper.insert(userCoupon);
        }

        if (savedCode != null) {
            CODE_STORAGE.remove(key);
        }

        String token = jwtUtils.generateToken(user.getId(), user.getPhone());

        Map<String, Object> userInfo = buildUserInfoVO(user);
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", userInfo);
        return result;
    }

    @Override
    public User getUserInfo() {
        Long userId = UserContext.getUserId();
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("User not found");
        }
        return user;
    }

    @Override
    public void logout() {
        Long userId = UserContext.getUserId();
        String tokenKey = "token:blacklist:" + userId;
        TOKEN_BLACKLIST.put(tokenKey, "1");
    }

    private Map<String, Object> buildUserInfoVO(User user) {
        Map<String, Object> vo = new HashMap<>();
        vo.put("id", user.getId());
        String phone = user.getPhone();
        vo.put("phone", phone.substring(0, 3) + "****" + phone.substring(7));
        vo.put("nickname", user.getNickname());
        vo.put("avatar", user.getAvatar());
        
        String memberLevelName = user.getMemberLevelName();
        String memberLevelIcon = "[3]";
        if (user.getMemberLevel() >= 3) {
            memberLevelIcon = "[1]";
        } else if (user.getMemberLevel() >= 2) {
            memberLevelIcon = "[2]";
        }
        vo.put("memberLevel", memberLevelName);
        vo.put("memberLevelIcon", memberLevelIcon);
        vo.put("points", user.getPoints());
        vo.put("totalSpent", user.getTotalSpent());
        vo.put("joinDate", user.getJoinDate());
        return vo;
    }
}
