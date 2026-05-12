package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.common.Result;
import com.coffee.entity.Category;
import com.coffee.entity.Goods;
import com.coffee.mapper.CategoryMapper;
import com.coffee.mapper.GoodsMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/admin/goods")
@RequiredArgsConstructor
public class AdminGoodsController {

    private final GoodsMapper goodsMapper;
    private final CategoryMapper categoryMapper;
    private final ObjectMapper objectMapper;

    @GetMapping("/category/list")
    public Result<List<Category>> getCategoryList() {
        List<Category> list = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)
        );
        return Result.success(list);
    }

    @PostMapping("/category/add")
    public Result<Void> addCategory(@RequestBody Category category) {
        category.setCreateTime(LocalDateTime.now());
        categoryMapper.insert(category);
        return Result.success();
    }

    @PostMapping("/category/update")
    public Result<Void> updateCategory(@RequestBody Category category) {
        category.setUpdateTime(LocalDateTime.now());
        categoryMapper.updateById(category);
        return Result.success();
    }

    @PostMapping("/category/delete/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<Page<Goods>> getGoodsList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        Page<Goods> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        
        if (categoryId != null) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        if (status != null) {
            wrapper.eq(Goods::getStatus, status);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Goods::getName, keyword);
        }
        wrapper.orderByDesc(Goods::getCreateTime);
        
        Page<Goods> result = goodsMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<Goods> getGoodsDetail(@PathVariable Long id) {
        Goods goods = goodsMapper.selectById(id);
        return Result.success(goods);
    }

    @PostMapping("/add")
    public Result<Void> addGoods(@RequestBody Goods goods) {
        goods.setCreateTime(LocalDateTime.now());
        goods.setUpdateTime(LocalDateTime.now());
        if (goods.getStatus() == null) goods.setStatus(0);
        if (goods.getStock() == null) goods.setStock(100);
        if (goods.getSales() == null) goods.setSales(0);
        goodsMapper.insert(goods);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateGoods(@RequestBody Goods goods) {
        goods.setUpdateTime(LocalDateTime.now());
        goodsMapper.updateById(goods);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    public Result<Void> deleteGoods(@PathVariable Long id) {
        goodsMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/toggle/{id}")
    public Result<Void> toggleGoods(@PathVariable Long id, @RequestParam Integer status) {
        Goods goods = goodsMapper.selectById(id);
        goods.setStatus(status);
        goods.setUpdateTime(LocalDateTime.now());
        goodsMapper.updateById(goods);
        return Result.success();
    }

    @GetMapping("/spec/list")
    public Result<List<Map<String, Object>>> getSpecList(@RequestParam Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        if (goods != null && goods.getSpecs() != null) {
            try {
                result = objectMapper.readValue(goods.getSpecs(), 
                    new TypeReference<List<Map<String, Object>>>() {});
            } catch (Exception e) {
                result = new ArrayList<>();
            }
        }
        
        if (result.isEmpty()) {
            result = new ArrayList<>();
            Map<String, Object> cupSize = new HashMap<>();
            cupSize.put("id", 1);
            cupSize.put("name", "杯型");
            cupSize.put("options", Arrays.asList(
                createOption("中杯", 0),
                createOption("大杯", 3),
                createOption("超大杯", 5)
            ));
            result.add(cupSize);
            
            Map<String, Object> ice = new HashMap<>();
            ice.put("id", 2);
            ice.put("name", "冰量");
            ice.put("options", Arrays.asList(
                createOption("正常冰", 0),
                createOption("少冰", 0),
                createOption("去冰", 0),
                createOption("热", 0)
            ));
            result.add(ice);
            
            Map<String, Object> sweet = new HashMap<>();
            sweet.put("id", 3);
            sweet.put("name", "甜度");
            sweet.put("options", Arrays.asList(
                createOption("正常糖", 0),
                createOption("少糖", 0),
                createOption("半糖", 0),
                createOption("无糖", 0)
            ));
            result.add(sweet);
        }
        
        return Result.success(result);
    }

    @PostMapping("/spec/save")
    public Result<Void> saveSpec(@RequestParam Long goodsId, @RequestBody List<Map<String, Object>> specs) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        
        try {
            String json = objectMapper.writeValueAsString(specs);
            goods.setSpecs(json);
            goods.setUpdateTime(LocalDateTime.now());
            goodsMapper.updateById(goods);
        } catch (Exception e) {
            return Result.error("保存失败");
        }
        
        return Result.success();
    }

    @GetMapping("/topping/list")
    public Result<List<Map<String, Object>>> getToppingList(@RequestParam Long goodsId) {
        Goods goods = goodsMapper.selectById(goodsId);
        List<Map<String, Object>> result = new ArrayList<>();
        
        if (goods != null && goods.getToppings() != null) {
            try {
                result = objectMapper.readValue(goods.getToppings(), 
                    new TypeReference<List<Map<String, Object>>>() {});
            } catch (Exception e) {
                result = new ArrayList<>();
            }
        }
        
        if (result.isEmpty()) {
            result = Arrays.asList(
                createTopping(1, "奶盖", 5),
                createTopping(2, "珍珠", 3),
                createTopping(3, "椰果", 3),
                createTopping(4, "布丁", 4),
                createTopping(5, "燕麦", 3),
                createTopping(6, "浓缩咖啡", 5)
            );
        }
        
        return Result.success(result);
    }

    @PostMapping("/topping/save")
    public Result<Void> saveTopping(@RequestParam Long goodsId, @RequestBody List<Map<String, Object>> toppings) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return Result.error("商品不存在");
        }
        
        try {
            String json = objectMapper.writeValueAsString(toppings);
            goods.setToppings(json);
            goods.setUpdateTime(LocalDateTime.now());
            goodsMapper.updateById(goods);
        } catch (Exception e) {
            return Result.error("保存失败");
        }
        
        return Result.success();
    }

    private Map<String, Object> createOption(String name, Integer price) {
        Map<String, Object> opt = new HashMap<>();
        opt.put("name", name);
        opt.put("price", price);
        return opt;
    }

    private Map<String, Object> createTopping(Integer id, String name, Integer price) {
        Map<String, Object> topping = new HashMap<>();
        topping.put("id", id);
        topping.put("name", name);
        topping.put("price", price);
        topping.put("status", 1);
        return topping;
    }
}
