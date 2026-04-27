package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.common.Result;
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
    public Result<ProductionRecord> getById(@PathVariable Long id) {
        ProductionRecord record = recordService.getById(id);
        return Result.success(record);
    }
    
    @PostMapping
    public Result<Boolean> save(@RequestBody ProductionRecord record) {
        if (record.getRecordDate() == null) {
            record.setRecordDate(LocalDate.now());
        }
        boolean saved = recordService.addRecord(record);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductionRecord record) {
        boolean updated = recordService.updateById(record);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = recordService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
    
    @GetMapping("/statistics/daily")
    public Result<List<Map<String, Object>>> getDailyStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Map<String, Object>> statistics = recordService.getDailyStatistics(startDate, endDate);
        return Result.success(statistics);
    }
    
    @GetMapping("/statistics/order/{orderId}")
    public Result<List<Map<String, Object>>> getOrderStatistics(@PathVariable Long orderId) {
        List<Map<String, Object>> statistics = recordService.getOrderStatistics(orderId);
        return Result.success(statistics);
    }
    
    @GetMapping("/statistics/worker")
    public Result<List<Map<String, Object>>> getWorkerStatistics(
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDate endDate) {
        List<Map<String, Object>> statistics = recordService.getWorkerStatistics(startDate, endDate);
        return Result.success(statistics);
    }
}
