package com.coffee.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartAddDTO {
    private Long goodsId;
    private String specs;
    private String toppings;
    private String specsKey;
    private BigDecimal price;
    private Integer quantity;
}
