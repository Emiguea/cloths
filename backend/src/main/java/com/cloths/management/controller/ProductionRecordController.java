package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.ProductionRecord;
import com.cloths.management.service.ProductionRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/records")
public class ProductionRecordController {
    
    @Autowired
    private ProductionRecordService recordService;
    
    @GetMapping("/page")
    @RequiresPermission("progress:report")
    @OperationLog(module = "产量记录", operationType = "QUERY", businessType = "ProductionRecord")
    public Result<Page<ProductionRecord>> pageRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        Page<ProductionRecord> page = recordService.pageRecords(pageNum, pageSize, orderId, startDate, endDate);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    @RequiresPermission("progress:report")
    @OperationLog(module = "产量记录", operationType = "QUERY", businessType = "ProductionRecord")
    public Result<ProductionRecord> getById(@PathVariable Long id) {
        ProductionRecord record = recordService.getById(id);
        return Result.success(record);
    }
    
    @PostMapping
    @RequiresPermission("progress:report")
    @OperationLog(module = "产量记录", operationType = "CREATE", businessType = "ProductionRecord")
    public Result<Boolean> save(@RequestBody ProductionRecord record) {
        if (record.getWorkerName() != null) {
            UserContext.setBusinessName("产量报工: 订单ID " + record.getOrderId() + ", 产量 " + record.getQuantity() + " 件, 操作人员: " + record.getWorkerName());
        }
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }
        boolean saved = recordService.addRecord(record);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    @RequiresPermission("progress:report")
    @OperationLog(module = "产量记录", operationType = "UPDATE", businessType = "ProductionRecord")
    public Result<Boolean> update(@RequestBody ProductionRecord record) {
        if (record.getWorkerName() != null) {
            UserContext.setBusinessName("修改产量记录: 订单ID " + record.getOrderId() + ", 产量 " + record.getQuantity() + " 件");
        }
        boolean updated = recordService.updateById(record);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @RequiresPermission("progress:report")
    @OperationLog(module = "产量记录", operationType = "DELETE", businessType = "ProductionRecord")
    public Result<Boolean> delete(@PathVariable Long id) {
        ProductionRecord record = recordService.getById(id);
        if (record != null) {
            UserContext.setBusinessName("删除产量记录: 订单ID " + record.getOrderId() + ", 产量 " + record.getQuantity() + " 件, 操作人员: " + record.getWorkerName());
        }
        boolean deleted = recordService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
    
    @GetMapping("/statistics/daily")
    @RequiresPermission("statistics:query")
    @OperationLog(module = "统计报表", operationType = "QUERY", businessType = "Statistics")
    public Result<List<Map<String, Object>>> getDailyStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Map<String, Object>> statistics = recordService.getDailyStatistics(startDate, endDate);
        return Result.success(statistics);
    }
    
    @GetMapping("/statistics/order/{orderId}")
    @RequiresPermission("statistics:query")
    @OperationLog(module = "统计报表", operationType = "QUERY", businessType = "Statistics")
    public Result<List<Map<String, Object>>> getOrderStatistics(@PathVariable Long orderId) {
        List<Map<String, Object>> statistics = recordService.getOrderStatistics(orderId);
        return Result.success(statistics);
    }
    
    @GetMapping("/statistics/worker")
    @RequiresPermission("statistics:query")
    @OperationLog(module = "统计报表", operationType = "QUERY", businessType = "Statistics")
    public Result<List<Map<String, Object>>> getWorkerStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Map<String, Object>> statistics = recordService.getWorkerStatistics(startDate, endDate);
        return Result.success(statistics);
    }
}
