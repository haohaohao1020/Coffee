package com.coffee.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class CreateOrderDTO {
    @NotBlank(message = "订单类型不能为空")
    private String orderType;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    @NotEmpty(message = "商品列表不能为空")
    private List<OrderItemDTO> items;

    private Long couponId;
    private String remark;

    @Data
    public static class OrderItemDTO {
        private Long goodsId;
        private String specs;
        private String toppings;
        private BigDecimal price;
        private Integer quantity;
    }
}
