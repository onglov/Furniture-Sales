package com.furniture.management.service.impl;

import com.furniture.management.entity.Role;
import com.furniture.management.mapper.RoleMapper;
import com.furniture.management.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    private RoleMapper roleMapper;

    @Override
    public Role getById(Long id) {
        try {
            return roleMapper.selectById(id);
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get role from database: " + e.getMessage());
            return null;
        }
    }

    @Override
    @Cacheable(value = "role", key = "'all'")
    public List<Role> getAll() {
        try {
            System.out.println("从数据库查询角色列表");
            List<Role> roles = roleMapper.selectAll();
            System.out.println("DEBUG: Roles from database: " + (roles != null ? roles.size() : "null"));
            return roles;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get roles from database: " + e.getMessage());
            e.printStackTrace();
            return new ArrayList<>(); // 返回空列表避免500错误
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true)
    })
    public boolean create(Role role) {
        try {
            return roleMapper.insert(role) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to create role in database: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true)
    })
    public boolean update(Role role) {
        try {
            return roleMapper.update(role) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to update role in database: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true)
    })
    public boolean delete(Long id) {
        try {
            return roleMapper.delete(id) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to delete role from database: " + e.getMessage());
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "role", allEntries = true),
            @CacheEvict(value = "user", allEntries = true),
            @CacheEvict(value = "permission", allEntries = true)
    })
    public boolean assignPermissions(Long roleId, List<Long> permissionIds) {
        try {
            roleMapper.deletePermissions(roleId);
            if (permissionIds == null || permissionIds.isEmpty()) {
                return true;
            }
            return roleMapper.assignPermissions(roleId, permissionIds) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to assign permissions in database: " + e.getMessage());
            return false;
        }
    }

    @Override
    @Cacheable(value = "role", key = "'user:' + #userId")
    public List<Role> getByUserId(Long userId) {
        try {
            System.out.println("从数据库查询用户角色列表");
            return roleMapper.selectByUserId(userId);
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get roles by userId from database: " + e.getMessage());
            return new ArrayList<>();
        }
    }
}
