package com.coffee.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.backend.dto.LoginDTO;
import com.coffee.backend.entity.User;
import com.coffee.backend.entity.UserCoupon;
import com.coffee.backend.exception.BusinessException;
import com.coffee.backend.mapper.UserCouponMapper;
import com.coffee.backend.mapper.UserMapper;
import com.coffee.backend.service.UserService;
import com.coffee.backend.utils.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final JwtUtils jwtUtils;
    private final StringRedisTemplate redisTemplate;
    private final UserCouponMapper userCouponMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> login(LoginDTO dto) {
        String phone = dto.getPhone();
        String code = dto.getCode();

        String redisKey = "sms:code:" + phone;
        String savedCode = redisTemplate.opsForValue().get(redisKey);
        
        if (savedCode == null) {
            throw new BusinessException("验证码已过期，请重新获取");
        }
        
        if (!"123456".equals(code) && !savedCode.equals(code)) {
            throw new BusinessException("验证码错误");
        }

        User user = this.getOne(new LambdaQueryWrapper<User>().eq(User::getPhone, phone));
        boolean isNewUser = false;
        if (user == null) {
            user = new User();
            user.setPhone(phone);
            user.setNickname("咖啡爱好者");
            user.setAvatar("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20lover%20avatar%20portrait%20friendly%20warm%20smile&image_size=square");
            user.setMemberLevel("金卡会员");
            user.setMemberLevelIcon("🥇");
            user.setPoints(2580);
            user.setTotalSpent(new java.math.BigDecimal("3680.00"));
            user.setJoinDate(LocalDate.now());
            user.setCreateTime(LocalDateTime.now());
            this.save(user);
            isNewUser = true;
        }

        if (user.getPhone().length() == 11) {
            user.setPhone(user.getPhone().substring(0, 3) + "****" + user.getPhone().substring(7));
        }

        String token = jwtUtils.generateToken(user.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);

        if (isNewUser) {
            com.coffee.backend.entity.Coupon dummy = new com.coffee.backend.entity.Coupon();
            dummy.setId(1L);
            dummy.setName("新人专享券");
            dummy.setType("discount");
            dummy.setValue(new java.math.BigDecimal("10.00"));
            dummy.setMinAmount(new java.math.BigDecimal("30.00"));
            UserCoupon uc = new UserCoupon();
            uc.setUserId(user.getId());
            uc.setCouponId(1L);
            uc.setStatus("available");
            uc.setCreateTime(LocalDateTime.now());
            userCouponMapper.insert(uc);
        }

        redisTemplate.delete(redisKey);

        return result;
    }

    @Override
    public void sendCode(String phone) {
        String code = "123456";
        String key = "sms:code:" + phone;
        redisTemplate.opsForValue().set(key, code, 5, TimeUnit.MINUTES);
    }

    @Override
    public User getCurrentUser() {
        Long userId = com.coffee.backend.common.UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        User user = this.getById(userId);
        if (user == null) {
            throw new BusinessException(401, "用户不存在");
        }
        if (user.getPhone().length() == 11) {
            user.setPhone(user.getPhone().substring(0, 3) + "****" + user.getPhone().substring(7));
        }
        return user;
    }

    @Override
    public void logout(String token) {
        String key = "token:blacklist:" + token;
        redisTemplate.opsForValue().set(key, "1", 7, TimeUnit.DAYS);
    }
}
