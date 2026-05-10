package com.coffee.backend.controller;

import com.coffee.backend.common.Result;
import com.coffee.backend.dto.CancelOrderDTO;
import com.coffee.backend.dto.CreateOrderDTO;
import com.coffee.backend.dto.PayOrderDTO;
import com.coffee.backend.dto.RefundDTO;
import com.coffee.backend.entity.Order;
import com.coffee.backend.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public Result<Map<String, Object>> create(@Valid @RequestBody CreateOrderDTO dto) {
        Map<String, Object> result = orderService.createOrder(dto);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<List<Order>> list(@RequestParam(required = false) String status) {
        List<Order> orders = orderService.getOrderList(status);
        return Result.success(orders);
    }

    @GetMapping("/detail/{orderNo}")
    public Result<Order> detail(@PathVariable String orderNo) {
        Order order = orderService.getOrderDetail(orderNo);
        return Result.success(order);
    }

    @PostMapping("/cancel")
    public Result<Void> cancel(@Valid @RequestBody CancelOrderDTO dto) {
        orderService.cancelOrder(dto.getId());
        return Result.success();
    }

    @PostMapping("/pay")
    public Result<Map<String, Object>> pay(@Valid @RequestBody PayOrderDTO dto) {
        Map<String, Object> result = orderService.payOrder(dto.getId(), dto.getMethod());
        return Result.success(result);
    }

    @PostMapping("/refund")
    public Result<Void> refund(@Valid @RequestBody RefundDTO dto) {
        orderService.applyRefund(dto.getId(), dto.getReason());
        return Result.success();
    }

    @PostMapping("/sync/{orderNo}")
    public Result<Order> sync(@PathVariable String orderNo) {
        Order order = orderService.getOrderDetail(orderNo);
        return Result.success(order);
    }
}
