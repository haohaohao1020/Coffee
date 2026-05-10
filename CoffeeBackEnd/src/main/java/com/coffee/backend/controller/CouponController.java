package com.coffee.backend.controller;

import com.coffee.backend.common.Result;
import com.coffee.backend.entity.Coupon;
import com.coffee.backend.service.CouponService;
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
    public Result<List<Coupon>> getList(@RequestParam(required = false) String status) {
        List<Coupon> coupons = couponService.getUserCoupons(status);
        return Result.success(coupons);
    }

    @GetMapping("/available")
    public Result<List<Coupon>> getAvailable(@RequestParam(required = false) BigDecimal amount) {
        if (amount == null) {
            amount = BigDecimal.ZERO;
        }
        List<Coupon> coupons = couponService.getAvailableCoupons(amount);
        return Result.success(coupons);
    }

    @PostMapping("/validate")
    public Result<Map<String, Object>> validate(
            @RequestParam Long couponId,
            @RequestParam BigDecimal amount) {
        boolean valid = couponService.validateCoupon(couponId, amount);
        Coupon coupon = couponService.getById(couponId);
        BigDecimal discount = couponService.calculateDiscount(coupon, amount);
        return Result.success(Map.of(
                "valid", valid,
                "coupon", coupon,
                "discountAmount", discount
        ));
    }
}
