package com.restaurant.modules.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.common.result.R;
import com.restaurant.modules.order.entity.Order;
import com.restaurant.modules.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单管理控制器
 */
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/create")
    public R<Order> createOrder(@RequestBody Order order) {
        return R.ok("下单成功", orderService.createOrder(order));
    }

    @GetMapping("/list")
    public R<Page<Order>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer orderType,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime) {
        Page<Order> page = new Page<>(current, size);
        return R.ok(orderService.page(page, status, orderType, orderNo, startTime, endTime));
    }

    @GetMapping("/{id}")
    public R<Order> detail(@PathVariable Long id) {
        return R.ok(orderService.getDetail(id));
    }

    @PutMapping("/{id}/pay")
    public R<Void> pay(@PathVariable Long id, @RequestParam Integer payType) {
        orderService.pay(id, payType);
        return R.ok("支付成功");
    }

    @PutMapping("/{id}/cancel")
    public R<Void> cancel(@PathVariable Long id) {
        orderService.cancel(id);
        return R.ok("已取消");
    }

    @PutMapping("/{id}/refund")
    public R<Void> refund(@PathVariable Long id) {
        orderService.refund(id);
        return R.ok("退款成功");
    }

    @PutMapping("/{id}/accept")
    public R<Void> accept(@PathVariable Long id) {
        orderService.accept(id);
        return R.ok("已接单");
    }
}
