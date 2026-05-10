package com.coffee.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.backend.common.UserContext;
import com.coffee.backend.entity.Coupon;
import com.coffee.backend.entity.UserCoupon;
import com.coffee.backend.exception.BusinessException;
import com.coffee.backend.mapper.CouponMapper;
import com.coffee.backend.mapper.UserCouponMapper;
import com.coffee.backend.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl extends ServiceImpl<CouponMapper, Coupon> implements CouponService {

    private final UserCouponMapper userCouponMapper;

    @Override
    public List<Coupon> getUserCoupons(String status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<UserCoupon> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserCoupon::getUserId, userId);
        if (status != null && !status.isEmpty()) {
            wrapper.eq(UserCoupon::getStatus, status);
        }
        List<UserCoupon> userCoupons = userCouponMapper.selectList(wrapper);

        if (userCoupons.isEmpty()) {
            List<Coupon> allCoupons = this.list(
                    new LambdaQueryWrapper<Coupon>()
                            .eq(Coupon::getStatus, "available")
            );
            return allCoupons;
        }

        List<Long> couponIds = userCoupons.stream()
                .map(UserCoupon::getCouponId)
                .collect(Collectors.toList());

        if (couponIds.isEmpty()) {
            return new ArrayList<>();
        }

        return this.listByIds(couponIds);
    }

    @Override
    public List<Coupon> getAvailableCoupons(BigDecimal amount) {
        Long userId = UserContext.getUserId();
        List<Coupon> availableCoupons;

        if (userId != null) {
            List<UserCoupon> userCoupons = userCouponMapper.selectList(
                    new LambdaQueryWrapper<UserCoupon>()
                            .eq(UserCoupon::getUserId, userId)
                            .eq(UserCoupon::getStatus, "available")
            );

            if (!userCoupons.isEmpty()) {
                List<Long> couponIds = userCoupons.stream()
                        .map(UserCoupon::getCouponId)
                        .collect(Collectors.toList());
                availableCoupons = this.listByIds(couponIds);
            } else {
                availableCoupons = this.list(
                        new LambdaQueryWrapper<Coupon>()
                                .eq(Coupon::getStatus, "available")
                );
            }
        } else {
            availableCoupons = this.list(
                    new LambdaQueryWrapper<Coupon>()
                            .eq(Coupon::getStatus, "available")
            );
        }

        LocalDateTime now = LocalDateTime.now();
        return availableCoupons.stream()
                .filter(c -> "available".equals(c.getStatus()))
                .filter(c -> c.getEndTime() == null || c.getEndTime().isAfter(now))
                .filter(c -> amount.compareTo(c.getMinAmount()) >= 0)
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculateDiscount(Coupon coupon, BigDecimal amount) {
        if (coupon == null) {
            return BigDecimal.ZERO;
        }

        if ("discount".equals(coupon.getType())) {
            return coupon.getValue();
        } else if ("percent".equals(coupon.getType())) {
            BigDecimal discount = amount.multiply(BigDecimal.ONE.subtract(coupon.getValue()));
            return discount.setScale(2, RoundingMode.HALF_UP);
        }

        return BigDecimal.ZERO;
    }

    @Override
    public boolean validateCoupon(Long couponId, BigDecimal amount) {
        Coupon coupon = this.getById(couponId);
        if (coupon == null) {
            throw new BusinessException("优惠券不存在");
        }

        if (!"available".equals(coupon.getStatus())) {
            throw new BusinessException("优惠券已失效");
        }

        LocalDateTime now = LocalDateTime.now();
        if (coupon.getEndTime() != null && coupon.getEndTime().isBefore(now)) {
            throw new BusinessException("优惠券已过期");
        }

        if (amount.compareTo(coupon.getMinAmount()) < 0) {
            throw new BusinessException("订单金额不满足优惠券使用条件");
        }

        return true;
    }
}
