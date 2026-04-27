package com.cloths.management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.QualityInspection;
import com.cloths.management.mapper.QualityInspectionMapper;
import com.cloths.management.service.QualityInspectionService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QualityInspectionServiceImpl extends ServiceImpl<QualityInspectionMapper, QualityInspection> implements QualityInspectionService {
    
    @Override
    public Page<QualityInspection> pageInspections(Integer pageNum, Integer pageSize, String batchNo, Long orderId, String result) {
        LambdaQueryWrapper<QualityInspection> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(batchNo)) {
            wrapper.like(QualityInspection::getBatchNo, batchNo);
        }
        if (orderId != null) {
            wrapper.eq(QualityInspection::getOrderId, orderId);
        }
        if (StrUtil.isNotBlank(result)) {
            wrapper.eq(QualityInspection::getInspectionResult, result);
        }
        wrapper.orderByDesc(QualityInspection::getCreateTime);
        
        Page<QualityInspection> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    public List<QualityInspection> getByBatchNo(String batchNo) {
        LambdaQueryWrapper<QualityInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityInspection::getBatchNo, batchNo);
        wrapper.orderByDesc(QualityInspection::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    public List<QualityInspection> getByWorker(String workerCode) {
        LambdaQueryWrapper<QualityInspection> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(QualityInspection::getInspectorCode, workerCode)
                .or().eq(QualityInspection::getInspectorName, workerCode);
        wrapper.orderByDesc(QualityInspection::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    public QualityInspection getWithDefectives(Long id) {
        return this.getById(id);
    }
}
