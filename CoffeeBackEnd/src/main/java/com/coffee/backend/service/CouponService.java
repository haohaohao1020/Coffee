package com.coffee.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.backend.entity.Coupon;

import java.math.BigDecimal;
import java.util.List;

public interface CouponService extends IService<Coupon> {
    List<Coupon> getUserCoupons(String status);
    List<Coupon> getAvailableCoupons(BigDecimal amount);
    BigDecimal calculateDiscount(Coupon coupon, BigDecimal amount);
    boolean validateCoupon(Long couponId, BigDecimal amount);
}
