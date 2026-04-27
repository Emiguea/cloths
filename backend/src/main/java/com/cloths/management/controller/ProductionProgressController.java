package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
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
    @RequiresPermission("progress:query")
    @OperationLog(module = "进度管理", operationType = "QUERY", businessType = "ProductionProgress")
    public Result<Page<ProductionProgress>> pageProgress(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) String status) {
        Page<ProductionProgress> page = progressService.pageProgress(pageNum, pageSize, orderId, status);
        return Result.success(page);
    }
    
    @GetMapping("/order/{orderId}")
    @RequiresPermission("progress:query")
    @OperationLog(module = "进度管理", operationType = "QUERY", businessType = "ProductionProgress")
    public Result<List<ProductionProgress>> listByOrderId(@PathVariable Long orderId) {
        List<ProductionProgress> list = progressService.listByOrderId(orderId);
        return Result.success(list);
    }
    
    @GetMapping("/{id}")
    @RequiresPermission("progress:query")
    @OperationLog(module = "进度管理", operationType = "QUERY", businessType = "ProductionProgress")
    public Result<ProductionProgress> getById(@PathVariable Long id) {
        ProductionProgress progress = progressService.getById(id);
        return Result.success(progress);
    }
    
    @PostMapping
    @RequiresPermission("progress:create")
    @OperationLog(module = "进度管理", operationType = "CREATE", businessType = "ProductionProgress")
    public Result<Boolean> save(@RequestBody ProductionProgress progress) {
        if (progress.getProcessName() != null) {
            UserContext.setBusinessName("工序名称: " + progress.getProcessName() + ", 订单ID: " + progress.getOrderId());
        }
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
    @RequiresPermission("progress:start")
    @OperationLog(module = "进度管理", operationType = "UPDATE", businessType = "ProductionProgress")
    public Result<Boolean> update(@RequestBody ProductionProgress progress) {
        if (progress.getProcessName() != null) {
            UserContext.setBusinessName("工序名称: " + progress.getProcessName() + ", 订单ID: " + progress.getOrderId());
        }
        boolean updated = progressService.updateById(progress);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/status")
    @RequiresPermission("progress:start")
    @OperationLog(module = "进度管理", operationType = "UPDATE", businessType = "ProductionProgress")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam String status) {
        ProductionProgress progress = progressService.getById(id);
        if (progress != null) {
            UserContext.setBusinessName("工序名称: " + progress.getProcessName() + ", 状态更新为: " + status);
        }
        boolean updated = progressService.updateStatus(id, status);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/start")
    @RequiresPermission("progress:start")
    @OperationLog(module = "进度管理", operationType = "UPDATE", businessType = "ProductionProgress")
    public Result<Boolean> startProcess(@PathVariable Long id) {
        ProductionProgress progress = progressService.getById(id);
        if (progress != null) {
            UserContext.setBusinessName("开始工序: " + progress.getProcessName() + ", 订单ID: " + progress.getOrderId());
        }
        boolean updated = progressService.startProcess(id);
        return updated ? Result.success(updated) : Result.error("开始失败");
    }
    
    @PutMapping("/{id}/complete")
    @RequiresPermission("progress:complete")
    @OperationLog(module = "进度管理", operationType = "UPDATE", businessType = "ProductionProgress")
    public Result<Boolean> completeProcess(@PathVariable Long id) {
        ProductionProgress progress = progressService.getById(id);
        if (progress != null) {
            UserContext.setBusinessName("完成工序: " + progress.getProcessName() + ", 订单ID: " + progress.getOrderId());
        }
        boolean updated = progressService.completeProcess(id);
        return updated ? Result.success(updated) : Result.error("完成失败");
    }
    
    @DeleteMapping("/{id}")
    @RequiresPermission("progress:delete")
    @OperationLog(module = "进度管理", operationType = "DELETE", businessType = "ProductionProgress")
    public Result<Boolean> delete(@PathVariable Long id) {
        ProductionProgress progress = progressService.getById(id);
        if (progress != null) {
            UserContext.setBusinessName("删除工序: " + progress.getProcessName() + ", 订单ID: " + progress.getOrderId());
        }
        boolean deleted = progressService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
