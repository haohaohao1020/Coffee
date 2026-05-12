package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.coffee.common.Result;
import com.coffee.entity.*;
import com.coffee.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@RestController
@RequestMapping("/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;
    private final MaterialMapper materialMapper;
    private final CategoryMapper categoryMapper;

    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        LocalDate today = LocalDate.now();
        LocalDateTime todayStart = LocalDateTime.of(today, LocalTime.MIN);
        LocalDateTime todayEnd = LocalDateTime.of(today, LocalTime.MAX);
        
        List<String> paidStatuses = Arrays.asList("making", "completed");

        Long todayOrders = orderMapper.selectCount(
            new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, todayStart)
                .le(Order::getCreateTime, todayEnd)
        );

        BigDecimal todayRevenue = orderMapper.selectList(
            new LambdaQueryWrapper<Order>()
                .ge(Order::getCreateTime, todayStart)
                .le(Order::getCreateTime, todayEnd)
                .in(Order::getStatus, paidStatuses)
        ).stream().map(Order::getTotalAmount)
         .reduce(BigDecimal.ZERO, BigDecimal::add);

        Long todayMembers = userMapper.selectCount(
            new LambdaQueryWrapper<User>()
                .ge(User::getJoinDate, todayStart)
                .le(User::getJoinDate, todayEnd)
        );

        Long totalOrders = orderMapper.selectCount(null);
        BigDecimal totalRevenue = orderMapper.selectList(
            new LambdaQueryWrapper<Order>().in(Order::getStatus, paidStatuses)
        ).stream().map(Order::getTotalAmount)
         .reduce(BigDecimal.ZERO, BigDecimal::add);
        Long totalMembers = userMapper.selectCount(null);
        Long totalGoods = goodsMapper.selectCount(
            new LambdaQueryWrapper<Goods>().eq(Goods::getStatus, 1)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("todayRevenue", todayRevenue);
        result.put("todayOrders", todayOrders);
        result.put("newMembers", todayMembers);
        result.put("totalGoods", totalGoods);
        result.put("totalRevenue", totalRevenue);
        result.put("totalOrders", totalOrders);
        result.put("totalMembers", totalMembers);

        return Result.success(result);
    }

    @GetMapping("/trend")
    public Result<Map<String, Object>> getTrend() {
        LocalDate today = LocalDate.now();
        
        List<Map<String, Object>> revenueTrend = new ArrayList<>();
        List<Map<String, Object>> orderTrend = new ArrayList<>();
        List<String> dates = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            String dateStr = date.format(java.time.format.DateTimeFormatter.ofPattern("MM-dd"));
            dates.add(dateStr);
            
            LocalDateTime start = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime end = LocalDateTime.of(date, LocalTime.MAX);
            
            List<Order> orders = orderMapper.selectList(
                new LambdaQueryWrapper<Order>()
                    .ge(Order::getCreateTime, start)
                    .le(Order::getCreateTime, end)
            );
            
            BigDecimal dayRevenue = orders.stream()
                .filter(o -> "making".equals(o.getStatus()) || "completed".equals(o.getStatus()))
                .map(Order::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
            
            Map<String, Object> rev = new HashMap<>();
            rev.put("date", dateStr);
            rev.put("value", dayRevenue);
            revenueTrend.add(rev);
            
            Map<String, Object> ord = new HashMap<>();
            ord.put("date", dateStr);
            ord.put("value", orders.size());
            orderTrend.add(ord);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("revenueTrend", revenueTrend);
        result.put("orderTrend", orderTrend);
        result.put("dates", dates);

        return Result.success(result);
    }

    @GetMapping("/topGoods")
    public Result<List<Map<String, Object>>> getTopGoods() {
        LocalDate today = LocalDate.now();
        LocalDateTime start = LocalDateTime.of(today.minusDays(7), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(today, LocalTime.MAX);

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
                amountMap.merge(item.getGoodsId(), item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())), BigDecimal::add);
            }
            if (!nameMap.containsKey(item.getGoodsId())) {
                nameMap.put(item.getGoodsId(), item.getGoodsName());
                imageMap.put(item.getGoodsId(), item.getGoodsImage());
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        quantityMap.entrySet().stream()
            .sorted(Map.Entry.<Long, Integer>comparingByValue().reversed())
            .limit(10)
            .forEach(e -> {
                Map<String, Object> map = new HashMap<>();
                map.put("id", e.getKey());
                map.put("name", nameMap.get(e.getKey()));
                map.put("image", imageMap.get(e.getKey()));
                map.put("quantity", e.getValue());
                map.put("amount", amountMap.getOrDefault(e.getKey(), BigDecimal.ZERO));
                result.add(map);
            });

        return Result.success(result);
    }

    @GetMapping("/warning")
    public Result<List<Material>> getWarning() {
        List<Material> materials = materialMapper.selectList(
            new LambdaQueryWrapper<Material>()
                .apply("current_stock <= min_stock")
                .orderByAsc(Material::getId)
        );
        return Result.success(materials);
    }

    @GetMapping("/categoryStats")
    public Result<List<Map<String, Object>>> getCategoryStats() {
        List<Category> categories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSort)
        );
        List<Goods> goods = goodsMapper.selectList(null);
        
        Map<Long, Long> countMap = new HashMap<>();
        Map<Long, BigDecimal> salesMap = new HashMap<>();
        
        LocalDate today = LocalDate.now();
        LocalDateTime start = LocalDateTime.of(today.minusDays(7), LocalTime.MIN);
        LocalDateTime end = LocalDateTime.of(today, LocalTime.MAX);
        
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>()
                .ge(OrderItem::getCreateTime, start)
                .le(OrderItem::getCreateTime, end)
        );

        for (Goods g : goods) {
            countMap.merge(g.getCategoryId(), 1L, Long::sum);
        }

        for (OrderItem item : items) {
            Goods g = goodsMapper.selectById(item.getGoodsId());
            if (g != null && item.getPrice() != null) {
                BigDecimal subtotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                salesMap.merge(g.getCategoryId(), subtotal, BigDecimal::add);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Category c : categories) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", c.getId());
            map.put("name", c.getName());
            map.put("count", countMap.getOrDefault(c.getId(), 0L));
            map.put("sales", salesMap.getOrDefault(c.getId(), BigDecimal.ZERO));
            result.add(map);
        }

        return Result.success(result);
    }
}
