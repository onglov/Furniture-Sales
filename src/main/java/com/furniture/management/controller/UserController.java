package com.furniture.management.controller;

import com.furniture.management.entity.User;
import com.furniture.management.service.RoleService;
import com.furniture.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private RoleService roleService;

    @GetMapping
    public String listUsers(Model model) {
        List<User> users = userService.getAll();
        model.addAttribute("users", users);
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 用户管理");
        model.addAttribute("pageTitle", "用户管理");
        model.addAttribute("activeMenu", "user");
        return "users/list";
    }

    @GetMapping("/create")
    public String createUserForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("allRoles", roleService.getAll());
        model.addAttribute("selectedRoleIds", Collections.emptyList());
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 创建用户");
        model.addAttribute("pageTitle", "创建用户");
        model.addAttribute("activeMenu", "user");
        return "users/form";
    }

    @PostMapping
    public String saveUser(@ModelAttribute User user,
                           @RequestParam(value = "roleIds", required = false) List<Long> roleIds) {
        if (user.getId() == null) {
            userService.create(user);
        } else {
            userService.update(user);
        }
        userService.assignRoles(user.getId(), roleIds);
        return "redirect:/user";
    }

    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        User user = userService.getById(id);
        if (user == null) {
            // 当用户不存在时，返回一个默认的空用户对象，避免模板渲染null对象导致500错误
            user = new User();
            user.setId(0L);
            user.setUsername("");
            user.setEmail("");
            user.setPhone("");
            user.setStatus(0);
            user.setCreateTime(System.currentTimeMillis());
            user.setUpdateTime(System.currentTimeMillis());
            user.setRoles(new java.util.ArrayList<>());
        }
        model.addAttribute("user", user);
        model.addAttribute("allRoles", roleService.getAll());
        List<Long> selectedRoleIds = user.getRoles() == null
            ? Collections.emptyList()
            : user.getRoles().stream().map(role -> role.getId()).collect(Collectors.toList());
        model.addAttribute("selectedRoleIds", selectedRoleIds);
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 编辑用户");
        model.addAttribute("pageTitle", "编辑用户");
        model.addAttribute("activeMenu", "user");
        return "users/form";
    }

    @PostMapping("/delete/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.delete(id);
        return "redirect:/user";
    }

    @GetMapping("/detail/{id}")
    public String userDetail(@PathVariable Long id, Model model) {
        User user = userService.getById(id);
        if (user == null) {
            // 当用户不存在时，返回一个默认的空用户对象，避免模板渲染null对象导致500错误
            user = new User();
            user.setId(0L);
            user.setUsername("");
            user.setEmail("");
            user.setPhone("");
            user.setStatus(0);
            user.setCreateTime(System.currentTimeMillis());
            user.setUpdateTime(System.currentTimeMillis());
            user.setRoles(new java.util.ArrayList<>());
        }
        model.addAttribute("user", user);
        // 添加模板属性
        model.addAttribute("title", "家具销售管理系统 - 用户详情");
        model.addAttribute("pageTitle", "用户详情");
        model.addAttribute("activeMenu", "user");
        return "users/detail";
    }
}
