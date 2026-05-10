package com.coffee.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Data
public class GoodsDetailDTO {
    private Long id;
    private Long categoryId;
    private String name;
    private String image;
    private BigDecimal price;
    private BigDecimal originalPrice;
    private String description;
    private Integer sales;
    private Integer stock;
    private Integer isHot;
    private Integer isNew;
    private Integer status;
    private Map<String, Object> specs;
    private List<Map<String, Object>> toppings;
}
