package com.coffee.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coffee.backend.entity.Order;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
