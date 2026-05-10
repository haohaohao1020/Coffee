package com.coffee.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.coffee.common.UserContext;
import com.coffee.dto.*;
import com.coffee.entity.*;
import com.coffee.exception.BusinessException;
import com.coffee.mapper.*;
import com.coffee.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final GoodsMapper goodsMapper;
    private final UserCouponMapper userCouponMapper;
    private final UserMapper userMapper;
    private final CartMapper cartMapper;
    
    private static final AtomicInteger PICKUP_COUNTER = new AtomicInteger(100);

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(OrderCreateDTO dto) {
        Long userId = UserContext.getUserId();
        
        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("购物车为空");
        }

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<Long> goodsIds = new ArrayList<>();
        Map<Long, Integer> goodsQtyMap = new HashMap<>();

        for (OrderItemDTO item : dto.getItems()) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods == null || goods.getStatus() == 0) {
                throw new BusinessException("商品已下架");
            }
            if (goods.getStock() < item.getQuantity()) {
                throw new BusinessException(goods.getName() + " 库存不足");
            }
            
            totalAmount = totalAmount.add(
                item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
            goodsIds.add(item.getGoodsId());
            goodsQtyMap.put(item.getGoodsId(), item.getQuantity());
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        if (dto.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>()
                    .eq(UserCoupon::getUserId, userId)
                    .eq(UserCoupon::getCouponId, dto.getCouponId())
                    .eq(UserCoupon::getStatus, 0)
            );
            if (userCoupon == null) {
                throw new BusinessException("优惠券不可用");
            }
        }

        String orderNo = generateOrderNo();
        String pickUpNo = generatePickUpNo();

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setPhone(dto.getPhone());
        order.setOrderType(dto.getOrderType());
        order.setStatus("pending");
        order.setPickUpNo(pickUpNo);
        order.setTotalAmount(totalAmount);
        order.setDiscountAmount(discountAmount);
        order.setPayAmount(totalAmount.subtract(discountAmount));
        order.setCouponId(dto.getCouponId());
        order.setRemark(dto.getRemark());
        orderMapper.insert(order);

        for (OrderItemDTO item : dto.getItems()) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setOrderNo(orderNo);
            orderItem.setGoodsId(item.getGoodsId());
            orderItem.setGoodsName(goods.getName());
            orderItem.setGoodsImage(goods.getImage());
            orderItem.setSpecs(item.getSpecs());
            orderItem.setToppings(item.getToppings());
            orderItem.setPrice(item.getPrice());
            orderItem.setQuantity(item.getQuantity());
            orderItemMapper.insert(orderItem);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", orderNo);
        result.put("orderNo", orderNo);
        result.put("pickUpNo", pickUpNo);
        result.put("status", "pending");
        result.put("totalAmount", totalAmount);
        result.put("discountAmount", discountAmount);
        result.put("payAmount", order.getPayAmount());
        result.put("createTime", order.getCreateTime());
        return result;
    }

    @Override
    public Map<String, Object> preSettle(OrderCreateDTO dto) {
        Long userId = UserContext.getUserId();
        
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemDTO item : dto.getItems()) {
            totalAmount = totalAmount.add(
                item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
            );
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        if (dto.getCouponId() != null) {
            UserCoupon userCoupon = userCouponMapper.selectOne(
                new LambdaQueryWrapper<UserCoupon>()
                    .eq(UserCoupon::getUserId, userId)
                    .eq(UserCoupon::getCouponId, dto.getCouponId())
                    .eq(UserCoupon::getStatus, 0)
            );
            if (userCoupon != null) {
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("totalAmount", totalAmount);
        result.put("discountAmount", discountAmount);
        result.put("payAmount", totalAmount.subtract(discountAmount));
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> payOrder(OrderPayDTO dto) {
        Long userId = UserContext.getUserId();
        
        Order order = orderMapper.selectOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, dto.getId())
                .eq(Order::getUserId, userId)
        );

        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new BusinessException("订单状态异常");
        }

        List<OrderItem> orderItems = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId())
        );

        for (OrderItem item : orderItems) {
            goodsMapper.update(null,
                new LambdaUpdateWrapper<Goods>()
                    .eq(Goods::getId, item.getGoodsId())
                    .ge(Goods::getStock, item.getQuantity())
                    .setSql("stock = stock - " + item.getQuantity())
                    .setSql("sales = sales + " + item.getQuantity())
            );
        }

        if (order.getCouponId() != null) {
            userCouponMapper.update(null,
                new LambdaUpdateWrapper<UserCoupon>()
                    .eq(UserCoupon::getUserId, userId)
                    .eq(UserCoupon::getCouponId, order.getCouponId())
                    .eq(UserCoupon::getStatus, 0)
                    .set(UserCoupon::getStatus, 1)
                    .set(UserCoupon::getUsedTime, LocalDateTime.now())
            );
        }

        User user = userMapper.selectById(userId);
        if (user != null) {
            userMapper.update(null,
                new LambdaUpdateWrapper<User>()
                    .eq(User::getId, userId)
                    .setSql("points = points + " + order.getPayAmount().intValue())
                    .setSql("total_spent = total_spent + " + order.getPayAmount())
            );
        }

        String pickUpNo = generatePickUpNo();
        orderMapper.update(null,
            new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, order.getId())
                .set(Order::getStatus, "making")
                .set(Order::getPayMethod, dto.getMethod())
                .set(Order::getPayTime, LocalDateTime.now())
                .set(Order::getPickUpNo, pickUpNo)
        );

        cartMapper.delete(
            new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, userId)
        );

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("pickUpNo", pickUpNo);
        result.put("orderNo", order.getOrderNo());
        return result;
    }

    @Override
    public Map<String, Object> getOrderList(String status, Integer page, Integer size) {
        Long userId = UserContext.getUserId();
        
        Page<Order> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        
        if (status != null && !"all".equals(status)) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
        List<Order> orders = orderPage.getRecords();

        List<Map<String, Object>> result = new ArrayList<>();
        for (Order order : orders) {
            List<OrderItem> orderItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>()
                    .eq(OrderItem::getOrderId, order.getId())
            );

            Map<String, Object> orderVO = new HashMap<>();
            orderVO.put("id", order.getOrderNo());
            orderVO.put("orderNo", order.getOrderNo());
            orderVO.put("pickUpNo", order.getPickUpNo());
            orderVO.put("status", order.getStatus());
            orderVO.put("orderType", order.getOrderType());
            orderVO.put("totalAmount", order.getTotalAmount());
            orderVO.put("discountAmount", order.getDiscountAmount());
            orderVO.put("payAmount", order.getPayAmount());
            orderVO.put("payMethod", order.getPayMethod());
            orderVO.put("remark", order.getRemark());
            orderVO.put("createTime", order.getCreateTime());
            
            List<Map<String, Object>> items = new ArrayList<>();
            for (OrderItem item : orderItems) {
                Map<String, Object> itemVO = new HashMap<>();
                itemVO.put("name", item.getGoodsName());
                itemVO.put("specs", item.getSpecs());
                itemVO.put("price", item.getPrice());
                itemVO.put("quantity", item.getQuantity());
                itemVO.put("image", item.getGoodsImage());
                items.add(itemVO);
            }
            orderVO.put("items", items);
            result.add(orderVO);
        }

        Map<String, Object> pageResult = new HashMap<>();
        pageResult.put("list", result);
        pageResult.put("total", orderPage.getTotal());
        pageResult.put("page", page);
        pageResult.put("size", size);
        return pageResult;
    }

    @Override
    public Map<String, Object> getOrderDetail(String orderNo) {
        Long userId = UserContext.getUserId();
        
        Order order = orderMapper.selectOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, orderNo)
                .eq(Order::getUserId, userId)
        );

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        List<OrderItem> orderItems = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>()
                .eq(OrderItem::getOrderId, order.getId())
        );

        Map<String, Object> result = new HashMap<>();
        result.put("id", order.getOrderNo());
        result.put("orderNo", order.getOrderNo());
        result.put("pickUpNo", order.getPickUpNo());
        result.put("status", order.getStatus());
        result.put("orderType", order.getOrderType());
        result.put("totalAmount", order.getTotalAmount());
        result.put("discountAmount", order.getDiscountAmount());
        result.put("payAmount", order.getPayAmount());
        result.put("payMethod", order.getPayMethod());
        result.put("remark", order.getRemark());
        result.put("createTime", order.getCreateTime());

        List<Map<String, Object>> items = new ArrayList<>();
        for (OrderItem item : orderItems) {
            Map<String, Object> itemVO = new HashMap<>();
            itemVO.put("name", item.getGoodsName());
            itemVO.put("specs", item.getSpecs());
            itemVO.put("price", item.getPrice());
            itemVO.put("quantity", item.getQuantity());
            itemVO.put("image", item.getGoodsImage());
            items.add(itemVO);
        }
        result.put("items", items);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(OrderCancelDTO dto) {
        Long userId = UserContext.getUserId();
        
        Order order = orderMapper.selectOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, dto.getId())
                .eq(Order::getUserId, userId)
        );

        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        if (!"pending".equals(order.getStatus())) {
            throw new BusinessException("只能取消待支付订单");
        }

        orderMapper.update(null,
            new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, order.getId())
                .set(Order::getStatus, "cancelled")
        );
    }

    @Override
    public void applyRefund(OrderRefundDTO dto) {
        Long userId = UserContext.getUserId();
        
        Order order = orderMapper.selectOne(
            new LambdaQueryWrapper<Order>()
                .eq(Order::getOrderNo, dto.getId())
                .eq(Order::getUserId, userId)
        );

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        orderMapper.update(null,
            new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, order.getId())
                .set(Order::getStatus, "refunding")
        );
    }

    private String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        String timestamp = LocalDateTime.now().format(formatter);
        String random = IdUtil.objectId().toUpperCase();
        return timestamp + random.substring(0, 6);
    }

    private String generatePickUpNo() {
        int counter = PICKUP_COUNTER.incrementAndGet();
        if (counter > 999) {
            PICKUP_COUNTER.set(100);
            counter = 100;
        }
        int hour = LocalTime.now().getHour();
        return hour + String.valueOf(counter);
    }
}
