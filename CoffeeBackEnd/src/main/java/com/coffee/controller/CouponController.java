package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getMyCoupons(
            @RequestParam(required = false) String status) {
        List<Map<String, Object>> coupons = couponService.getMyCoupons(status);
        return Result.success(coupons);
    }

    @GetMapping("/available")
    public Result<List<Map<String, Object>>> getAvailableCoupons(
            @RequestParam BigDecimal amount) {
        List<Map<String, Object>> coupons = couponService.getAvailableCoupons(amount);
        return Result.success(coupons);
    }

    @GetMapping("/calculate")
    public Result<Map<String, Object>> calculateDiscount(
            @RequestParam(required = false) Long couponId,
            @RequestParam BigDecimal amount) {
        Map<String, Object> result = couponService.calculateDiscount(couponId, amount);
        return Result.success(result);
    }
}
