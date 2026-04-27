package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.DefectiveProduct;

import java.util.List;
import java.util.Map;

public interface DefectiveProductService extends IService<DefectiveProduct> {
    
    Page<DefectiveProduct> pageDefectives(Integer pageNum, Integer pageSize, String batchNo, String workerCode, String defectiveReason);
    
    List<DefectiveProduct> getByBatchNo(String batchNo);
    
    List<DefectiveProduct> getByWorker(String workerCode);
    
    List<Map<String, Object>> getTraceByBatchNo(String batchNo);
    
    List<Map<String, Object>> getTraceByWorker(String workerCode);
    
    Map<String, Object> getStatistics();
}
