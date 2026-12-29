package com.furniture.management.controller;

import com.furniture.management.entity.FurnitureProduct;
import com.furniture.management.service.FurnitureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/furniture")
public class FurnitureController {

    @Autowired
    private FurnitureService furnitureService;

    @GetMapping
    public String listFurniture(Model model) {
        List<FurnitureProduct> furnitureList = furnitureService.getAll();
        model.addAttribute("furnitureList", furnitureList);
        model.addAttribute("title", "家具销售管理系统 - 家具管理");
        model.addAttribute("pageTitle", "家具管理");
        model.addAttribute("activeMenu", "furniture");
        return "furniture/list";
    }

    @GetMapping("/create")
    public String createFurnitureForm(Model model) {
        model.addAttribute("product", new FurnitureProduct());
        model.addAttribute("categories", new java.util.ArrayList<>()); // 添加空分类列表避免500错误
        model.addAttribute("title", "家具销售管理系统 - 添加家具");
        model.addAttribute("pageTitle", "添加家具");
        model.addAttribute("activeMenu", "furniture");
        return "furniture/form";
    }

    @PostMapping
    public String saveFurniture(@ModelAttribute FurnitureProduct product) {
        if (product.getId() == null) {
            furnitureService.create(product);
        } else {
            furnitureService.update(product);
        }
        return "redirect:/furniture";
    }

    @GetMapping("/edit/{id}")
    public String editFurnitureForm(@PathVariable Long id, Model model) {
        FurnitureProduct product = furnitureService.getById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", new java.util.ArrayList<>()); // 添加空分类列表避免500错误
        model.addAttribute("title", "家具销售管理系统 - 编辑家具");
        model.addAttribute("pageTitle", "编辑家具");
        model.addAttribute("activeMenu", "furniture");
        return "furniture/form"; // 修复模板路径
    }

    @PostMapping("/delete/{id}")
    public String deleteFurniture(@PathVariable Long id) {
        furnitureService.delete(id);
        return "redirect:/furniture";
    }

    @GetMapping("/detail/{id}")
    public String furnitureDetail(@PathVariable Long id, Model model) {
        FurnitureProduct product = furnitureService.getById(id);
        model.addAttribute("furniture", product);
        model.addAttribute("title", "家具销售管理系统 - 家具详情");
        model.addAttribute("pageTitle", "家具详情");
        model.addAttribute("activeMenu", "furniture");
        return "furniture/detail";
    }

    @GetMapping("/search")
    public String searchFurniture(@RequestParam String keyword, Model model) {
        List<FurnitureProduct> searchResults = furnitureService.search(keyword);
        model.addAttribute("furnitureList", searchResults);
        model.addAttribute("keyword", keyword);
        model.addAttribute("title", "家具销售管理系统 - 家具搜索");
        model.addAttribute("pageTitle", "家具搜索");
        model.addAttribute("activeMenu", "furniture");
        return "furniture/list";
    }
}
