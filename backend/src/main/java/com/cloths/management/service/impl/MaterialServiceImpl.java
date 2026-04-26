package com.cloths.management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.Material;
import com.cloths.management.mapper.MaterialMapper;
import com.cloths.management.service.MaterialService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class MaterialServiceImpl extends ServiceImpl<MaterialMapper, Material> implements MaterialService {
    
    @Override
    public Page<Material> pageMaterials(Integer pageNum, Integer pageSize, String materialName, String category) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(materialName)) {
            wrapper.like(Material::getMaterialName, materialName);
        }
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Material::getCategory, category);
        }
        wrapper.orderByDesc(Material::getCreateTime);
        
        Page<Material> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    public List<Material> listByCategory(String category) {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(category)) {
            wrapper.eq(Material::getCategory, category);
        }
        wrapper.orderByDesc(Material::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStock(Long materialId, BigDecimal quantity) {
        Material material = this.getById(materialId);
        if (material == null) {
            return false;
        }
        material.setStockQuantity(material.getStockQuantity().add(quantity));
        return this.updateById(material);
    }
}
