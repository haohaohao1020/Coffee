package com.coffee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.coffee.common.UserContext;
import com.coffee.dto.CartAddDTO;
import com.coffee.dto.CartDeleteDTO;
import com.coffee.dto.CartUpdateDTO;
import com.coffee.entity.Cart;
import com.coffee.entity.Goods;
import com.coffee.exception.BusinessException;
import com.coffee.mapper.CartMapper;
import com.coffee.mapper.GoodsMapper;
import com.coffee.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final GoodsMapper goodsMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToCart(CartAddDTO dto) {
        Long userId = UserContext.getUserId();
        Goods goods = goodsMapper.selectById(dto.getGoodsId());
        if (goods == null || goods.getStatus() == 0) {
            throw new BusinessException("商品不存在或已下架");
        }

        String specsKey = dto.getSpecs() != null ? dto.getSpecs() : "";
        Cart existCart = cartMapper.selectOne(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .eq(Cart::getGoodsId, dto.getGoodsId())
                .eq(Cart::getSpecsKey, specsKey)
        );

        if (existCart != null) {
            existCart.setQuantity(existCart.getQuantity() + dto.getQuantity());
            cartMapper.updateById(existCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setGoodsId(dto.getGoodsId());
            cart.setGoodsName(goods.getName());
            cart.setGoodsImage(goods.getImage());
            cart.setSpecs(dto.getSpecs());
            cart.setToppings(dto.getToppings());
            cart.setSpecsKey(specsKey);
            cart.setPrice(dto.getPrice());
            cart.setQuantity(dto.getQuantity());
            cartMapper.insert(cart);
        }
    }

    @Override
    public List<Cart> getCartList() {
        Long userId = UserContext.getUserId();
        return cartMapper.selectList(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
                .orderByDesc(Cart::getCreateTime)
        );
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCart(CartUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        Cart cart = cartMapper.selectById(dto.getCartId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }

        if (dto.getQuantity() <= 0) {
            cartMapper.deleteById(dto.getCartId());
        } else {
            cart.setQuantity(dto.getQuantity());
            cartMapper.updateById(cart);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCart(CartDeleteDTO dto) {
        Long userId = UserContext.getUserId();
        Cart cart = cartMapper.selectById(dto.getCartId());
        if (cart != null && cart.getUserId().equals(userId)) {
            cartMapper.deleteById(dto.getCartId());
        }
    }

    @Override
    public Map<String, Object> calculateCart() {
        Long userId = UserContext.getUserId();
        List<Cart> cartList = cartMapper.selectList(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
        );

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (Cart cart : cartList) {
            totalAmount = totalAmount.add(
                cart.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()))
            );
        }

        Map<String, Object> result = new HashMap<>();
        result.put("cartList", cartList);
        result.put("totalAmount", totalAmount);
        result.put("totalCount", cartList.stream().mapToInt(Cart::getQuantity).sum());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart() {
        Long userId = UserContext.getUserId();
        cartMapper.delete(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
        );
    }
}
