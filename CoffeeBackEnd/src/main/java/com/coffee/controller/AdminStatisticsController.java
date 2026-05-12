package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.common.Result;
import com.coffee.entity.*;
import com.coffee.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/admin/statistics")
@RequiredArgsConstructor
public class AdminStatisticsController {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;
    private final StockRecordMapper stockRecordMapper;
    private final MaterialMapper materialMapper;

    @GetMapping("/sales")
    public Result<Map<String, Object>> getSalesStats(
            @RequestParam(defaultValue = "day") String period) {
        LocalDate today = LocalDate.now();
        LocalDateTime start, end;
        
        switch (period) {
            case "week":
                start = LocalDateTime.of(today.minusDays(6), LocalTime.MIN);
                end = LocalDateTime.of(today, LocalTime.MAX);
                break;
            case "month":
                start = LocalDateTime.of(today.withDayOfMonth(1), LocalTime.MIN);
                end = LocalDateTime.of(today, LocalTime.MAX);
                break;
            default:
                start = LocalDateTime.of(today, LocalTime.MIN);
                end = LocalDateTime.of(today, LocalTime.MAX);
        }
        
        List<String> paidStatuses = Arrays.asList("making", "completed");
        List<Order> orders = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, start)
                .le(Order::getCreateTime, end)
                .in(Order::getStatus, paidStatuses)
        );
        
        BigDecimal totalRevenue = orders.stream()
            .map(Order::getTotalAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        long totalOrders = orders.size();
        BigDecimal avgOrderValue = totalOrders > 0 
            ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, RoundingMode.HALF_UP)
            : BigDecimal.ZERO;
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalRevenue", totalRevenue);
        result.put("totalOrders", totalOrders);
        result.put("avgOrderValue", avgOrderValue);
        result.put("period", period);
        
        return Result.success(result);
    }

    @GetMapping("/goodsRank")
    public Result<List<Map<String, Object>>> getGoodsRank(
            @RequestParam(defaultValue = "10") Integer limit,
            @RequestParam(required = false) String period) {
        LocalDate today = LocalDate.now();
        LocalDateTime start = LocalDateTime.of(today.minusDays(30), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(today, LocalTime.MAX);
        
        if ("week".equals(period)) {
            start = LocalDateTime.of(today.minusDays(7), LocalTime.MIN);
        } else if ("month".equals(period)) {
            start = LocalDateTime.of(today.withDayOfMonth(1), LocalTime.MIN);
        }
        
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>()
                .ge(OrderItem::getCreateTime, start)
                .le(OrderItem::getCreateTime, end)
        );
        
        Map<Long, Integer> quantityMap = new HashMap<>();
        Map<Long, BigDecimal> amountMap = new HashMap<>();
        Map<Long, String> nameMap = new HashMap<>();
        Map<Long, String> imageMap = new HashMap<>();

        for (OrderItem item : items) {
            quantityMap.merge(item.getGoodsId(), item.getQuantity(), Integer::sum);
            if (item.getPrice() != null) {
                amountMap.merge(item.getGoodsId(), 
                    item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())), BigDecimal::add);
            }
            if (!nameMap.containsKey(item.getGoodsId())) {
                nameMap.put(item.getGoodsId(), item.getGoodsName());
                imageMap.put(item.getGoodsId(), item.getGoodsImage());
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        quantityMap.entrySet().stream()
            .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
            .limit(limit)
            .forEach(e -> {
                Map<String, Object> map = new HashMap<>();
                map.put("goodsId", e.getKey());
                map.put("goodsName", nameMap.get(e.getKey()));
                map.put("goodsImage", imageMap.get(e.getKey()));
                map.put("quantity", e.getValue());
                map.put("amount", amountMap.getOrDefault(e.getKey(), BigDecimal.ZERO));
                result.add(map);
            });
        
        return Result.success(result);
    }

    @GetMapping("/materialConsume")
    public Result<List<Map<String, Object>>> getMaterialConsume(
            @RequestParam(required = false) String period) {
        LocalDate today = LocalDate.now();
        LocalDateTime start = LocalDateTime.of(today.minusDays(30), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(today, LocalTime.MAX);
        
        if ("week".equals(period)) {
            start = LocalDateTime.of(today.minusDays(7), LocalTime.MIN);
        } else if ("month".equals(period)) {
            start = LocalDateTime.of(today.withDayOfMonth(1), LocalTime.MIN);
        }
        
        List<StockRecord> records = stockRecordMapper.selectList(
            new LambdaQueryWrapper<StockRecord>()
                .eq(StockRecord::getType, "out")
                .ge(StockRecord::getCreateTime, start)
                .le(StockRecord::getCreateTime, end)
        );
        
        Map<Long, BigDecimal> consumeMap = new HashMap<>();
        Map<Long, String> nameMap = new HashMap<>();
        Map<Long, String> unitMap = new HashMap<>();
        
        for (StockRecord record : records) {
            consumeMap.merge(record.getMaterialId(), record.getQuantity(), BigDecimal::add);
            if (!nameMap.containsKey(record.getMaterialId())) {
                Material material = materialMapper.selectById(record.getMaterialId());
                if (material != null) {
                    nameMap.put(record.getMaterialId(), material.getName());
                    unitMap.put(record.getMaterialId(), material.getUnit());
                }
            }
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        consumeMap.forEach((id, quantity) -> {
            Map<String, Object> map = new HashMap<>();
            map.put("materialId", id);
            map.put("materialName", nameMap.getOrDefault(id, "未知原料"));
            map.put("materialUnit", unitMap.getOrDefault(id, ""));
            map.put("quantity", quantity);
            result.add(map);
        });
        
        result.sort((a, b) -> ((BigDecimal) b.get("quantity")).compareTo((BigDecimal) a.get("quantity")));
        
        return Result.success(result);
    }

    @GetMapping("/memberConsume")
    public Result<List<Map<String, Object>>> getMemberConsume(
            @RequestParam(required = false) String period) {
        LocalDate today = LocalDate.now();
        LocalDateTime start = LocalDateTime.of(today.minusDays(30), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(today, LocalTime.MAX);
        
        if ("week".equals(period)) {
            start = LocalDateTime.of(today.minusDays(7), LocalTime.MIN);
        } else if ("month".equals(period)) {
            start = LocalDateTime.of(today.withDayOfMonth(1), LocalTime.MIN);
        }
        
        List<String> paidStatuses = Arrays.asList("making", "completed");
        List<Order> orders = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, start)
                .le(Order::getCreateTime, end)
                .in(Order::getStatus, paidStatuses)
        );
        
        Map<Long, BigDecimal> amountMap = new HashMap<>();
        Map<Long, Integer> countMap = new HashMap<>();
        
        for (Order order : orders) {
            amountMap.merge(order.getUserId(), order.getTotalAmount(), BigDecimal::add);
            countMap.merge(order.getUserId(), 1, Integer::sum);
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        amountMap.forEach((id, amount) -> {
            User user = userMapper.selectById(id);
            Map<String, Object> map = new HashMap<>();
            map.put("userId", id);
            map.put("phone", user != null ? user.getPhone() : "");
            map.put("nickname", user != null ? user.getNickname() : "");
            map.put("memberLevel", user != null ? user.getMemberLevel() : 1);
            map.put("memberLevelName", user != null ? user.getMemberLevelName() : "普通会员");
            map.put("totalAmount", amount);
            map.put("orderCount", countMap.get(id));
            result.add(map);
        });
        
        result.sort((a, b) -> ((BigDecimal) b.get("totalAmount")).compareTo((BigDecimal) a.get("totalAmount")));
        
        return Result.success(result.subList(0, Math.min(20, result.size())));
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrend(
            @RequestParam(defaultValue = "30") Integer days) {
        LocalDate today = LocalDate.now();
        
        List<Map<String, Object>> data = new ArrayList<>();
        List<String> paidStatuses = Arrays.asList("making", "completed");
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
            
            List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                    .ge(Order::getCreateTime, start)
                    .le(Order::getCreateTime, end)
            );
            
            BigDecimal revenue = orders.stream()
                .filter(o -> paidStatuses.contains(o.getStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> map = new HashMap<>();
            map.put("date", date.format(java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd")));
            map.put("revenue", revenue);
            map.put("orders", orders.size());
            data.add(map);
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("data", data);
        result.put("days", days);
        
        return Result.success(result);
    }
}
