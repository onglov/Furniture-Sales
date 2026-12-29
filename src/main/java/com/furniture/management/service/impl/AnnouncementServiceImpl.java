package com.furniture.management.service.impl;

import com.furniture.management.entity.Announcement;
import com.furniture.management.mapper.AnnouncementMapper;
import com.furniture.management.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class AnnouncementServiceImpl implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Override
    @Cacheable(value = "announcement", key = "'id:' + #id")
    public Announcement getById(Long id) {
        System.out.println("从数据库查询公告详情");
        return announcementMapper.selectById(id);
    }

    @Override
    @Cacheable(value = "announcement", key = "'all'")
    public List<Announcement> getAll() {
        try {
            System.out.println("从数据库查询公告列表");
            return announcementMapper.selectAll();
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get announcements from database: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    @Override
    @Cacheable(value = "announcement", key = "#status == 1 ? 'published' : 'status:' + #status")
    public List<Announcement> getByStatus(Integer status) {
        try {
            System.out.println("从数据库查询公告状态列表");
            if (Integer.valueOf(1).equals(status)) {
                return announcementMapper.selectActive();
            }
            List<Announcement> allAnnouncements = announcementMapper.selectAll();
            List<Announcement> filtered = new java.util.ArrayList<>();
            for (Announcement announcement : allAnnouncements) {
                if (announcement.getStatus().equals(status)) {
                    filtered.add(announcement);
                }
            }
            return filtered;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get announcements by status from database: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    @Override
    @CacheEvict(value = "announcement", allEntries = true)
    public boolean create(Announcement announcement) {
        try {
            Date now = new Date();
            announcement.setCreateTime(now);
            announcement.setUpdateTime(now);
            return announcementMapper.insert(announcement) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to create announcement: " + e.getMessage());
            return false;
        }
    }

    @Override
    @CacheEvict(value = "announcement", allEntries = true)
    public boolean update(Announcement announcement) {
        try {
            announcement.setUpdateTime(new Date());
            return announcementMapper.update(announcement) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to update announcement: " + e.getMessage());
            return false;
        }
    }

    @Override
    @CacheEvict(value = "announcement", allEntries = true)
    public boolean delete(Long id) {
        try {
            return announcementMapper.delete(id) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to delete announcement: " + e.getMessage());
            return false;
        }
    }

    @Override
    @CacheEvict(value = "announcement", allEntries = true)
    public boolean updateStatus(Long id, Integer status) {
        try {
            // 使用现有的update方法实现状态更新
            Announcement announcement = getById(id);
            if (announcement != null) {
                announcement.setStatus(status);
                return announcementMapper.update(announcement) > 0;
            }
            return false;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to update announcement status: " + e.getMessage());
            return false;
        }
    }
}
