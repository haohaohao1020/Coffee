package com.coffee.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("stock_record")
public class StockRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long materialId;
    private String type;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal beforeStock;
    private BigDecimal afterStock;
    private String supplier;
    private Long operatorId;
    private String operatorName;
    private String remark;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableLogic
    private Integer deleted;
    
    @TableField(exist = false)
    private String materialName;
    
    @TableField(exist = false)
    private String materialUnit;
}
