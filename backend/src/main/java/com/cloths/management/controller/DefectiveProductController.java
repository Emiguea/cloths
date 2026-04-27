package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.DefectiveProduct;
import com.cloths.management.service.DefectiveProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/defective-products")
public class DefectiveProductController {
    
    @Autowired
    private DefectiveProductService defectiveProductService;
    
    @GetMapping("/page")
    @RequiresPermission("quality:defective")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "DefectiveProduct")
    public Result<Page<DefectiveProduct>> pageDefectives(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String batchNo,
            @RequestParam(required = false) String workerCode,
            @RequestParam(required = false) String defectiveReason) {
        Page<DefectiveProduct> page = defectiveProductService.pageDefectives(pageNum, pageSize, batchNo, workerCode, defectiveReason);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    @RequiresPermission("quality:defective")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "DefectiveProduct")
    public Result<DefectiveProduct> getById(@PathVariable Long id) {
        DefectiveProduct defective = defectiveProductService.getById(id);
        return Result.success(defective);
    }
    
    @GetMapping("/batch/{batchNo}")
    @RequiresPermission("quality:trace")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "DefectiveProduct")
    public Result<List<DefectiveProduct>> getByBatchNo(@PathVariable String batchNo) {
        List<DefectiveProduct> defectives = defectiveProductService.getByBatchNo(batchNo);
        return Result.success(defectives);
    }
    
    @GetMapping("/worker/{workerCode}")
    @RequiresPermission("quality:trace")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "DefectiveProduct")
    public Result<List<DefectiveProduct>> getByWorker(@PathVariable String workerCode) {
        List<DefectiveProduct> defectives = defectiveProductService.getByWorker(workerCode);
        return Result.success(defectives);
    }
    
    @GetMapping("/trace/batch/{batchNo}")
    @RequiresPermission("quality:trace")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "DefectiveProduct")
    public Result<List<Map<String, Object>>> getTraceByBatchNo(@PathVariable String batchNo) {
        List<Map<String, Object>> trace = defectiveProductService.getTraceByBatchNo(batchNo);
        return Result.success(trace);
    }
    
    @GetMapping("/trace/worker/{workerCode}")
    @RequiresPermission("quality:trace")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "DefectiveProduct")
    public Result<List<Map<String, Object>>> getTraceByWorker(@PathVariable String workerCode) {
        List<Map<String, Object>> trace = defectiveProductService.getTraceByWorker(workerCode);
        return Result.success(trace);
    }
    
    @GetMapping("/statistics")
    @RequiresPermission("quality:defective")
    @OperationLog(module = "质检追溯", operationType = "QUERY", businessType = "DefectiveProduct")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> stats = defectiveProductService.getStatistics();
        return Result.success(stats);
    }
    
    @PostMapping
    @RequiresPermission("quality:defective")
    @OperationLog(module = "质检追溯", operationType = "CREATE", businessType = "DefectiveProduct")
    public Result<Boolean> save(@RequestBody DefectiveProduct defective) {
        if (defective.getBatchNo() != null) {
            UserContext.setBusinessName("不合格品记录: 批次号 " + defective.getBatchNo() + ", 原因: " + defective.getDefectiveReason());
        }
        boolean saved = defectiveProductService.save(defective);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    @RequiresPermission("quality:defective")
    @OperationLog(module = "质检追溯", operationType = "UPDATE", businessType = "DefectiveProduct")
    public Result<Boolean> update(@RequestBody DefectiveProduct defective) {
        if (defective.getBatchNo() != null) {
            UserContext.setBusinessName("修改不合格品记录: 批次号 " + defective.getBatchNo());
        }
        boolean updated = defectiveProductService.updateById(defective);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @RequiresPermission("quality:defective")
    @OperationLog(module = "质检追溯", operationType = "DELETE", businessType = "DefectiveProduct")
    public Result<Boolean> delete(@PathVariable Long id) {
        DefectiveProduct defective = defectiveProductService.getById(id);
        if (defective != null) {
            UserContext.setBusinessName("删除不合格品记录: 批次号 " + defective.getBatchNo() + ", 员工: " + defective.getWorkerName());
        }
        boolean deleted = defectiveProductService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
