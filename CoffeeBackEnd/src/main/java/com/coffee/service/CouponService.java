package com.coffee.service;

import com.coffee.entity.Coupon;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface CouponService {
    List<Map<String, Object>> getMyCoupons(String status);
    List<Map<String, Object>> getAvailableCoupons(BigDecimal amount);
    Map<String, Object> calculateDiscount(Long couponId, BigDecimal amount);
}
