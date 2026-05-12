package com.restaurant.modules.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.restaurant.modules.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    Page<Order> selectOrderPage(Page<Order> page,
                                @Param("status") Integer status,
                                @Param("orderType") Integer orderType,
                                @Param("orderNo") String orderNo,
                                @Param("startTime") String startTime,
                                @Param("endTime") String endTime);
}
