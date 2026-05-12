package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.common.EmployeeContext;
import com.coffee.common.Result;
import com.coffee.entity.Employee;
import com.coffee.entity.Material;
import com.coffee.entity.StockRecord;
import com.coffee.mapper.EmployeeMapper;
import com.coffee.mapper.MaterialMapper;
import com.coffee.mapper.StockRecordMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/admin/stock")
@RequiredArgsConstructor
public class AdminStockController {

    private final MaterialMapper materialMapper;
    private final StockRecordMapper stockRecordMapper;
    private final EmployeeMapper employeeMapper;

    @GetMapping("/category/list")
    public Result<List<String>> getCategories() {
        List<String> categories = java.util.Arrays.asList("咖啡豆", "乳制品", "糖浆", "茶叶", "水果", "包装材料", "其他");
        return Result.success(categories);
    }

    @GetMapping("/list")
    public Result<Page<Material>> getMaterialList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        Page<Material> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Material::getCategory, category);
        }
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Material::getName, keyword);
        }
        wrapper.orderByAsc(Material::getId);
        
        Page<Material> result = materialMapper.selectPage(pageParam, wrapper);
        return Result.success(result);
    }

    @GetMapping("/warning")
    public Result<List<Material>> getWarningList() {
        List<Material> list = materialMapper.selectList(
            new LambdaQueryWrapper<Material>()
                .apply("current_stock <= min_stock")
                .orderByAsc(Material::getCurrentStock)
        );
        return Result.success(list);
    }

    @GetMapping("/detail/{id}")
    public Result<Material> getDetail(@PathVariable Long id) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            return Result.error("原料不存在");
        }
        return Result.success(material);
    }

    @PostMapping("/add")
    public Result<Void> addMaterial(@RequestBody Material material) {
        material.setCreateTime(LocalDateTime.now());
        material.setUpdateTime(LocalDateTime.now());
        if (material.getCurrentStock() == null) {
            material.setCurrentStock(BigDecimal.ZERO);
        }
        if (material.getMinStock() == null) {
            material.setMinStock(BigDecimal.ZERO);
        }
        if (material.getStatus() == null) {
            material.setStatus(1);
        }
        materialMapper.insert(material);
        return Result.success();
    }

    @PostMapping("/update")
    public Result<Void> updateMaterial(@RequestBody Material material) {
        material.setUpdateTime(LocalDateTime.now());
        materialMapper.updateById(material);
        return Result.success();
    }

    @PostMapping("/delete/{id}")
    public Result<Void> deleteMaterial(@PathVariable Long id) {
        materialMapper.deleteById(id);
        return Result.success();
    }

    @PostMapping("/in")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> stockIn(@RequestParam Long materialId,
                                 @RequestParam BigDecimal quantity,
                                 @RequestParam(required = false) BigDecimal unitPrice,
                                 @RequestParam(required = false) String remark) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            return Result.error("原料不存在");
        }
        
        BigDecimal beforeStock = material.getCurrentStock();
        material.setCurrentStock(beforeStock.add(quantity));
        material.setUpdateTime(LocalDateTime.now());
        material.setLastInboundTime(LocalDateTime.now());
        materialMapper.updateById(material);
        
        Long operatorId = EmployeeContext.getCurrentId();
        String operatorName = "系统";
        if (operatorId != null) {
            Employee emp = employeeMapper.selectById(operatorId);
            if (emp != null) {
                operatorName = emp.getRealName();
            }
        }
        
        StockRecord record = new StockRecord();
        record.setMaterialId(materialId);
        record.setType("in");
        record.setQuantity(quantity);
        record.setPrice(unitPrice != null ? unitPrice : material.getPrice());
        record.setBeforeStock(beforeStock);
        record.setAfterStock(material.getCurrentStock());
        record.setSupplier(material.getSupplier());
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        stockRecordMapper.insert(record);
        
        return Result.success();
    }

    @PostMapping("/out")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> stockOut(@RequestParam Long materialId,
                                  @RequestParam BigDecimal quantity,
                                  @RequestParam(required = false) String remark) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            return Result.error("原料不存在");
        }
        if (material.getCurrentStock().compareTo(quantity) < 0) {
            return Result.error("库存不足");
        }
        
        BigDecimal beforeStock = material.getCurrentStock();
        material.setCurrentStock(beforeStock.subtract(quantity));
        material.setUpdateTime(LocalDateTime.now());
        materialMapper.updateById(material);
        
        Long operatorId = EmployeeContext.getCurrentId();
        String operatorName = "系统";
        if (operatorId != null) {
            Employee emp = employeeMapper.selectById(operatorId);
            if (emp != null) {
                operatorName = emp.getRealName();
            }
        }
        
        StockRecord record = new StockRecord();
        record.setMaterialId(materialId);
        record.setType("out");
        record.setQuantity(quantity);
        record.setPrice(material.getPrice());
        record.setBeforeStock(beforeStock);
        record.setAfterStock(material.getCurrentStock());
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setRemark(remark);
        record.setCreateTime(LocalDateTime.now());
        stockRecordMapper.insert(record);
        
        return Result.success();
    }

    @PostMapping("/loss")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> stockLoss(@RequestParam Long materialId,
                                   @RequestParam BigDecimal quantity,
                                   @RequestParam String reason,
                                   @RequestParam(required = false) String remark) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            return Result.error("原料不存在");
        }
        
        BigDecimal beforeStock = material.getCurrentStock();
        BigDecimal newStock = beforeStock.subtract(quantity);
        if (newStock.compareTo(BigDecimal.ZERO) < 0) {
            newStock = BigDecimal.ZERO;
        }
        material.setCurrentStock(newStock);
        material.setUpdateTime(LocalDateTime.now());
        materialMapper.updateById(material);
        
        Long operatorId = EmployeeContext.getCurrentId();
        String operatorName = "系统";
        if (operatorId != null) {
            Employee emp = employeeMapper.selectById(operatorId);
            if (emp != null) {
                operatorName = emp.getRealName();
            }
        }
        
        StockRecord record = new StockRecord();
        record.setMaterialId(materialId);
        record.setType("loss");
        record.setQuantity(quantity);
        record.setPrice(material.getPrice());
        record.setBeforeStock(beforeStock);
        record.setAfterStock(newStock);
        record.setOperatorId(operatorId);
        record.setOperatorName(operatorName);
        record.setRemark(reason + (remark != null && !remark.isEmpty() ? ": " + remark : ""));
        record.setCreateTime(LocalDateTime.now());
        stockRecordMapper.insert(record);
        
        return Result.success();
    }

    @PostMapping("/check")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> stockCheck(@RequestParam Long materialId,
                                    @RequestParam BigDecimal actualStock,
                                    @RequestParam(required = false) String remark) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            return Result.error("原料不存在");
        }
        
        BigDecimal beforeStock = material.getCurrentStock();
        material.setCurrentStock(actualStock);
        material.setUpdateTime(LocalDateTime.now());
        materialMapper.updateById(material);
        
        BigDecimal diff = actualStock.subtract(beforeStock);
        if (diff.compareTo(BigDecimal.ZERO) != 0) {
            Long operatorId = EmployeeContext.getCurrentId();
            String operatorName = "系统";
            if (operatorId != null) {
                Employee emp = employeeMapper.selectById(operatorId);
                if (emp != null) {
                    operatorName = emp.getRealName();
                }
            }
            
            StockRecord record = new StockRecord();
            record.setMaterialId(materialId);
            record.setType("check");
            record.setQuantity(diff.abs());
            record.setPrice(material.getPrice());
            record.setBeforeStock(beforeStock);
            record.setAfterStock(actualStock);
            record.setOperatorId(operatorId);
            record.setOperatorName(operatorName);
            record.setRemark("盘点调整" + (remark != null && !remark.isEmpty() ? ": " + remark : ""));
            record.setCreateTime(LocalDateTime.now());
            stockRecordMapper.insert(record);
        }
        
        return Result.success();
    }

    @GetMapping("/records")
    public Result<Page<StockRecord>> getRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long materialId,
            @RequestParam(required = false) String type) {
        Page<StockRecord> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<StockRecord> wrapper = new LambdaQueryWrapper<>();
        
        if (materialId != null) {
            wrapper.eq(StockRecord::getMaterialId, materialId);
        }
        if (type != null && !type.isEmpty()) {
            wrapper.eq(StockRecord::getType, type);
        }
        wrapper.orderByDesc(StockRecord::getCreateTime);
        
        Page<StockRecord> result = stockRecordMapper.selectPage(pageParam, wrapper);
        
        for (StockRecord record : result.getRecords()) {
            Material material = materialMapper.selectById(record.getMaterialId());
            if (material != null) {
                record.setMaterialName(material.getName());
                record.setMaterialUnit(material.getUnit());
            }
        }
        
        return Result.success(result);
    }

    @PostMapping("/warning/setting")
    public Result<Void> setWarning(@RequestParam Long materialId, @RequestParam BigDecimal minStock) {
        Material material = materialMapper.selectById(materialId);
        if (material == null) {
            return Result.error("原料不存在");
        }
        
        material.setMinStock(minStock);
        material.setUpdateTime(LocalDateTime.now());
        materialMapper.updateById(material);
        return Result.success();
    }
}
