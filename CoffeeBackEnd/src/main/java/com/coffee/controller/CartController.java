package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.dto.CartAddDTO;
import com.coffee.dto.CartDeleteDTO;
import com.coffee.dto.CartUpdateDTO;
import com.coffee.entity.Cart;
import com.coffee.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @PostMapping("/add")
    public Result<Void> addToCart(@RequestBody CartAddDTO dto) {
        cartService.addToCart(dto);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<List<Cart>> getCartList() {
        List<Cart> cartList = cartService.getCartList();
        return Result.success(cartList);
    }

    @PostMapping("/update")
    public Result<Void> updateCart(@RequestBody CartUpdateDTO dto) {
        cartService.updateCart(dto);
        return Result.success();
    }

    @PostMapping("/delete")
    public Result<Void> deleteCart(@RequestBody CartDeleteDTO dto) {
        cartService.deleteCart(dto);
        return Result.success();
    }

    @GetMapping("/calculate")
    public Result<Map<String, Object>> calculateCart() {
        Map<String, Object> result = cartService.calculateCart();
        return Result.success(result);
    }
}
