package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.dto.GoodsDetailDTO;
import com.coffee.entity.Category;
import com.coffee.service.CategoryService;
import com.coffee.service.GoodsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/goods")
@RequiredArgsConstructor
public class GoodsController {

    private final GoodsService goodsService;
    private final CategoryService categoryService;

    @GetMapping("/categories")
    public Result<List<Category>> getCategories() {
        List<Category> categories = categoryService.getCategories();
        return Result.success(categories);
    }

    @GetMapping("/hot")
    public Result<List<GoodsDetailDTO>> getHotGoods() {
        List<GoodsDetailDTO> goods = goodsService.getHotGoods();
        return Result.success(goods);
    }

    @GetMapping("/new")
    public Result<List<GoodsDetailDTO>> getNewGoods() {
        List<GoodsDetailDTO> goods = goodsService.getNewGoods();
        return Result.success(goods);
    }

    @GetMapping("/list")
    public Result<List<GoodsDetailDTO>> getGoodsList(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        List<GoodsDetailDTO> goodsList = goodsService.getGoodsList(categoryId, keyword, page, size);
        return Result.success(goodsList);
    }

    @GetMapping("/detail/{id}")
    public Result<GoodsDetailDTO> getGoodsDetail(@PathVariable Long id) {
        GoodsDetailDTO goods = goodsService.getGoodsDetail(id);
        return Result.success(goods);
    }
}
