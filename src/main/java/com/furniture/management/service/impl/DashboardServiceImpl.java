package com.furniture.management.service.impl;

import com.furniture.management.service.DashboardService;
import com.furniture.management.service.FurnitureService;
import com.furniture.management.service.OrderService;
import com.furniture.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private UserService userService;

    @Autowired
    private FurnitureService furnitureService;

    @Autowired
    private OrderService orderService;

    @Override
    @Cacheable(value = "dashboard", key = "'summary'")
    public Map<String, Object> getSummary() {
        System.out.println("从数据库查询首页统计数据");

        Map<String, Object> summary = new HashMap<>();
        summary.put("totalUsers", userService.getAll().size());
        summary.put("totalFurniture", furnitureService.getAll().size());
        var orders = orderService.getAll();
        summary.put("totalOrders", orders.size());
        summary.put("orderTotal", orders.stream().map(order -> order.getTotalAmount())
                .filter(java.util.Objects::nonNull)
                .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add));
        return summary;
    }
}
