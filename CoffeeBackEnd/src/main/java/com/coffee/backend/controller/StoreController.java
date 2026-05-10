package com.coffee.backend.controller;

import com.coffee.backend.common.Result;
import com.coffee.backend.entity.Store;
import com.coffee.backend.service.StoreService;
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
