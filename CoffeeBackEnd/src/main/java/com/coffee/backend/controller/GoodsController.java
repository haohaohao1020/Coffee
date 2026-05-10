package com.coffee.backend.controller;

import com.coffee.backend.common.Result;
import com.coffee.backend.entity.Category;
import com.coffee.backend.entity.Goods;
import com.coffee.backend.entity.Topping;
import com.coffee.backend.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;

    @GetMapping("/categories")
    public Result<List<Category>> getCategories() {
        List<Category> categories = goodsService.getCategories();
        return Result.success(categories);
    }

    @GetMapping("/list")
    public Result<List<Goods>> getList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        List<Goods> goods = goodsService.getGoodsList(categoryId, keyword);
        return Result.success(goods);
    }

    @GetMapping("/detail/{id}")
    public Result<Goods> getDetail(@PathVariable Long id) {
        Goods goods = goodsService.getGoodsDetail(id);
        return Result.success(goods);
    }

    @GetMapping("/hot")
    public Result<List<Goods>> getHot() {
        List<Goods> goods = goodsService.getHotGoods();
        return Result.success(goods);
    }

    @GetMapping("/new")
    public Result<List<Goods>> getNew() {
        List<Goods> goods = goodsService.getNewGoods();
        return Result.success(goods);
    }

    @GetMapping("/toppings/{goodsId}")
    public Result<List<Topping>> getToppings(@PathVariable Long goodsId) {
        List<Topping> toppings = goodsService.getToppings(goodsId);
        return Result.success(toppings);
    }

    @GetMapping("/checkStock")
    public Result<Map<String, Object>> checkStock(
            @RequestParam Long goodsId,
            @RequestParam Integer quantity) {
        boolean available = goodsService.checkStock(goodsId, quantity);
        return Result.success(Map.of("available", available));
    }
}
