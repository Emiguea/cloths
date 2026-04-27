package com.cloths.management.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.ProductionProgress;
import com.cloths.management.entity.ProductionRecord;
import com.cloths.management.mapper.ProductionRecordMapper;
import com.cloths.management.service.ProductionOrderService;
import com.cloths.management.service.ProductionProgressService;
import com.cloths.management.service.ProductionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ProductionRecordServiceImpl extends ServiceImpl<ProductionRecordMapper, ProductionRecord> implements ProductionRecordService {
    
    @Autowired
    private ProductionProgressService progressService;
    
    @Autowired
    private ProductionOrderService orderService;
    
    @Override
    public Page<ProductionRecord> pageRecords(Integer pageNum, Integer pageSize, Long orderId, LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<ProductionRecord> wrapper = new LambdaQueryWrapper<>();
        if (orderId != null) {
            wrapper.eq(ProductionRecord::getOrderId, orderId);
        }
        if (startDate != null) {
            wrapper.ge(ProductionRecord::getRecordDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(ProductionRecord::getRecordDate, endDate);
        }
        wrapper.orderByDesc(ProductionRecord::getRecordDate);
        wrapper.orderByDesc(ProductionRecord::getCreateTime);
        
        Page<ProductionRecord> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addRecord(ProductionRecord record) {
        boolean saved = this.save(record);
        if (!saved) {
            return false;
        }
        
        if (record.getProcessId() != null) {
            progressService.updateCompletedQuantity(record.getProcessId(), record.getQuantity());
        }
        
        if (record.getOrderId() != null) {
            List<ProductionProgress> progresses = progressService.listByOrderId(record.getOrderId());
            boolean allCompleted = progresses.stream()
                    .allMatch(p -> "COMPLETED".equals(p.getStatus()));
            if (allCompleted) {
                orderService.updateStatus(record.getOrderId(), "COMPLETED");
            }
        }
        
        return true;
    }
    
    @Override
    public List<Map<String, Object>> getDailyStatistics(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<ProductionRecord> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(ProductionRecord::getRecordDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(ProductionRecord::getRecordDate, endDate);
        }
        wrapper.orderByAsc(ProductionRecord::getRecordDate);
        
        List<ProductionRecord> records = this.list(wrapper);
        
        Map<LocalDate, Integer> dateMap = new HashMap<>();
        for (ProductionRecord record : records) {
            LocalDate date = record.getRecordDate();
            dateMap.put(date, dateMap.getOrDefault(date, 0) + record.getQuantity());
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<LocalDate, Integer> entry : dateMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("recordDate", entry.getKey());
            item.put("totalQuantity", entry.getValue());
            result.add(item);
        }
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getOrderStatistics(Long orderId) {
        LambdaQueryWrapper<ProductionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductionRecord::getOrderId, orderId);
        wrapper.orderByAsc(ProductionRecord::getRecordDate);
        
        List<ProductionRecord> records = this.list(wrapper);
        
        Map<LocalDate, Integer> dateMap = new HashMap<>();
        for (ProductionRecord record : records) {
            LocalDate date = record.getRecordDate();
            dateMap.put(date, dateMap.getOrDefault(date, 0) + record.getQuantity());
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<LocalDate, Integer> entry : dateMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("recordDate", entry.getKey());
            item.put("totalQuantity", entry.getValue());
            result.add(item);
        }
        
        return result;
    }
    
    @Override
    public List<Map<String, Object>> getWorkerStatistics(LocalDate startDate, LocalDate endDate) {
        LambdaQueryWrapper<ProductionRecord> wrapper = new LambdaQueryWrapper<>();
        if (startDate != null) {
            wrapper.ge(ProductionRecord::getRecordDate, startDate);
        }
        if (endDate != null) {
            wrapper.le(ProductionRecord::getRecordDate, endDate);
        }
        wrapper.isNotNull(ProductionRecord::getWorkerName);
        
        List<ProductionRecord> records = this.list(wrapper);
        
        Map<String, Integer> workerMap = new HashMap<>();
        for (ProductionRecord record : records) {
            String worker = record.getWorkerName();
            if (worker != null && !worker.isEmpty()) {
                workerMap.put(worker, workerMap.getOrDefault(worker, 0) + record.getQuantity());
            }
        }
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<String, Integer> entry : workerMap.entrySet()) {
            Map<String, Object> item = new HashMap<>();
            item.put("workerName", entry.getKey());
            item.put("totalQuantity", entry.getValue());
            result.add(item);
        }
        
        return result;
    }
}
