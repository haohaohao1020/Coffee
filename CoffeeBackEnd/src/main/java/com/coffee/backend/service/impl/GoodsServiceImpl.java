package com.coffee.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.backend.entity.Category;
import com.coffee.backend.entity.Goods;
import com.coffee.backend.entity.Topping;
import com.coffee.backend.mapper.CategoryMapper;
import com.coffee.backend.mapper.GoodsMapper;
import com.coffee.backend.mapper.ToppingMapper;
import com.coffee.backend.service.GoodsService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsServiceImpl extends ServiceImpl<GoodsMapper, Goods> implements GoodsService {

    private final CategoryMapper categoryMapper;
    private final ToppingMapper toppingMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<Category> getCategories() {
        return categoryMapper.selectList(
                new LambdaQueryWrapper<Category>()
                        .orderByAsc(Category::getSort)
        );
    }

    @Override
    public List<Goods> getGoodsList(Long categoryId, String keyword) {
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);

        if (categoryId != null) {
            if (categoryId == 1) {
                wrapper.eq(Goods::getIsHot, 1);
            } else {
                wrapper.eq(Goods::getCategoryId, categoryId);
            }
        }

        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Goods::getName, keyword);
        }

        wrapper.orderByDesc(Goods::getSales);

        List<Goods> list = this.list(wrapper);
        return list.stream().map(this::parseSpecs).collect(Collectors.toList());
    }

    @Override
    public Goods getGoodsDetail(Long id) {
        Goods goods = this.getById(id);
        if (goods == null) {
            return null;
        }
        goods = parseSpecs(goods);
        List<Topping> toppings = getToppings(id);
        goods.setToppings(toppings);
        return goods;
    }

    @Override
    public List<Goods> getHotGoods() {
        List<Goods> list = this.list(
                new LambdaQueryWrapper<Goods>()
                        .eq(Goods::getStatus, 1)
                        .eq(Goods::getIsHot, 1)
                        .orderByDesc(Goods::getSales)
        );
        return list.stream().map(this::parseSpecs).collect(Collectors.toList());
    }

    @Override
    public List<Goods> getNewGoods() {
        List<Goods> list = this.list(
                new LambdaQueryWrapper<Goods>()
                        .eq(Goods::getStatus, 1)
                        .eq(Goods::getIsNew, 1)
                        .orderByDesc(Goods::getSales)
        );
        return list.stream().map(this::parseSpecs).collect(Collectors.toList());
    }

    @Override
    public List<Topping> getToppings(Long goodsId) {
        return toppingMapper.selectList(
                new LambdaQueryWrapper<Topping>()
                        .eq(Topping::getGoodsId, goodsId)
                        .orderByAsc(Topping::getSort)
        );
    }

    @Override
    public boolean checkStock(Long goodsId, Integer quantity) {
        Goods goods = this.getById(goodsId);
        if (goods == null) {
            return false;
        }
        return goods.getStock() >= quantity && goods.getStatus() == 1;
    }

    private Goods parseSpecs(Goods goods) {
        if (goods.getSpecsJson() != null && !goods.getSpecsJson().isEmpty()) {
            try {
                Object specs = objectMapper.readValue(goods.getSpecsJson(), Object.class);
                goods.setSpecs(specs);
            } catch (JsonProcessingException e) {
                log.warn("解析商品规格JSON失败: {}", e.getMessage());
                goods.setSpecs(new java.util.HashMap<>());
            }
        } else {
            goods.setSpecs(new java.util.HashMap<>());
        }
        return goods;
    }
}
