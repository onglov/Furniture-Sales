package com.furniture.management.service.impl;

import com.furniture.management.entity.FurnitureProduct;
import com.furniture.management.mapper.FurnitureMapper;
import com.furniture.management.service.FurnitureService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FurnitureServiceImpl implements FurnitureService {

    @Autowired
    private FurnitureMapper furnitureMapper;

    @Override
    @Cacheable(value = "furniture", key = "'id:' + #id")
    public FurnitureProduct getById(Long id) {
        try {
            System.out.println("从数据库查询家具详情");
            return furnitureMapper.selectById(id);
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get furniture by id: " + e.getMessage());
            return null;
        }
    }

    @Override
    @Cacheable(value = "furniture", key = "'all'")
    public List<FurnitureProduct> getAll() {
        try {
            System.out.println("从数据库查询家具列表");
            return furnitureMapper.selectAll();
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get all furniture: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    @Override
    @Cacheable(value = "furniture", key = "'category:' + #category")
    public List<FurnitureProduct> getByCategory(String category) {
        try {
            System.out.println("从数据库查询分类家具列表");
            return furnitureMapper.selectByCategory(category);
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to get furniture by category: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    @Override
    @Cacheable(value = "furniture", key = "'search:' + #keyword")
    public List<FurnitureProduct> search(String keyword) {
        try {
            System.out.println("从数据库搜索家具");
            return furnitureMapper.search(keyword);
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to search furniture: " + e.getMessage());
            return new java.util.ArrayList<>();
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "furniture", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public boolean create(FurnitureProduct furnitureProduct) {
        try {
            long currentTime = System.currentTimeMillis();
            furnitureProduct.setCreateTime(currentTime);
            furnitureProduct.setUpdateTime(currentTime);
            furnitureProduct.setSalesVolume(0); // 初始销量为0
            furnitureProduct.setCategoryId(1L); // 设置默认分类ID，避免NOT NULL约束错误
            furnitureProduct.setImageUrl(""); // 设置默认空图片URL，避免NULL值
            return furnitureMapper.insert(furnitureProduct) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to create furniture: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "furniture", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public boolean update(FurnitureProduct furnitureProduct) {
        try {
            furnitureProduct.setUpdateTime(System.currentTimeMillis());
            if (furnitureProduct.getCategoryId() == null) {
                furnitureProduct.setCategoryId(1L); // 设置默认分类ID，避免NOT NULL约束错误
            }
            if (furnitureProduct.getImageUrl() == null) {
                furnitureProduct.setImageUrl(""); // 设置默认空图片URL，避免NULL值
            }
            return furnitureMapper.update(furnitureProduct) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to update furniture: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "furniture", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public boolean delete(Long id) {
        try {
            return furnitureMapper.delete(id) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to delete furniture: " + e.getMessage());
            return false;
        }
    }

    @Override
    @Caching(evict = {
            @CacheEvict(value = "furniture", allEntries = true),
            @CacheEvict(value = "dashboard", allEntries = true)
    })
    public boolean updateStock(Long furnitureId, Integer quantity) {
        try {
            return furnitureMapper.updateStock(furnitureId, quantity) > 0;
        } catch (Exception e) {
            System.out.println("DEBUG: Failed to update furniture stock: " + e.getMessage());
            return false;
        }
    }
}
