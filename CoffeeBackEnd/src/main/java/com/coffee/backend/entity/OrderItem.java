package com.coffee.backend.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("order_item")
public class OrderItem {
    private Long id;
    private Long orderId;
    private String orderNo;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private String specs;
    private String toppings;
    private BigDecimal price;
    private Integer quantity;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
