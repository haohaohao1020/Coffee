package com.coffee.dto;

import lombok.Data;

import java.util.List;

@Data
public class OrderCreateDTO {
    private String orderType;
    private String phone;
    private String remark;
    private Long couponId;
    private List<OrderItemDTO> items;
}
