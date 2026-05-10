package com.coffee.service;

import com.coffee.dto.CartAddDTO;
import com.coffee.dto.CartDeleteDTO;
import com.coffee.dto.CartUpdateDTO;
import com.coffee.entity.Cart;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public interface CartService {
    void addToCart(CartAddDTO dto);
    List<Cart> getCartList();
    void updateCart(CartUpdateDTO dto);
    void deleteCart(CartDeleteDTO dto);
    Map<String, Object> calculateCart();
    void clearCart();
}
