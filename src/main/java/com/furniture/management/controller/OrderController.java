package com.furniture.management.controller;

import com.furniture.management.entity.Order;
import com.furniture.management.entity.User;
import com.furniture.management.service.OrderService;
import com.furniture.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private UserService userService;

    @GetMapping
    public String listOrders(Model model) {
        List<Order> orders = orderService.getAll();
        model.addAttribute("orders", orders);
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 订单管理");
        model.addAttribute("pageTitle", "订单管理");
        model.addAttribute("activeMenu", "order");
        return "orders/list";
    }

    @GetMapping("/detail/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        Order order = orderService.getById(id);
        model.addAttribute("order", order);
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 订单详情");
        model.addAttribute("pageTitle", "订单详情");
        model.addAttribute("activeMenu", "order");
        return "orders/detail";
    }

    @GetMapping("/form")
    public String createOrderForm(Model model) {
        model.addAttribute("order", new Order());
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 创建订单");
        model.addAttribute("pageTitle", "创建订单");
        model.addAttribute("activeMenu", "order");
        return "orders/form";
    }
    
    @GetMapping("/create")
    public String redirectToCreateForm() {
        return "redirect:/order/form";
    }

    @GetMapping("/edit/{id}")
    public String editOrderForm(@PathVariable Long id, Model model) {
        Order order = orderService.getById(id);
        model.addAttribute("order", order);
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 编辑订单");
        model.addAttribute("pageTitle", "编辑订单");
        model.addAttribute("activeMenu", "order");
        return "orders/form";
    }

    @PostMapping
    public String saveOrder(@ModelAttribute Order order) {
        Long currentTime = System.currentTimeMillis();
        if (order.getId() == null) {
            // 设置创建时间和更新时间
            order.setCreateTime(currentTime);
            order.setUpdateTime(currentTime);
            fillCurrentUser(order);
            // 设置默认值，避免null值导致插入失败
            if (order.getConsignee() == null) {
                order.setConsignee("");
            }
            if (order.getConsigneePhone() == null) {
                order.setConsigneePhone("");
            }
            if (order.getConsigneeAddress() == null) {
                order.setConsigneeAddress("");
            }
            if (order.getPaymentMethod() == null) {
                order.setPaymentMethod("");
            }
            if (order.getRemark() == null) {
                order.setRemark("");
            }
            orderService.create(order);
        } else {
            // 更新时只需要设置更新时间
            order.setUpdateTime(currentTime);
            Order existingOrder = orderService.getById(order.getId());
            if (existingOrder != null) {
                order.setUserId(existingOrder.getUserId());
                order.setUserName(existingOrder.getUserName());
                order.setCreateTime(existingOrder.getCreateTime());
            }
            orderService.update(order);
        }
        return "redirect:/order";
    }

    @PostMapping("/delete/{id}")
    public String deleteOrder(@PathVariable Long id) {
        orderService.delete(id);
        return "redirect:/order";
    }

    @PostMapping("/update-status/{id}/{status}")
    public String updateOrderStatus(@PathVariable Long id, @PathVariable Integer status) {
        orderService.updateStatus(id, status);
        return "redirect:/order";
    }
    
    @GetMapping("/search")
    public String searchOrders(@RequestParam String keyword, Model model) {
        List<Order> orders = orderService.searchOrders(keyword);
        model.addAttribute("orders", orders);
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 订单管理");
        model.addAttribute("pageTitle", "订单管理");
        model.addAttribute("activeMenu", "order");
        return "orders/list";
    }

    private void fillCurrentUser(Order order) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            order.setUserName("未知用户");
            return;
        }

        User currentUser = userService.getByUsername(authentication.getName());
        if (currentUser == null) {
            order.setUserName(authentication.getName());
            return;
        }

        order.setUserId(currentUser.getId());
        order.setUserName(currentUser.getUsername());
    }
}
