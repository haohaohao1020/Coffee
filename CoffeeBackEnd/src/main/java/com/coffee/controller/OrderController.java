package com.coffee.controller;

import com.coffee.common.Result;
import com.coffee.dto.*;
import com.coffee.service.OrderService;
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
    public Result<Map<String, Object>> createOrder(@RequestBody OrderCreateDTO dto) {
        Map<String, Object> result = orderService.createOrder(dto);
        return Result.success(result);
    }

    @PostMapping("/preSettle")
    public Result<Map<String, Object>> preSettle(@RequestBody OrderCreateDTO dto) {
        Map<String, Object> result = orderService.preSettle(dto);
        return Result.success(result);
    }

    @PostMapping("/pay")
    public Result<Map<String, Object>> payOrder(@RequestBody OrderPayDTO dto) {
        Map<String, Object> result = orderService.payOrder(dto);
        return Result.success(result);
    }

    @GetMapping("/list")
    public Result<Object> getOrderList(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Map<String, Object> result = orderService.getOrderList(status, page, size);
        return Result.success(result.get("list"));
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getOrderDetail(@PathVariable String id) {
        Map<String, Object> result = orderService.getOrderDetail(id);
        return Result.success(result);
    }

    @PostMapping("/cancel")
    public Result<Void> cancelOrder(@RequestBody OrderCancelDTO dto) {
        orderService.cancelOrder(dto);
        return Result.success();
    }

    @PostMapping("/refund")
    public Result<Void> applyRefund(@RequestBody OrderRefundDTO dto) {
        orderService.applyRefund(dto);
        return Result.success();
    }
}
