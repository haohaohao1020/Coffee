package com.coffee.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CancelOrderDTO {
    @NotBlank(message = "订单ID不能为空")
    private String id;
}
