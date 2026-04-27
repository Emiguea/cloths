package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.QualityInspection;
import com.cloths.management.service.QualityInspectionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/quality-inspections")
public class QualityInspectionController {
    
    @Autowired
    private QualityInspectionService qualityInspectionService;
    
    @GetMapping("/page")
    @RequiresPermission("quality:inspection")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "QualityInspection")
    public Result<Page<QualityInspection>> pageInspections(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String batchNo,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) String result) {
        Page<QualityInspection> page = qualityInspectionService.pageInspections(pageNum, pageSize, batchNo, orderId, result);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    @RequiresPermission("quality:inspection")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "QualityInspection")
    public Result<QualityInspection> getById(@PathVariable Long id) {
        QualityInspection inspection = qualityInspectionService.getById(id);
        return Result.success(inspection);
    }
    
    @GetMapping("/batch/{batchNo}")
    @RequiresPermission("quality:inspection")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "QualityInspection")
    public Result<List<QualityInspection>> getByBatchNo(@PathVariable String batchNo) {
        List<QualityInspection> inspections = qualityInspectionService.getByBatchNo(batchNo);
        return Result.success(inspections);
    }
    
    @PostMapping
    @RequiresPermission("quality:inspection")
    @OperationLog(module = "质检追溯", operationType = "CREATE", businessType = "QualityInspection")
    public Result<Boolean> save(@RequestBody QualityInspection inspection) {
        if (inspection.getBatchNo() != null) {
            UserContext.setBusinessName("质检记录: 批次号 " + inspection.getBatchNo());
        }
        boolean saved = qualityInspectionService.save(inspection);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    @RequiresPermission("quality:inspection")
    @OperationLog(module = "质检追溯", operationType = "UPDATE", businessType = "QualityInspection")
    public Result<Boolean> update(@RequestBody QualityInspection inspection) {
        if (inspection.getBatchNo() != null) {
            UserContext.setBusinessName("修改质检记录: 批次号 " + inspection.getBatchNo());
        }
        boolean updated = qualityInspectionService.updateById(inspection);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @RequiresPermission("quality:inspection")
    @OperationLog(module = "质检追溯", operationType = "DELETE", businessType = "QualityInspection")
    public Result<Boolean> delete(@PathVariable Long id) {
        QualityInspection inspection = qualityInspectionService.getById(id);
        if (inspection != null) {
            UserContext.setBusinessName("删除质检记录: 批次号 " + inspection.getBatchNo());
        }
        boolean deleted = qualityInspectionService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
