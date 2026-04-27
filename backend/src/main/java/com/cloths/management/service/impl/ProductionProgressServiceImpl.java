package com.cloths.management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.ProductionProgress;
import com.cloths.management.mapper.ProductionProgressMapper;
import com.cloths.management.service.ProductionProgressService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductionProgressServiceImpl extends ServiceImpl<ProductionProgressMapper, ProductionProgress> implements ProductionProgressService {
    
    @Override
    public List<ProductionProgress> listByOrderId(Long orderId) {
        LambdaQueryWrapper<ProductionProgress> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductionProgress::getOrderId, orderId);
        wrapper.orderByAsc(ProductionProgress::getProcessOrder);
        return this.list(wrapper);
    }
    
    @Override
    public Page<ProductionProgress> pageProgress(Integer pageNum, Integer pageSize, Long orderId, String status) {
        LambdaQueryWrapper<ProductionProgress> wrapper = new LambdaQueryWrapper<>();
        if (orderId != null) {
            wrapper.eq(ProductionProgress::getOrderId, orderId);
        }
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(ProductionProgress::getStatus, status);
        }
        wrapper.orderByAsc(ProductionProgress::getProcessOrder);
        wrapper.orderByDesc(ProductionProgress::getCreateTime);
        
        Page<ProductionProgress> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long progressId, String status) {
        ProductionProgress progress = this.getById(progressId);
        if (progress == null) {
            return false;
        }
        progress.setStatus(status);
        return this.updateById(progress);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCompletedQuantity(Long progressId, Integer quantity) {
        ProductionProgress progress = this.getById(progressId);
        if (progress == null) {
            return false;
        }
        progress.setCompletedQuantity(progress.getCompletedQuantity() + quantity);
        
        if (progress.getCompletedQuantity() >= progress.getPlannedQuantity()) {
            progress.setStatus("COMPLETED");
            progress.setEndTime(LocalDateTime.now());
        }
        
        return this.updateById(progress);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean startProcess(Long progressId) {
        ProductionProgress progress = this.getById(progressId);
        if (progress == null) {
            return false;
        }
        progress.setStatus("IN_PROGRESS");
        progress.setStartTime(LocalDateTime.now());
        return this.updateById(progress);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean completeProcess(Long progressId) {
        ProductionProgress progress = this.getById(progressId);
        if (progress == null) {
            return false;
        }
        progress.setStatus("COMPLETED");
        progress.setCompletedQuantity(progress.getPlannedQuantity());
        progress.setEndTime(LocalDateTime.now());
        return this.updateById(progress);
    }
}
