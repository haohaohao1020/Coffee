package com.coffee.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.common.UserContext;
import com.coffee.entity.Coupon;
import com.coffee.entity.UserCoupon;
import com.coffee.mapper.CouponMapper;
import com.coffee.mapper.UserCouponMapper;
import com.coffee.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @Override
    public List<Map<String, Object>> getMyCoupons(String status) {
        Long userId = UserContext.getUserId();
        
        List<UserCoupon> userCoupons = userCouponMapper.selectList(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
        );

        if (CollUtil.isEmpty(userCoupons)) {
            return new ArrayList<>();
        }

        List<Long> couponIds = userCoupons.stream()
            .map(UserCoupon::getCouponId)
            .collect(Collectors.toList());

        List<Coupon> coupons = couponMapper.selectList(
            new LambdaQueryWrapper<Coupon>()
                .in(Coupon::getId, couponIds)
        );

        Map<Long, UserCoupon> userCouponMap = userCoupons.stream()
            .collect(Collectors.toMap(UserCoupon::getCouponId, uc -> uc));

        List<Map<String, Object>> result = new ArrayList<>();
        for (Coupon coupon : coupons) {
            UserCoupon userCoupon = userCouponMap.get(coupon.getId());
            
            String couponStatus = "available";
            if (userCoupon.getStatus() == 1) {
                couponStatus = "used";
            } else if (coupon.getEndTime().isBefore(LocalDateTime.now())) {
                couponStatus = "expired";
            }

            if (status != null && !status.equals("all") && !status.equals(couponStatus)) {
                continue;
            }

            Map<String, Object> vo = new HashMap<>();
            vo.put("id", coupon.getId());
            vo.put("name", coupon.getName());
            vo.put("type", coupon.getType());
            vo.put("value", coupon.getValue());
            vo.put("minAmount", coupon.getMinAmount());
            vo.put("description", coupon.getDescription());
            vo.put("startTime", coupon.getStartTime());
            vo.put("endTime", coupon.getEndTime());
            vo.put("status", couponStatus);
            result.add(vo);
        }
        return result;
    }

    @Override
    public List<Map<String, Object>> getAvailableCoupons(BigDecimal amount) {
        Long userId = UserContext.getUserId();
        
        List<UserCoupon> userCoupons = userCouponMapper.selectList(
            new LambdaQueryWrapper<UserCoupon>()
                .eq(UserCoupon::getUserId, userId)
                .eq(UserCoupon::getStatus, 0)
        );

        if (CollUtil.isEmpty(userCoupons)) {
            return new ArrayList<>();
        }

        List<Long> couponIds = userCoupons.stream()
            .map(UserCoupon::getCouponId)
            .collect(Collectors.toList());

        LocalDateTime now = LocalDateTime.now();
        List<Coupon> coupons = couponMapper.selectList(
            new LambdaQueryWrapper<Coupon>()
                .in(Coupon::getId, couponIds)
                .le(Coupon::getStartTime, now)
                .ge(Coupon::getEndTime, now)
        );

        List<Map<String, Object>> result = new ArrayList<>();
        for (Coupon coupon : coupons) {
            if (amount.compareTo(coupon.getMinAmount()) < 0) {
                continue;
            }

            Map<String, Object> vo = new HashMap<>();
            vo.put("id", coupon.getId());
            vo.put("name", coupon.getName());
            vo.put("type", coupon.getType());
            vo.put("value", coupon.getValue());
            vo.put("minAmount", coupon.getMinAmount());
            vo.put("description", coupon.getDescription());
            vo.put("startTime", coupon.getStartTime());
            vo.put("endTime", coupon.getEndTime());
            vo.put("status", "available");
            result.add(vo);
        }
        return result;
    }

    @Override
    public Map<String, Object> calculateDiscount(Long couponId, BigDecimal amount) {
        Map<String, Object> result = new HashMap<>();
        
        if (couponId == null) {
            result.put("discountAmount", BigDecimal.ZERO);
            result.put("payAmount", amount);
            return result;
        }

        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null) {
            throw new RuntimeException("优惠券不存在");
        }

        if (amount.compareTo(coupon.getMinAmount()) < 0) {
            throw new RuntimeException("不满足优惠券使用条件");
        }

        BigDecimal discountAmount;
        if ("discount".equals(coupon.getType())) {
            discountAmount = coupon.getValue();
        } else {
            discountAmount = amount.multiply(BigDecimal.ONE.subtract(coupon.getValue()));
        }

        BigDecimal payAmount = amount.subtract(discountAmount);
        if (payAmount.compareTo(BigDecimal.ZERO) < 0) {
            payAmount = BigDecimal.ZERO;
        }

        result.put("couponId", coupon.getId());
        result.put("couponName", coupon.getName());
        result.put("discountAmount", discountAmount);
        result.put("payAmount", payAmount);
        return result;
    }
}
