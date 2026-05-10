package com.coffee.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderItemDTO {
    private Long cartId;
    private Long goodsId;
    private String specs;
    private String toppings;
    private BigDecimal price;
    private Integer quantity;
}
