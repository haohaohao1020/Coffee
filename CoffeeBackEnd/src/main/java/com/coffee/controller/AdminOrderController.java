package com.coffee.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.common.Result;
import com.coffee.entity.Order;
import com.coffee.entity.OrderItem;
import com.coffee.entity.User;
import com.coffee.mapper.OrderItemMapper;
import com.coffee.mapper.OrderMapper;
import com.coffee.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;

    @GetMapping("/list")
    public Result<Page<Map<String, Object>>> getOrderList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String orderType,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String phone,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime) {
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }
        if (orderType != null && !orderType.isEmpty()) {
            wrapper.eq(Order::getOrderType, orderType);
        }
        if (orderNo != null && !orderNo.isEmpty()) {
            wrapper.like(Order::getOrderNo, orderNo);
        }
        if (phone != null && !phone.isEmpty()) {
            wrapper.like(Order::getPhone, phone);
        }
        if (startTime != null) {
            wrapper.ge(Order::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(Order::getCreateTime, endTime);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        
        Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
        
        List<Map<String, Object>> records = new ArrayList<>();
        for (Order order : orderPage.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", order.getId());
            map.put("orderNo", order.getOrderNo());
            map.put("userId", order.getUserId());
            map.put("totalAmount", order.getTotalAmount());
            map.put("payAmount", order.getPayAmount());
            map.put("discountAmount", order.getDiscountAmount());
            map.put("status", order.getStatus());
            map.put("orderType", order.getOrderType());
            map.put("payMethod", order.getPayMethod());
            map.put("pickUpNo", order.getPickUpNo());
            map.put("payTime", order.getPayTime());
            map.put("createTime", order.getCreateTime());
            map.put("remark", order.getRemark());
            
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                map.put("userPhone", user.getPhone());
                map.put("userNickname", user.getNickname());
            }
            
            List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            );
            map.put("items", items);
            
            records.add(map);
        }
        
        Page<Map<String, Object>> result = new Page<>();
        result.setRecords(records);
        result.setTotal(orderPage.getTotal());
        result.setCurrent(orderPage.getCurrent());
        result.setSize(orderPage.getSize());
        
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        result.put("items", items);
        
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("phone", user.getPhone());
            userMap.put("nickname", user.getNickname());
            userMap.put("memberLevel", user.getMemberLevel());
            userMap.put("memberLevelName", user.getMemberLevelName());
            userMap.put("points", user.getPoints());
            result.put("user", userMap);
        }
        
        return Result.success(result);
    }

    @PostMapping("/updateStatus")
    public Result<Void> updateStatus(@RequestParam Long id, @RequestParam String status) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        
        if ("making".equals(status)) {
            if (order.getPayTime() == null) {
                order.setPayTime(LocalDateTime.now());
            }
        } else if ("completed".equals(status)) {
            if (order.getPayTime() == null) {
                order.setPayTime(LocalDateTime.now());
            }
        }
        
        orderMapper.updateById(order);
        return Result.success();
    }

    @PostMapping("/refund")
    public Result<Void> refund(@RequestParam Long id, @RequestParam(required = false) String reason) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        order.setStatus("refunding");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success();
    }

    @PostMapping("/cancel")
    public Result<Void> cancel(@RequestParam Long id, @RequestParam(required = false) String reason) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        order.setStatus("cancelled");
        order.setUpdateTime(LocalDateTime.now());
        orderMapper.updateById(order);
        return Result.success();
    }

    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics(
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (startTime != null) {
            wrapper.ge(Order::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(Order::getCreateTime, endTime);
        }
        
        List<Order> orders = orderMapper.selectList(wrapper);
        
        Map<String, Object> result = new HashMap<>();
        result.put("totalCount", orders.size());
        result.put("pendingCount", (int) orders.stream().filter(o -> "pending".equals(o.getStatus())).count());
        result.put("makingCount", (int) orders.stream().filter(o -> "making".equals(o.getStatus())).count());
        result.put("completedCount", (int) orders.stream().filter(o -> "completed".equals(o.getStatus())).count());
        result.put("cancelledCount", (int) orders.stream().filter(o -> "cancelled".equals(o.getStatus())).count());
        result.put("refundingCount", (int) orders.stream().filter(o -> "refunding".equals(o.getStatus())).count());
        
        return Result.success(result);
    }

    @GetMapping("/receipt/{id}")
    public Result<Map<String, Object>> getReceipt(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("orderNo", order.getOrderNo());
        result.put("createTime", order.getCreateTime());
        result.put("payTime", order.getPayTime());
        result.put("totalAmount", order.getTotalAmount());
        result.put("payAmount", order.getPayAmount());
        result.put("discountAmount", order.getDiscountAmount());
        result.put("items", items);
        
        User user = userMapper.selectById(order.getUserId());
        if (user != null) {
            result.put("userPhone", user.getPhone());
            result.put("userNickname", user.getNickname());
        }
        
        return Result.success(result);
    }
}
