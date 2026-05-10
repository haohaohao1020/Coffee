package com.coffee.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class PayOrderDTO {
    @NotBlank(message = "订单ID不能为空")
    private String id;

    @NotBlank(message = "支付方式不能为空")
    private String method;
}
