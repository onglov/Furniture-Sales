package com.furniture.management.controller;

import com.furniture.management.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.Map;

@Controller
public class HomeController {

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        Map<String, Object> summary = dashboardService.getSummary();
        
        // 将数据添加到模型中
        model.addAttribute("totalUsers", summary.get("totalUsers"));
        model.addAttribute("totalFurniture", summary.get("totalFurniture"));
        model.addAttribute("totalOrders", summary.get("totalOrders"));
        model.addAttribute("orderTotal", summary.get("orderTotal"));
        
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 首页");
        model.addAttribute("pageTitle", "首页");
        model.addAttribute("activeMenu", "dashboard");
        
        return "dashboard";
    }
}
