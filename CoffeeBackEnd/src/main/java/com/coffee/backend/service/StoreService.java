package com.coffee.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.backend.entity.Store;

public interface StoreService extends IService<Store> {
    Store getStoreInfo();
}
