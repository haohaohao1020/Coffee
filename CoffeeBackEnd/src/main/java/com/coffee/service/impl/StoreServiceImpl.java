package com.coffee.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.entity.Store;
import com.coffee.exception.BusinessException;
import com.coffee.mapper.StoreMapper;
import com.coffee.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StoreServiceImpl implements StoreService {

    private final StoreMapper storeMapper;

    @Override
    public Store getStoreInfo() {
        Store store = storeMapper.selectOne(
            new LambdaQueryWrapper<Store>()
                .last("LIMIT 1")
        );
        
        if (store == null) {
            store = new Store();
            store.setId(1L);
            store.setName("咖啡时光旗舰店");
            store.setLogo("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=elegant%20coffee%20shop%20logo%20minimalist%20design%20warm%20brown%20colors&image_size=square");
            store.setBusinessHours("08:00 - 22:00");
            store.setAddress("北京市朝阳区建国路88号万达广场1层");
            store.setPhone("400-888-8888");
            store.setAnnouncement("欢迎光临咖啡时光！本店新品上市，第二杯半价~ 到店扫码点单更优惠。");
        }
        return store;
    }
}
