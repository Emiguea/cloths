package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.QualityInspection;

import java.util.List;

public interface QualityInspectionService extends IService<QualityInspection> {
    
    Page<QualityInspection> pageInspections(Integer pageNum, Integer pageSize, String batchNo, Long orderId, String result);
    
    List<QualityInspection> getByBatchNo(String batchNo);
    
    List<QualityInspection> getByWorker(String workerCode);
    
    QualityInspection getWithDefectives(Long id);
}
