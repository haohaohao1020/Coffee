package com.coffee.service;

import com.coffee.dto.OrderCancelDTO;
import com.coffee.dto.OrderCreateDTO;
import com.coffee.dto.OrderPayDTO;
import com.coffee.dto.OrderRefundDTO;

import java.util.List;
import java.util.Map;

public interface OrderService {
    Map<String, Object> createOrder(OrderCreateDTO dto);
    Map<String, Object> preSettle(OrderCreateDTO dto);
    Map<String, Object> payOrder(OrderPayDTO dto);
    Map<String, Object> getOrderList(String status, Integer page, Integer size);
    Map<String, Object> getOrderDetail(String orderNo);
    void cancelOrder(OrderCancelDTO dto);
    void applyRefund(OrderRefundDTO dto);
}
