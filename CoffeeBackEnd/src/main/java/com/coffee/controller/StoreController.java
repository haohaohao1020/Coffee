package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.entity.Store;
import com.coffee.service.StoreService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/store")
@RequiredArgsConstructor
public class StoreController {

    private final StoreService storeService;

    @GetMapping("/info")
    public Result<Store> getStoreInfo() {
        Store store = storeService.getStoreInfo();
        return Result.success(store);
    }
}
