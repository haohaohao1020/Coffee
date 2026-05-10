package com.coffee.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coffee.backend.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {
}
