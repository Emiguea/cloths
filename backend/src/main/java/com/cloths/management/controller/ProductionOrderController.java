package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.common.Result;
import com.cloths.management.entity.ProductionOrder;
import com.cloths.management.service.ProductionOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class ProductionOrderController {
    
    @Autowired
    private ProductionOrderService orderService;
    
    @GetMapping("/page")
    public Result<Page<ProductionOrder>> pageOrders(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) String productName,
            @RequestParam(required = false) String status) {
        Page<ProductionOrder> page = orderService.pageOrders(pageNum, pageSize, orderNo, productName, status);
        return Result.success(page);
    }
    
    @GetMapping("/{id}")
    public Result<ProductionOrder> getById(@PathVariable Long id) {
        ProductionOrder order = orderService.getById(id);
        return Result.success(order);
    }
    
    @GetMapping("/generateNo")
    public Result<String> generateOrderNo() {
        String orderNo = orderService.generateOrderNo();
        return Result.success(orderNo);
    }
    
    @PostMapping
    public Result<Boolean> save(@RequestBody ProductionOrder order) {
        if (order.getOrderNo() == null || order.getOrderNo().isEmpty()) {
            order.setOrderNo(orderService.generateOrderNo());
        }
        if (order.getCompletedQuantity() == null) {
            order.setCompletedQuantity(0);
        }
        if (order.getStatus() == null) {
            order.setStatus("PENDING");
        }
        if (order.getPriority() == null) {
            order.setPriority(1);
        }
        boolean saved = orderService.save(order);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    public Result<Boolean> update(@RequestBody ProductionOrder order) {
        boolean updated = orderService.updateById(order);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/status")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam String status) {
        boolean updated = orderService.updateStatus(id, status);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    public Result<Boolean> delete(@PathVariable Long id) {
        boolean deleted = orderService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
    
    @PostMapping("/batchDelete")
    public Result<Boolean> batchDelete(@RequestBody List<Long> ids) {
        boolean deleted = orderService.removeByIds(ids);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
