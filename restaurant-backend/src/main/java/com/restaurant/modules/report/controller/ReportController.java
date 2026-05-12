package com.restaurant.modules.report.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.restaurant.common.result.R;
import com.restaurant.modules.dish.mapper.DishMapper;
import com.restaurant.modules.member.mapper.MemberMapper;
import com.restaurant.modules.order.entity.Order;
import com.restaurant.modules.order.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 数据报表控制器
 */
@RestController
@RequestMapping("/report")
@RequiredArgsConstructor
public class ReportController {

    private final OrderMapper orderMapper;
    private final MemberMapper memberMapper;
    private final DishMapper dishMapper;

    /**
     * 营收概况
     */
    @GetMapping("/overview")
    public R<Map<String, Object>> overview(
            @RequestParam(defaultValue = "today") String period) {
        LocalDateTime start;
        LocalDateTime end = LocalDateTime.now();

        switch (period) {
            case "week" -> start = LocalDate.now().minusDays(6).atStartOfDay();
            case "month" -> start = LocalDate.now().withDayOfMonth(1).atStartOfDay();
            default -> start = LocalDate.now().atStartOfDay(); // today
        }

        List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getDeleted, 0)
                .in(Order::getStatus, Arrays.asList(1, 2, 3, 4))
                .between(Order::getCreateTime, start, end));

        BigDecimal totalRevenue = orders.stream()
                .map(Order::getPayAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long totalOrders = orders.size();
        long completedOrders = orders.stream().filter(o -> o.getStatus() == 4).count();
        long cancelledOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 5)
                .between(Order::getCreateTime, start, end));

        BigDecimal avgAmount = totalOrders > 0
                ? totalRevenue.divide(BigDecimal.valueOf(totalOrders), 2, java.math.RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        long memberCount = memberMapper.selectCount(null);

        Map<String, Object> result = new HashMap<>();
        result.put("totalRevenue", totalRevenue);
        result.put("totalOrders", totalOrders);
        result.put("completedOrders", completedOrders);
        result.put("cancelledOrders", cancelledOrders);
        result.put("avgOrderAmount", avgAmount);
        result.put("memberCount", memberCount);
        result.put("period", period);

        return R.ok(result);
    }

    /**
     * 近7日营收趋势
     */
    @GetMapping("/revenue-trend")
    public R<Map<String, Object>> revenueTrend() {
        List<String> dates = new ArrayList<>();
        List<BigDecimal> revenues = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime dayStart = date.atStartOfDay();
            LocalDateTime dayEnd = date.atTime(23, 59, 59);

            List<Order> dayOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .eq(Order::getDeleted, 0)
                    .in(Order::getStatus, Arrays.asList(1, 2, 3, 4))
                    .between(Order::getCreateTime, dayStart, dayEnd));

            BigDecimal dayRevenue = dayOrders.stream()
                    .map(Order::getPayAmount)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            dates.add(date.toString());
            revenues.add(dayRevenue);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("revenues", revenues);
        return R.ok(result);
    }

    /**
     * 菜品销量排行
     */
    @GetMapping("/dish-rank")
    public R<List<Map<String, Object>>> dishRank(
            @RequestParam(defaultValue = "10") Integer limit) {
        // 简化实现：从订单明细统计
        List<Map<String, Object>> rankList = new ArrayList<>();
        // 实际项目应关联order_detail表做GROUP BY统计
        // 这里返回示例数据结构
        return R.ok(rankList);
    }

    /**
     * 会员数据分析
     */
    @GetMapping("/member")
    public R<Map<String, Object>> memberReport() {
        long totalMembers = memberMapper.selectCount(null);

        // 本月新增会员
        LocalDateTime monthStart = LocalDate.now().withDayOfMonth(1).atStartOfDay();
        long newMembers = memberMapper.selectCount(new LambdaQueryWrapper<com.restaurant.modules.member.entity.Member>()
                .ge(com.restaurant.modules.member.entity.Member::getCreateTime, monthStart));

        Map<String, Object> result = new HashMap<>();
        result.put("totalMembers", totalMembers);
        result.put("newMembersThisMonth", newMembers);
        return R.ok(result);
    }
}
