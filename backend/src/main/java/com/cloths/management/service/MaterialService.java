package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.Material;

import java.util.List;

public interface MaterialService extends IService<Material> {
    Page<Material> pageMaterials(Integer pageNum, Integer pageSize, String materialName, String category);
    List<Material> listByCategory(String category);
    boolean updateStock(Long materialId, java.math.BigDecimal quantity);
}
