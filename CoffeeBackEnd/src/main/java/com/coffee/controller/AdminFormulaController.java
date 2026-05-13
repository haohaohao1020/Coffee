package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.common.Result;
import com.coffee.entity.Formula;
import com.coffee.entity.Goods;
import com.coffee.mapper.FormulaMapper;
import com.coffee.mapper.GoodsMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/formula")
@RequiredArgsConstructor
public class AdminFormulaController {

    private final FormulaMapper formulaMapper;
    private final GoodsMapper goodsMapper;
    private final ObjectMapper objectMapper;

    @GetMapping("/list")
    public Result<List<Map<String, Object>>> getFormulaList(
            @RequestParam(required = false) Long goodsId) {
        LambdaQueryWrapper<Formula> wrapper = new LambdaQueryWrapper<>();
        if (goodsId != null) {
            wrapper.eq(Formula::getGoodsId, goodsId);
        }
        wrapper.orderByAsc(Formula::getGoodsId, Formula::getId);
        
        List<Formula> formulas = formulaMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Formula formula : formulas) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", formula.getId());
            map.put("goodsId", formula.getGoodsId());
            map.put("ingredients", formula.getIngredients());
            map.put("totalCost", formula.getTotalCost());
            map.put("remark", formula.getRemark());
            map.put("status", formula.getStatus());
            map.put("createTime", formula.getCreateTime());
            map.put("updateTime", formula.getUpdateTime());
            
            Goods goods = goodsMapper.selectById(formula.getGoodsId());
            if (goods != null) {
                map.put("goodsName", goods.getName());
                map.put("goodsImage", goods.getImage());
                map.put("goodsPrice", goods.getPrice());
                if (goods.getPrice() != null && formula.getTotalCost() != null 
                    && formula.getTotalCost().compareTo(java.math.BigDecimal.ZERO) > 0) {
                    java.math.BigDecimal margin = goods.getPrice().subtract(formula.getTotalCost());
                    map.put("marginRate", margin.divide(goods.getPrice(), 4, java.math.RoundingMode.HALF_UP));
                }
            }
            
            try {
                List<Map<String, Object>> ingredientList = objectMapper.readValue(
                    formula.getIngredients() != null ? formula.getIngredients() : "[]",
                    new TypeReference<List<Map<String, Object>>>() {}
                );
                map.put("ingredientList", ingredientList);
            } catch (Exception e) {
                map.put("ingredientList", new ArrayList<>());
            }
            
            result.add(map);
        }
        
        return Result.success(result);
    }

    @GetMapping("/byGoods/{goodsId}")
    public Result<Formula> getFormulaByGoods(@PathVariable Long goodsId) {
        Formula formula = formulaMapper.selectOne(
            new LambdaQueryWrapper<Formula>()
                .eq(Formula::getGoodsId, goodsId)
                .last("LIMIT 1")
        );
        return Result.success(formula);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getFormulaDetail(@PathVariable Long id) {
        Formula formula = formulaMapper.selectById(id);
        if (formula == null) {
            return Result.error("配方不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", formula.getId());
        result.put("goodsId", formula.getGoodsId());
        result.put("ingredients", formula.getIngredients());
        result.put("totalCost", formula.getTotalCost());
        result.put("remark", formula.getRemark());
        result.put("status", formula.getStatus());
        result.put("createTime", formula.getCreateTime());
        result.put("updateTime", formula.getUpdateTime());
        
        Goods goods = goodsMapper.selectById(formula.getGoodsId());
        if (goods != null) {
            result.put("goodsName", goods.getName());
            result.put("goodsImage", goods.getImage());
            result.put("goodsPrice", goods.getPrice());
            if (goods.getPrice() != null && formula.getTotalCost() != null 
                && formula.getTotalCost().compareTo(java.math.BigDecimal.ZERO) > 0) {
                java.math.BigDecimal margin = goods.getPrice().subtract(formula.getTotalCost());
                result.put("marginRate", margin.divide(goods.getPrice(), 4, java.math.RoundingMode.HALF_UP));
            }
        }
        
        try {
            List<Map<String, Object>> ingredientList = objectMapper.readValue(
                formula.getIngredients() != null ? formula.getIngredients() : "[]",
                new TypeReference<List<Map<String, Object>>>() {}
            );
            result.put("ingredientList", ingredientList);
        } catch (Exception e) {
            result.put("ingredientList", new ArrayList<>());
        }
        
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<Void> addFormula(@RequestBody Formula formula) {
        formula.setCreateTime(LocalDateTime.now());
        formula.setUpdateTime(LocalDateTime.now());
        if (formula.getStatus() == null) {
            formula.setStatus(1);
        }
        formulaMapper.insert(formula);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateFormula(@RequestBody Formula formula) {
        formula.setUpdateTime(LocalDateTime.now());
        formulaMapper.updateById(formula);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    public Result<Void> deleteFormula(@PathVariable Long id) {
        formulaMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/save")
    public Result<Void> saveFormula(@RequestBody Map<String, Object> params) {
        Long goodsId = Long.valueOf(params.get("goodsId").toString());
        String ingredients = params.get("ingredients") != null ? params.get("ingredients").toString() : "[]";
        java.math.BigDecimal totalCost = params.get("totalCost") != null 
            ? new java.math.BigDecimal(params.get("totalCost").toString()) 
            : java.math.BigDecimal.ZERO;
        String remark = params.get("remark") != null ? params.get("remark").toString() : null;
        
        Formula existing = formulaMapper.selectOne(
            new LambdaQueryWrapper<Formula>()
                .eq(Formula::getGoodsId, goodsId)
                .last("LIMIT 1")
        );
        
        if (existing != null) {
            existing.setIngredients(ingredients);
            existing.setTotalCost(totalCost);
            existing.setRemark(remark);
            existing.setUpdateTime(LocalDateTime.now());
            formulaMapper.updateById(existing);
        } else {
            Formula formula = new Formula();
            formula.setGoodsId(goodsId);
            formula.setIngredients(ingredients);
            formula.setTotalCost(totalCost);
            formula.setRemark(remark);
            formula.setStatus(1);
            formula.setCreateTime(LocalDateTime.now());
            formula.setUpdateTime(LocalDateTime.now());
            formulaMapper.insert(formula);
        }
        
        return Result.success();
    }
}
