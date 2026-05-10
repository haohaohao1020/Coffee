package com.coffee.service;

import com.coffee.dto.GoodsDetailDTO;

import java.util.List;

public interface GoodsService {
    List<GoodsDetailDTO> getHotGoods();
    List<GoodsDetailDTO> getNewGoods();
    List<GoodsDetailDTO> getGoodsList(Long categoryId, String keyword, Integer page, Integer size);
    GoodsDetailDTO getGoodsDetail(Long id);
    boolean checkStock(Long goodsId, Integer quantity);
}
