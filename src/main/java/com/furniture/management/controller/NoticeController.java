package com.furniture.management.controller;

import com.furniture.management.entity.Announcement;
import com.furniture.management.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Controller
@RequestMapping("/notice")
public class NoticeController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping
    public String listPublishedNotices(Model model) {
        List<Announcement> announcements = announcementService.getByStatus(1);
        model.addAttribute("announcements", announcements);
        model.addAttribute("title", "家具销售管理系统 - 公告查看");
        model.addAttribute("pageTitle", "公告查看");
        model.addAttribute("activeMenu", "notice");
        return "announcements/notice-list";
    }

    @GetMapping("/detail/{id}")
    public String noticeDetail(@PathVariable Long id, Model model) {
        Announcement announcement = announcementService.getById(id);
        if (announcement == null || !Integer.valueOf(1).equals(announcement.getStatus())) {
            throw new ResponseStatusException(NOT_FOUND);
        }
        model.addAttribute("announcement", announcement);
        model.addAttribute("readonlyNotice", true);
        model.addAttribute("title", "家具销售管理系统 - 公告详情");
        model.addAttribute("pageTitle", "公告详情");
        model.addAttribute("activeMenu", "notice");
        return "announcements/detail";
    }
}
