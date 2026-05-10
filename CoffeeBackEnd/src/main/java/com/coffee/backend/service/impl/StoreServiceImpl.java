package com.coffee.backend.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.backend.entity.Store;
import com.coffee.backend.mapper.StoreMapper;
import com.coffee.backend.service.StoreService;
import org.springframework.stereotype.Service;

@Service
public class StoreServiceImpl extends ServiceImpl<StoreMapper, Store> implements StoreService {

    @Override
    public Store getStoreInfo() {
        return this.list().stream().findFirst().orElse(null);
    }
}
