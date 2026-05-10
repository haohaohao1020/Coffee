package com.coffee.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coffee.backend.entity.Topping;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ToppingMapper extends BaseMapper<Topping> {
}
