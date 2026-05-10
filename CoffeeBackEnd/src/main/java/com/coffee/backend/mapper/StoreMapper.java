package com.coffee.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.coffee.backend.entity.Store;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StoreMapper extends BaseMapper<Store> {
}
