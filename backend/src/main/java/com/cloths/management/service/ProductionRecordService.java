package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.ProductionRecord;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ProductionRecordService extends IService<ProductionRecord> {
    Page<ProductionRecord> pageRecords(Integer pageNum, Integer pageSize, Long orderId, LocalDate startDate, LocalDate endDate);
    boolean addRecord(ProductionRecord record);
    List<Map<String, Object>> getDailyStatistics(LocalDate startDate, LocalDate endDate);
    List<Map<String, Object>> getOrderStatistics(Long orderId);
    List<Map<String, Object>> getWorkerStatistics(LocalDate startDate, LocalDate endDate);
}
