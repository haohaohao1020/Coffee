package com.coffee.backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.coffee.backend.dto.CreateOrderDTO;
import com.coffee.backend.entity.Order;

import java.util.List;
import java.util.Map;

public interface OrderService extends IService<Order> {
    Map<String, Object> createOrder(CreateOrderDTO dto);
    List<Order> getOrderList(String status);
    Order getOrderDetail(String orderNo);
    void cancelOrder(String orderNo);
    Map<String, Object> payOrder(String orderNo, String payMethod);
    void applyRefund(String orderNo, String reason);
}
