package com.furniture.management.service.impl;

import com.furniture.management.entity.User;
import com.furniture.management.mapper.UserMapper;
import com.furniture.management.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public User getById(Long id) {
        try {
            return userMapper.selectById(id);
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get user by id: " + e.getMessage());
            return null;
        }
    }

    @Override
    public User getByUsername(String username) {
        try {
            User user = userMapper.selectByUsername(username);
            return user;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get user by username: " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<User> getAll() {
        try {
            List<User> users = userMapper.selectAll();
            
            // 确保每个用户都有非空的roles列表
            for (User user : users) {
                if (user.getRoles() == null) {
                    user.setRoles(new ArrayList<>());
                }
            }
            return users;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get users from database: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    @Override
    public List<User> getByRoleId(Long roleId) {
        try {
            return userMapper.selectByRoleId(roleId);
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get users by roleId: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public boolean create(User user) {
        try {
            long currentTime = System.currentTimeMillis();
            user.setPassword(passwordEncoder.encode(user.getPassword()));
            user.setCreateTime(currentTime);
            user.setUpdateTime(currentTime);
            user.setStatus(1); // 默认启用状态
            return userMapper.insert(user) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to create user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public boolean update(User user) {
        try {
            if (user.getPassword() != null && !user.getPassword().isEmpty()) {
                user.setPassword(passwordEncoder.encode(user.getPassword()));
            }
            user.setUpdateTime(System.currentTimeMillis());
            return userMapper.update(user) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to update user: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public boolean delete(Long id) {
        try {
            return userMapper.delete(id) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to delete user: " + e.getMessage());
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true)
    })
    public boolean assignRoles(Long userId, List<Long> roleIds) {
        try {
            userMapper.deleteRoles(userId);
            if (roleIds == null || roleIds.isEmpty()) {
                return true;
            }
            return userMapper.assignRoles(userId, roleIds) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to assign roles: " + e.getMessage());
            return false;
        }
    }
}
