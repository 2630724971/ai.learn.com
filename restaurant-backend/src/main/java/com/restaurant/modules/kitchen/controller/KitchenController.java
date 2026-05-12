package com.restaurant.modules.kitchen.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.restaurant.common.result.R;
import com.restaurant.modules.order.entity.Order;
import com.restaurant.modules.order.entity.OrderDetail;
import com.restaurant.modules.order.mapper.OrderDetailMapper;
import com.restaurant.modules.order.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 厨房看板控制器
 */
@RestController
@RequestMapping("/kitchen")
@RequiredArgsConstructor
public class KitchenController {

    private final OrderMapper orderMapper;
    private final OrderDetailMapper orderDetailMapper;

    /**
     * 获取待制作订单列表（已支付/已接单/制作中）
     */
    @GetMapping("/pending")
    public R<List<Order>> pendingOrders() {
        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .in(Order::getStatus, Arrays.asList(1, 2, 3))
                .eq(Order::getDeleted, 0)
                .orderByAsc(Order::getCreateTime));
        orders.forEach(o -> {
            List<OrderDetail> details = orderDetailMapper.selectList(
                    new LambdaQueryWrapper<OrderDetail>().eq(OrderDetail::getOrderId, o.getId()));
            o.setDetails(details);
        });
        return R.ok(orders);
    }

    /**
     * 开始制作
     */
    @PutMapping("/{id}/start")
    public R<Void> startMake(@PathVariable Long id) {
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, id).set(Order::getStatus, 3));
        return R.ok("已开始制作");
    }

    /**
     * 完成制作
     */
    @PutMapping("/{id}/finish")
    public R<Void> finishMake(@PathVariable Long id) {
        orderMapper.update(null, new LambdaUpdateWrapper<Order>()
                .eq(Order::getId, id).set(Order::getStatus, 4));
        return R.ok("已完成");
    }
}
