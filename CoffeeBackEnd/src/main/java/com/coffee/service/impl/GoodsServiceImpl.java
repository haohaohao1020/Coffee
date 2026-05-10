package com.coffee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.dto.GoodsDetailDTO;
import com.coffee.entity.Goods;
import com.coffee.exception.BusinessException;
import com.coffee.mapper.GoodsMapper;
import com.coffee.service.GoodsService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class GoodsServiceImpl implements GoodsService {

    private final GoodsMapper goodsMapper;
    private final ObjectMapper objectMapper;

    @Override
    public List<GoodsDetailDTO> getHotGoods() {
        List<Goods> goodsList = goodsMapper.selectList(
            new LambdaQueryWrapper<Goods>()
                .eq(Goods::getIsHot, 1)
                .eq(Goods::getStatus, 1)
                .orderByDesc(Goods::getSales)
        );
        return convertToDTOList(goodsList);
    }

    @Override
    public List<GoodsDetailDTO> getNewGoods() {
        List<Goods> goodsList = goodsMapper.selectList(
            new LambdaQueryWrapper<Goods>()
                .eq(Goods::getIsNew, 1)
                .eq(Goods::getStatus, 1)
                .orderByDesc(Goods::getCreateTime)
        );
        return convertToDTOList(goodsList);
    }

    @Override
    public List<GoodsDetailDTO> getGoodsList(Long categoryId, String keyword, Integer page, Integer size) {
        Page<Goods> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);
        
        if (categoryId != null && categoryId == 1) {
            wrapper.eq(Goods::getIsHot, 1);
        } else if (categoryId != null && categoryId > 1) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Goods::getName, keyword);
        }
        
        wrapper.orderByDesc(Goods::getSales);
        Page<Goods> goodsPage = goodsMapper.selectPage(pageParam, wrapper);
        return convertToDTOList(goodsPage.getRecords());
    }

    @Override
    public GoodsDetailDTO getGoodsDetail(Long id) {
        Goods goods = goodsMapper.selectById(id);
        if (goods == null) {
            throw new BusinessException("商品不存在");
        }
        return convertToDTO(goods);
    }

    @Override
    public boolean checkStock(Long goodsId, Integer quantity) {
        Goods goods = goodsMapper.selectById(goodsId);
        if (goods == null) {
            return false;
        }
        return goods.getStock() >= quantity;
    }

    private List<GoodsDetailDTO> convertToDTOList(List<Goods> goodsList) {
        List<GoodsDetailDTO> dtoList = new ArrayList<>();
        for (Goods goods : goodsList) {
            dtoList.add(convertToDTO(goods));
        }
        return dtoList;
    }

    private GoodsDetailDTO convertToDTO(Goods goods) {
        GoodsDetailDTO dto = new GoodsDetailDTO();
        dto.setId(goods.getId());
        dto.setCategoryId(goods.getCategoryId());
        dto.setName(goods.getName());
        dto.setImage(goods.getImage());
        dto.setPrice(goods.getPrice());
        dto.setOriginalPrice(goods.getOriginalPrice());
        dto.setDescription(goods.getDescription());
        dto.setSales(goods.getSales());
        dto.setStock(goods.getStock());
        dto.setIsHot(goods.getIsHot());
        dto.setIsNew(goods.getIsNew());
        dto.setStatus(goods.getStatus());
        
        try {
            if (StringUtils.hasText(goods.getSpecs())) {
                Map<String, Object> specsMap = objectMapper.readValue(goods.getSpecs(), new TypeReference<Map<String, Object>>() {});
                dto.setSpecs(specsMap);
            } else {
                dto.setSpecs(new HashMap<>());
            }
        } catch (Exception e) {
            log.error("解析商品规格失败", e);
            dto.setSpecs(new HashMap<>());
        }
        
        try {
            if (StringUtils.hasText(goods.getToppings())) {
                List<Map<String, Object>> toppingsList = objectMapper.readValue(goods.getToppings(), new TypeReference<List<Map<String, Object>>>() {});
                dto.setToppings(toppingsList);
            } else {
                dto.setToppings(new ArrayList<>());
            }
        } catch (Exception e) {
            log.error("解析商品加料失败", e);
            dto.setToppings(new ArrayList<>());
        }
        
        return dto;
    }
}
