package com.restaurant.modules.order.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.restaurant.common.exception.BusinessException;
import com.restaurant.modules.order.entity.Order;
import com.restaurant.modules.order.entity.OrderDetail;
import com.restaurant.modules.order.mapper.OrderDetailMapper;
import com.restaurant.modules.order.mapper.OrderMapper;
import com.restaurant.modules.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderDetailMapper orderDetailMapper;

    @Override
    @Transactional
    public Order createOrder(Order order) {
        // 生成订单号
        order.setOrderNo(generateOrderNo());
        order.setStatus(0); // 待支付
        // 外带生成取餐码
        if (order.getOrderType() == 3) {
            order.setPickupCode(RandomUtil.randomNumbers(6));
        }
        save(order);
        // 保存订单明细
        if (order.getDetails() != null) {
            order.getDetails().forEach(d -> {
                d.setOrderId(order.getId());
                d.setSubtotal(d.getUnitPrice().multiply(java.math.BigDecimal.valueOf(d.getQuantity())));
                d.setMakeStatus(0);
                orderDetailMapper.insert(d);
            });
        }
        return order;
    }

    @Override
    public Page<Order> page(Page<Order> page, Integer status, Integer orderType,
                            String orderNo, String startTime, String endTime) {
        return baseMapper.selectOrderPage(page, status, orderType, orderNo, startTime, endTime);
    }

    @Override
    public Order getDetail(Long id) {
        Order order = getById(id);
        if (order == null) throw BusinessException.notFound("订单");
        List<OrderDetail> details = orderDetailMapper.selectList(
                new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, id));
        order.setDetails(details);
        return order;
    }

    @Override
    @Transactional
    public void pay(Long id, Integer payType) {
        Order order = getById(id);
        if (order == null) throw BusinessException.notFound("订单");
        if (order.getStatus() != 0) throw BusinessException.of("订单状态不允许支付");
        update(new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, id)
                .set(Order::getStatus, 1)
                .set(Order::getPayType, payType)
                .set(Order::getPayTime, LocalDateTime.now()));
    }

    @Override
    @Transactional
    public void cancel(Long id) {
        Order order = getById(id);
        if (order == null) throw BusinessException.notFound("订单");
        if (order.getStatus() > 1) throw BusinessException.of("订单已接单，无法取消");
        update(new LambdaUpdateWrapper<Order>().eq(Order::getId, id).set(Order::getStatus, 5));
    }

    @Override
    @Transactional
    public void refund(Long id) {
        Order order = getById(id);
        if (order == null) throw BusinessException.notFound("订单");
        update(new LambdaUpdateWrapper<Order>().eq(Order::getId, id).set(Order::getStatus, 6));
    }

    @Override
    @Transactional
    public void accept(Long id) {
        update(new LambdaUpdateWrapper<Order>().eq(Order::getId, id).set(Order::getStatus, 2));
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + RandomUtil.randomNumbers(4);
    }
}
