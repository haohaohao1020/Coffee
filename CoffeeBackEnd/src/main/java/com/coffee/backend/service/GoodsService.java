package com.coffee.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.backend.entity.Category;
import com.coffee.backend.entity.Goods;
import com.coffee.backend.entity.Topping;

import java.util.List;

public interface GoodsService extends IService<Goods> {
    List<Category> getCategories();
    List<Goods> getGoodsList(Long categoryId, String keyword);
    Goods getGoodsDetail(Long id);
    List<Goods> getHotGoods();
    List<Goods> getNewGoods();
    List<Topping> getToppings(Long goodsId);
    boolean checkStock(Long goodsId, Integer quantity);
}
