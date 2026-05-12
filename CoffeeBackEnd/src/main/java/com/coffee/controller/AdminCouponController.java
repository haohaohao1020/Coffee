package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.common.Result;
import com.coffee.entity.Coupon;
import com.coffee.entity.User;
import com.coffee.entity.UserCoupon;
import com.coffee.mapper.CouponMapper;
import com.coffee.mapper.UserCouponMapper;
import com.coffee.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/coupon")
@RequiredArgsConstructor
public class AdminCouponController {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;
    private final UserMapper userMapper;

    @GetMapping("/list")
    public Result<Page<Coupon>> getCouponList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<Coupon> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Coupon> wrapper = new LambdaQueryWrapper<>();
        
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Coupon::getType, type);
        }
        if (status != null) {
            wrapper.eq(Coupon::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Coupon::getName, keyword);
        }
        wrapper.orderByDesc(Coupon::getCreateTime);
        
        Page<Coupon> result = couponMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getCouponDetail(@PathVariable Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        
        Long issuedCount = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>().eq(UserCoupon::getCouponId, id)
        );
        Long usedCount = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getCouponId, id)
                .eq(UserCoupon::getStatus, 1)
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("coupon", coupon);
        result.put("issuedCount", issuedCount);
        result.put("usedCount", usedCount);
        
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<Void> addCoupon(@RequestBody Coupon coupon) {
        coupon.setCreateTime(LocalDateTime.now());
        coupon.setUpdateTime(LocalDateTime.now());
        if (coupon.getStatus() == null) coupon.setStatus(1);
        couponMapper.insert(coupon);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateCoupon(@RequestBody Coupon coupon) {
        coupon.setUpdateTime(LocalDateTime.now());
        couponMapper.updateById(coupon);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        couponMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/toggle/{id}")
    public Result<Void> toggleCoupon(@PathVariable Long id, @RequestParam Integer status) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        coupon.setStatus(status);
        coupon.setUpdateTime(LocalDateTime.now());
        couponMapper.updateById(coupon);
        return Result.success();
    }

    @PostMapping("/issue")
    public Result<Void> issueCoupon(@RequestParam Long couponId,
                                     @RequestParam Long userId,
                                     @RequestParam(required = false) String remark) {
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            return Result.error("优惠券不存在");
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        Long alreadyIssued = userCouponMapper.selectCount(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getCouponId, couponId)
                .eq(UserCoupon::getUserId, userId)
        );
        if (alreadyIssued > 0) {
            return Result.error("该用户已领取此优惠券");
        }
        
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setCouponId(couponId);
        userCoupon.setStatus(0);
        userCoupon.setCreateTime(LocalDateTime.now());
        userCouponMapper.insert(userCoupon);
        
        return Result.success();
    }

    @GetMapping("/records")
    public Result<Page<Map<String, Object>>> getRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long couponId,
            @RequestParam(required = false) Integer status) {
        Page<UserCoupon> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        
        if (couponId != null) {
            wrapper.eq(UserCoupon::getCouponId, couponId);
        }
        if (status != null) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        wrapper.orderByDesc(UserCoupon::getCreateTime);
        
        Page<UserCoupon> records = userCouponMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserCoupon record : records.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", record.getId());
            map.put("userId", record.getUserId());
            map.put("couponId", record.getCouponId());
            map.put("status", record.getStatus());
            map.put("createTime", record.getCreateTime());
            map.put("useTime", record.getUsedTime());
            
            User user = userMapper.selectById(record.getUserId());
            if (user != null) {
                map.put("userPhone", user.getPhone());
                map.put("userNickname", user.getNickname());
            }
            
            Coupon coupon = couponMapper.selectById(record.getCouponId());
            if (coupon != null) {
                map.put("couponName", coupon.getName());
            }
            
            result.add(map);
        }
        
        Page<Map<String, Object>> pageResult = new Page<>();
        pageResult.setRecords(result);
        pageResult.setTotal(records.getTotal());
        pageResult.setCurrent(records.getCurrent());
        pageResult.setSize(records.getSize());
        
        return Result.success(pageResult);
    }
}
