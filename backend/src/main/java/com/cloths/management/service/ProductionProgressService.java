package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.ProductionProgress;

import java.util.List;

public interface ProductionProgressService extends IService<ProductionProgress> {
    List<ProductionProgress> listByOrderId(Long orderId);
    Page<ProductionProgress> pageProgress(Integer pageNum, Integer pageSize, Long orderId, String status);
    boolean updateStatus(Long progressId, String status);
    boolean updateCompletedQuantity(Long progressId, Integer quantity);
    boolean startProcess(Long progressId);
    boolean completeProcess(Long progressId);
}
