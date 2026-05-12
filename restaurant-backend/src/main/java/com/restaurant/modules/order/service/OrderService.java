package com.restaurant.modules.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.restaurant.modules.order.entity.Order;

public interface OrderService extends IService<Order> {

    Order createOrder(Order order);

    Page<Order> page(Page<Order> page, Integer status, Integer orderType,
                     String orderNo, String startTime, String endTime);

    Order getDetail(Long id);

    void pay(Long id, Integer payType);

    void cancel(Long id);

    void refund(Long id);

    void accept(Long id);
}
