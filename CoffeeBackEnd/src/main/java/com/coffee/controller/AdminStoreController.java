package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.common.Result;
import com.coffee.entity.StoreConfig;
import com.coffee.mapper.StoreConfigMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/store")
@RequiredArgsConstructor
public class AdminStoreController {

    private final StoreConfigMapper storeConfigMapper;
    private final ObjectMapper objectMapper;

    @GetMapping("/config")
    public Result<Map<String, Object>> getConfig() {
        List<StoreConfig> configs = storeConfigMapper.selectList(null);
        
        Map<String, Object> result = new HashMap<>();
        for (StoreConfig config : configs) {
            try {
                Object value = config.getConfigValue();
                if (value instanceof String && (value.toString().startsWith("{") || value.toString().startsWith("["))) {
                    value = objectMapper.readValue(value.toString(), Object.class);
                }
                result.put(config.getConfigKey(), value);
            } catch (Exception e) {
                result.put(config.getConfigKey(), config.getConfigValue());
            }
        }
        
        return Result.success(result);
    }

    @PostMapping("/config/save")
    public Result<Void> saveConfig(@RequestBody Map<String, Object> configs) {
        configs.forEach((key, value) -> {
            StoreConfig config = storeConfigMapper.selectOne(
                new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, key)
            );
            
            String strValue;
            try {
                strValue = objectMapper.writeValueAsString(value);
            } catch (Exception e) {
                strValue = value != null ? value.toString() : "";
            }
            
            if (config == null) {
                config = new StoreConfig();
                config.setConfigKey(key);
                config.setConfigValue(strValue);
                storeConfigMapper.insert(config);
            } else {
                config.setConfigValue(strValue);
                storeConfigMapper.updateById(config);
            }
        });
        
        return Result.success();
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Map<String, Object> result = new HashMap<>();
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "store_info")
        );
        if (config != null && config.getConfigValue() != null) {
            try {
                result = objectMapper.readValue(config.getConfigValue(), Map.class);
            } catch (Exception e) {
            }
        }
        if (result.isEmpty()) {
            result.put("name", "Coffee Shop");
            result.put("logo", "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=coffee%20shop%20logo%20minimalist%20warm%20colors&image_size=square");
            result.put("address", "上海市浦东新区张江高科技园区");
            result.put("phone", "400-123-4567");
            result.put("longitude", "121.5800");
            result.put("latitude", "31.2200");
        }
        return Result.success(result);
    }

    @PostMapping("/info/save")
    public Result<Void> saveInfo(@RequestBody Map<String, Object> info) {
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "store_info")
        );
        
        String strValue;
        try {
            strValue = objectMapper.writeValueAsString(info);
        } catch (Exception e) {
            strValue = info.toString();
        }
        
        if (config == null) {
            config = new StoreConfig();
            config.setConfigKey("store_info");
            config.setConfigValue(strValue);
            storeConfigMapper.insert(config);
        } else {
            config.setConfigValue(strValue);
            storeConfigMapper.updateById(config);
        }
        return Result.success();
    }

    @GetMapping("/hours")
    public Result<Map<String, Object>> getHours() {
        Map<String, Object> result = new HashMap<>();
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "business_hours")
        );
        if (config != null && config.getConfigValue() != null) {
            try {
                result = objectMapper.readValue(config.getConfigValue(), Map.class);
            } catch (Exception e) {
            }
        }
        if (result.isEmpty()) {
            result.put("startTime", "08:00");
            result.put("endTime", "22:00");
            result.put("isOpen", true);
        }
        return Result.success(result);
    }

    @PostMapping("/hours/save")
    public Result<Void> saveHours(@RequestBody Map<String, Object> hours) {
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "business_hours")
        );
        
        String strValue;
        try {
            strValue = objectMapper.writeValueAsString(hours);
        } catch (Exception e) {
            strValue = hours.toString();
        }
        
        if (config == null) {
            config = new StoreConfig();
            config.setConfigKey("business_hours");
            config.setConfigValue(strValue);
            storeConfigMapper.insert(config);
        } else {
            config.setConfigValue(strValue);
            storeConfigMapper.updateById(config);
        }
        return Result.success();
    }

    @GetMapping("/fees")
    public Result<Map<String, Object>> getFees() {
        Map<String, Object> result = new HashMap<>();
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "fee_setting")
        );
        if (config != null && config.getConfigValue() != null) {
            try {
                result = objectMapper.readValue(config.getConfigValue(), Map.class);
            } catch (Exception e) {
            }
        }
        if (result.isEmpty()) {
            result.put("packingFee", 2.00);
            result.put("serviceFee", 0.00);
            result.put("deliveryFee", 5.00);
            result.put("minOrderAmount", 0.00);
            result.put("freeDeliveryAmount", 50.00);
        }
        return Result.success(result);
    }

    @PostMapping("/fees/save")
    public Result<Void> saveFees(@RequestBody Map<String, Object> fees) {
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "fee_setting")
        );
        
        String strValue;
        try {
            strValue = objectMapper.writeValueAsString(fees);
        } catch (Exception e) {
            strValue = fees.toString();
        }
        
        if (config == null) {
            config = new StoreConfig();
            config.setConfigKey("fee_setting");
            config.setConfigValue(strValue);
            storeConfigMapper.insert(config);
        } else {
            config.setConfigValue(strValue);
            storeConfigMapper.updateById(config);
        }
        return Result.success();
    }

    @GetMapping("/announcement")
    public Result<Map<String, Object>> getAnnouncement() {
        Map<String, Object> result = new HashMap<>();
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "store_info")
        );
        if (config != null && config.getConfigValue() != null) {
            try {
                Map<String, Object> storeInfo = objectMapper.readValue(config.getConfigValue(), Map.class);
                if (storeInfo.containsKey("announcement")) {
                    result.put("content", storeInfo.get("announcement"));
                    result.put("status", 1);
                }
            } catch (Exception e) {
            }
        }
        if (result.isEmpty()) {
            result.put("content", "欢迎光临Coffee Shop！");
            result.put("status", 1);
        }
        return Result.success(result);
    }

    @PostMapping("/announcement/save")
    public Result<Void> saveAnnouncement(@RequestBody Map<String, Object> announcement) {
        Object content = announcement.get("content");
        if (content == null) {
            return Result.error("公告内容不能为空");
        }
        
        StoreConfig config = storeConfigMapper.selectOne(
            new LambdaQueryWrapper<StoreConfig>().eq(StoreConfig::getConfigKey, "store_info")
        );
        
        Map<String, Object> storeInfo = new HashMap<>();
        if (config != null && config.getConfigValue() != null) {
            try {
                storeInfo = objectMapper.readValue(config.getConfigValue(), Map.class);
            } catch (Exception e) {
            }
        }
        
        storeInfo.put("announcement", content);
        
        String strValue;
        try {
            strValue = objectMapper.writeValueAsString(storeInfo);
        } catch (Exception e) {
            strValue = storeInfo.toString();
        }
        
        if (config == null) {
            config = new StoreConfig();
            config.setConfigKey("store_info");
            config.setConfigValue(strValue);
            storeConfigMapper.insert(config);
        } else {
            config.setConfigValue(strValue);
            storeConfigMapper.updateById(config);
        }
        return Result.success();
    }
}
