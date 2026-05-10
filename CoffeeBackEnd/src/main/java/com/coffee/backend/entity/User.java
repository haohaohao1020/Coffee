package com.coffee.backend.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    private Long id;
    private String phone;
    private String nickname;
    private String avatar;
    private String memberLevel;
    private String memberLevelIcon;
    private Integer points;
    private BigDecimal totalSpent;
    private LocalDate joinDate;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    @TableLogic
    private Integer deleted;
}
