package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.common.Result;
import com.cloths.management.entity.ProductionProgress;
import com.cloths.management.service.ProductionProgressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/progress")
public class ProductionProgressController {
    
    @Autowired
    private ProductionProgressService progressService;
    
    @GetMapping("/page")
    public Result<Page<ProductionProgress>> pageProgress(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) String status) {
        Page<ProductionProgress> page = progressService.pageProgress(pageNum, pageSize, orderId, status);
        return Result.success(page);
    }
    
    @GetMapping("/order/{orderId}")
    public Result<List<ProductionProgress>> listByOrderId(@PathVariable Long orderId) {
        List<ProductionProgress> list = progressService.listByOrderId(orderId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    public Result<ProductionProgress> getById(@PathVariable Long id) {
        ProductionProgress progress = progressService.getById(id);
        return Result.success(progress);
    }
    
    @PostMapping
    public Result<Boolean> save(@RequestBody ProductionProgress progress) {
        if (progress.getCompletedQuantity() == null) {
            progress.setCompletedQuantity(0);
        }
        if (progress.getStatus() == null) {
            progress.setStatus("PENDING");
        }
        boolean saved = progressService.save(progress);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductionProgress progress) {
        boolean updated = progressService.updateById(progress);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam String status) {
        boolean updated = progressService.updateStatus(id, status);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/start")
    public Result<Boolean> startProcess(@PathVariable Long id) {
        boolean updated = progressService.startProcess(id);
        return updated ? Result.success(updated) : Result.error("开始失败");
    }
    
    @PutMapping("/{id}/complete")
    public Result<Boolean> completeProcess(@PathVariable Long id) {
        boolean updated = progressService.completeProcess(id);
        return updated ? Result.success(updated) : Result.error("完成失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = progressService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
