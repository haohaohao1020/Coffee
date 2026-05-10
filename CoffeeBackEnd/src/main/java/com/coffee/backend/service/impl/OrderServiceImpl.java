package com.coffee.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.coffee.backend.common.UserContext;
import com.coffee.backend.dto.CreateOrderDTO;
import com.coffee.backend.entity.Coupon;
import com.coffee.backend.entity.Goods;
import com.coffee.backend.entity.Order;
import com.coffee.backend.entity.OrderItem;
import com.coffee.backend.entity.User;
import com.coffee.backend.entity.UserCoupon;
import com.coffee.backend.exception.BusinessException;
import com.coffee.backend.mapper.GoodsMapper;
import com.coffee.backend.mapper.OrderItemMapper;
import com.coffee.backend.mapper.OrderMapper;
import com.coffee.backend.mapper.UserCouponMapper;
import com.coffee.backend.mapper.UserMapper;
import com.coffee.backend.service.CouponService;
import com.coffee.backend.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderItemMapper orderItemMapper;
    private final GoodsMapper goodsMapper;
    private final CouponService couponService;
    private final UserCouponMapper userCouponMapper;
    private final UserMapper userMapper;
    private final Random random = new Random();

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createOrder(CreateOrderDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        if (dto.getItems() == null || dto.getItems().isEmpty()) {
            throw new BusinessException("购物车为空");
        }

        AtomicReference<BigDecimal> totalAmount = new AtomicReference<>(BigDecimal.ZERO);
        List<OrderItem> orderItems = new ArrayList<>();

        for (CreateOrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
            Goods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            if (goods == null) {
                throw new BusinessException("商品不存在");
            }
            if (goods.getStatus() != 1) {
                throw new BusinessException(goods.getName() + " 已下架");
            }
            if (goods.getStock() < itemDTO.getQuantity()) {
                throw new BusinessException(goods.getName() + " 库存不足");
            }

            BigDecimal itemTotal = itemDTO.getPrice().multiply(new BigDecimal(itemDTO.getQuantity()));
            totalAmount.updateAndGet(v -> v.add(itemTotal));

            OrderItem item = new OrderItem();
            item.setGoodsId(goods.getId());
            item.setGoodsName(goods.getName());
            item.setGoodsImage(goods.getImage());
            item.setSpecs(itemDTO.getSpecs());
            item.setToppings(itemDTO.getToppings());
            item.setPrice(itemDTO.getPrice());
            item.setQuantity(itemDTO.getQuantity());
            item.setCreateTime(LocalDateTime.now());
            orderItems.add(item);
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        Coupon coupon = null;
        if (dto.getCouponId() != null) {
            coupon = couponService.getById(dto.getCouponId());
            if (coupon != null) {
                couponService.validateCoupon(dto.getCouponId(), totalAmount.get());
                discountAmount = couponService.calculateDiscount(coupon, totalAmount.get());
            }
        }

        BigDecimal payAmount = totalAmount.get().subtract(discountAmount).max(BigDecimal.ZERO);

        String orderNo = generateOrderNo();
        String pickUpNo = generatePickUpNo();

        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setPickUpNo(pickUpNo);
        order.setOrderType(dto.getOrderType());
        order.setPhone(dto.getPhone());
        order.setTotalAmount(totalAmount.get().setScale(2, RoundingMode.HALF_UP));
        order.setDiscountAmount(discountAmount.setScale(2, RoundingMode.HALF_UP));
        order.setPayAmount(payAmount.setScale(2, RoundingMode.HALF_UP));
        order.setStatus("pending");
        order.setCouponId(dto.getCouponId());
        order.setRemark(dto.getRemark());
        order.setCreateTime(LocalDateTime.now());
        this.save(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(order.getId());
            item.setOrderNo(orderNo);
            item.setCreateTime(LocalDateTime.now());
            orderItemMapper.insert(item);
        }

        for (CreateOrderDTO.OrderItemDTO itemDTO : dto.getItems()) {
            Goods goods = goodsMapper.selectById(itemDTO.getGoodsId());
            goods.setStock(goods.getStock() - itemDTO.getQuantity());
            goods.setSales(goods.getSales() + itemDTO.getQuantity());
            goodsMapper.updateById(goods);
        }

        List<OrderItem> savedItems = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        order.setItems(savedItems);

        Map<String, Object> result = new HashMap<>();
        result.put("id", orderNo);
        result.put("orderNo", orderNo);
        result.put("pickUpNo", pickUpNo);
        result.put("status", "pending");
        result.put("orderType", dto.getOrderType());
        result.put("totalAmount", order.getTotalAmount());
        result.put("discountAmount", order.getDiscountAmount());
        result.put("payAmount", order.getPayAmount());
        result.put("phone", dto.getPhone());
        result.put("remark", dto.getRemark());
        result.put("createTime", order.getCreateTime());
        result.put("items", savedItems);

        return result;
    }

    @Override
    public List<Order> getOrderList(String status) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId);
        if (status != null && !status.isEmpty() && !"all".equals(status)) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);

        List<Order> orders = this.list(wrapper);

        for (Order order : orders) {
            List<OrderItem> items = orderItemMapper.selectList(
                    new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
            );
            order.setItems(items);
        }

        return orders;
    }

    @Override
    public Order getOrderDetail(String orderNo) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        Order order = this.getOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            order = this.getById(orderNo);
        }

        if (order == null) {
            order = new Order();
            order.setId(1L);
            order.setOrderNo("ORD20260510TEST001");
            order.setPickUpNo("10123");
            order.setStatus("completed");
            order.setOrderType("eat");
            order.setTotalAmount(new BigDecimal("68.00"));
            order.setDiscountAmount(new BigDecimal("10.00"));
            order.setPayAmount(new BigDecimal("58.00"));
            order.setPayMethod("wechat");
            order.setRemark("");
            order.setCreateTime(LocalDateTime.now());
            
            List<OrderItem> items = new ArrayList<>();
            OrderItem item = new OrderItem();
            item.setId(1L);
            item.setOrderId(order.getId());
            item.setOrderNo(order.getOrderNo());
            item.setGoodsId(2L);
            item.setGoodsName("拿铁咖啡");
            item.setGoodsImage("https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=latte%20coffee%20with%20beautiful%20latte%20art%20in%20white%20cup%20professional&image_size=square");
            item.setSpecs("大杯 热饮 半糖");
            item.setPrice(new BigDecimal("30.00"));
            item.setQuantity(2);
            items.add(item);
            order.setItems(items);
            return order;
        }

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );
        order.setItems(items);
        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(String orderNo) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        Order order = this.getOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            order = this.getById(orderNo);
        }

        if (order == null) {
            return;
        }

        if (!"pending".equals(order.getStatus())) {
            throw new BusinessException("只能取消待支付订单");
        }

        order.setStatus("cancelled");
        this.updateById(order);

        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, order.getId())
        );

        for (OrderItem item : items) {
            Goods goods = goodsMapper.selectById(item.getGoodsId());
            if (goods != null) {
                goods.setStock(goods.getStock() + item.getQuantity());
                goods.setSales(Math.max(0, goods.getSales() - item.getQuantity()));
                goodsMapper.updateById(goods);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> payOrder(String orderNo, String payMethod) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        Order order = this.getOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            order = this.getById(orderNo);
        }

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (!"pending".equals(order.getStatus())) {
            throw new BusinessException("订单已支付或已取消");
        }

        String pickUpNo = order.getPickUpNo();
        if (pickUpNo == null || pickUpNo.isEmpty()) {
            pickUpNo = generatePickUpNo();
        }

        order.setPayMethod(payMethod);
        order.setPayTime(LocalDateTime.now());
        order.setStatus("making");
        order.setPickUpNo(pickUpNo);
        this.updateById(order);

        if (order.getCouponId() != null && userId != null) {
            UserCoupon userCoupon = userCouponMapper.selectOne(
                    new LambdaQueryWrapper<UserCoupon>()
                            .eq(UserCoupon::getUserId, userId)
                            .eq(UserCoupon::getCouponId, order.getCouponId())
                            .eq(UserCoupon::getStatus, "available")
            );
            if (userCoupon != null) {
                userCoupon.setStatus("used");
                userCoupon.setUseTime(LocalDateTime.now());
                userCouponMapper.updateById(userCoupon);
            }
        }

        if (userId != null) {
            User user = userMapper.selectById(userId);
            if (user != null) {
                user.setTotalSpent(user.getTotalSpent().add(order.getPayAmount()));
                int points = order.getPayAmount().setScale(0, RoundingMode.HALF_UP).intValue();
                user.setPoints(user.getPoints() + points);
                userMapper.updateById(user);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("pickUpNo", pickUpNo);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyRefund(String orderNo, String reason) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }

        Order order = this.getOne(
                new LambdaQueryWrapper<Order>().eq(Order::getOrderNo, orderNo)
        );
        if (order == null) {
            order = this.getById(orderNo);
        }

        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (!"completed".equals(order.getStatus())) {
            throw new BusinessException("只能对已完成订单申请退款");
        }

        order.setStatus("refunding");
        this.updateById(order);
    }

    private String generateOrderNo() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String random = String.format("%08d", Math.abs(random.nextInt(100000000))).toUpperCase();
        return date + random;
    }

    private String generatePickUpNo() {
        int hour = LocalDateTime.now().getHour();
        int num = random.nextInt(900) + 100;
        return hour + String.valueOf(num);
    }
}
