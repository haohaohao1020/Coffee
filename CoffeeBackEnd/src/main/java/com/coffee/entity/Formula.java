package com.coffee.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("formula")
public class Formula {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long goodsId;
    private String ingredients;
    private BigDecimal totalCost;
    private String remark;
    private Integer status;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(exist = false)
    private String goodsName;
    
    @TableField(exist = false)
    private String goodsImage;
    
    @TableField(exist = false)
    private BigDecimal goodsPrice;
    
    @TableField(exist = false)
    private BigDecimal marginRate;
}
