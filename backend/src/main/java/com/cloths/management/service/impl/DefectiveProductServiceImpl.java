package com.cloths.management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.DefectiveProduct;
import com.cloths.management.entity.ProductionOrder;
import com.cloths.management.entity.ProductionProgress;
import com.cloths.management.entity.QualityInspection;
import com.cloths.management.mapper.DefectiveProductMapper;
import com.cloths.management.service.DefectiveProductService;
import com.cloths.management.service.ProductionOrderService;
import com.cloths.management.service.ProductionProgressService;
import com.cloths.management.service.QualityInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class DefectiveProductServiceImpl extends ServiceImpl<DefectiveProductMapper, DefectiveProduct> implements DefectiveProductService {
    
    @Autowired
    private QualityInspectionService inspectionService;
    
    @Autowired
    private ProductionOrderService orderService;
    
    @Autowired
    private ProductionProgressService progressService;
    
    @Override
    public Page<DefectiveProduct> pageDefectives(Integer pageNum, Integer pageSize, String batchNo, String workerCode, String defectiveReason) {
        LambdaQueryWrapper<DefectiveProduct> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(batchNo)) {
            wrapper.like(DefectiveProduct::getBatchNo, batchNo);
        }
        if (StrUtil.isNotBlank(workerCode)) {
            wrapper.like(DefectiveProduct::getWorkerCode, workerCode)
                    .or().like(DefectiveProduct::getWorkerName, workerCode);
        }
        if (StrUtil.isNotBlank(defectiveReason)) {
            wrapper.like(DefectiveProduct::getDefectiveReason, defectiveReason);
        }
        wrapper.orderByDesc(DefectiveProduct::getCreateTime);
        
        Page<DefectiveProduct> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    public List<DefectiveProduct> getByBatchNo(String batchNo) {
        LambdaQueryWrapper<DefectiveProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectiveProduct::getBatchNo, batchNo);
        wrapper.orderByDesc(DefectiveProduct::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    public List<DefectiveProduct> getByWorker(String workerCode) {
        LambdaQueryWrapper<DefectiveProduct> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DefectiveProduct::getWorkerCode, workerCode)
                .or().eq(DefectiveProduct::getWorkerName, workerCode);
        wrapper.orderByDesc(DefectiveProduct::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    public List<Map<String, Object>> getTraceByBatchNo(String batchNo) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<DefectiveProduct> defectives = getByBatchNo(batchNo);
        
        for (DefectiveProduct defective : defectives) {
            Map<String, Object> traceItem = new HashMap<>();
            traceItem.put("defective", defective);
            
            if (defective.getInspectionId() != null) {
                QualityInspection inspection = inspectionService.getById(defective.getInspectionId());
                traceItem.put("inspection", inspection);
            }
            
            if (defective.getOrderId() != null) {
                ProductionOrder order = orderService.getById(defective.getOrderId());
                traceItem.put("order", order);
            }
            
            if (defective.getProgressId() != null) {
                ProductionProgress progress = progressService.getById(defective.getProgressId());
                traceItem.put("progress", progress);
            }
            
            result.add(traceItem);
        }
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getTraceByWorker(String workerCode) {
        List<Map<String, Object>> result = new ArrayList<>();
        
        List<DefectiveProduct> defectives = getByWorker(workerCode);
        
        for (DefectiveProduct defective : defectives) {
            Map<String, Object> traceItem = new HashMap<>();
            traceItem.put("defective", defective);
            
            if (defective.getInspectionId() != null) {
                QualityInspection inspection = inspectionService.getById(defective.getInspectionId());
                traceItem.put("inspection", inspection);
            }
            
            if (defective.getOrderId() != null) {
                ProductionOrder order = orderService.getById(defective.getOrderId());
                traceItem.put("order", order);
            }
            
            if (defective.getProgressId() != null) {
                ProductionProgress progress = progressService.getById(defective.getProgressId());
                traceItem.put("progress", progress);
            }
            
            result.add(traceItem);
        }
        
        return result;
    }
    
    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        LambdaQueryWrapper<DefectiveProduct> wrapper = new LambdaQueryWrapper<>();
        List<DefectiveProduct> allDefectives = this.list(wrapper);
        
        stats.put("totalDefective", allDefectives.size());
        
        int totalQuantity = allDefectives.stream()
                .mapToInt(d -> d.getDefectiveQuantity() != null ? d.getDefectiveQuantity() : 0)
                .sum();
        stats.put("totalDefectiveQuantity", totalQuantity);
        
        Map<String, Long> reasonCount = allDefectives.stream()
                .filter(d -> StrUtil.isNotBlank(d.getDefectiveReason()))
                .collect(Collectors.groupingBy(DefectiveProduct::getDefectiveReason, Collectors.counting()));
        stats.put("reasonStatistics", reasonCount);
        
        Map<String, Long> workerCount = allDefectives.stream()
                .filter(d -> StrUtil.isNotBlank(d.getWorkerName()))
                .collect(Collectors.groupingBy(DefectiveProduct::getWorkerName, Collectors.counting()));
        stats.put("workerStatistics", workerCount);
        
        Map<String, Long> processCount = allDefectives.stream()
                .filter(d -> StrUtil.isNotBlank(d.getProcessName()))
                .collect(Collectors.groupingBy(DefectiveProduct::getProcessName, Collectors.counting()));
        stats.put("processStatistics", processCount);
        
        return stats;
    }
}
