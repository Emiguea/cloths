package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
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
    @RequiresPermission("order:query")
    @OperationLog(module = "订单管理", operationType = "QUERY", businessType = "ProductionOrder")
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
    @RequiresPermission("order:query")
    @OperationLog(module = "订单管理", operationType = "QUERY", businessType = "ProductionOrder")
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
    @RequiresPermission("order:create")
    @OperationLog(module = "订单管理", operationType = "CREATE", businessType = "ProductionOrder")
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
        if (order.getProductName() != null) {
            UserContext.setBusinessName("订单编号: " + order.getOrderNo() + ", 产品名称: " + order.getProductName());
        }
        boolean saved = orderService.save(order);
        return saved ? Result.success(saved) : Result.error("保存失败");
    }
    
    @PutMapping
    @RequiresPermission("order:update")
    @OperationLog(module = "订单管理", operationType = "UPDATE", businessType = "ProductionOrder")
    public Result<Boolean> update(@RequestBody ProductionOrder order) {
        if (order.getProductName() != null) {
            UserContext.setBusinessName("订单编号: " + order.getOrderNo() + ", 产品名称: " + order.getProductName());
        }
        boolean updated = orderService.updateById(order);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @PutMapping("/{id}/status")
    @RequiresPermission("order:status")
    @OperationLog(module = "订单管理", operationType = "UPDATE", businessType = "ProductionOrder")
    public Result<Boolean> updateStatus(@PathVariable Long id, @RequestParam String status) {
        ProductionOrder order = orderService.getById(id);
        if (order != null) {
            UserContext.setBusinessName("订单编号: " + order.getOrderNo() + ", 产品名称: " + order.getProductName());
        }
        boolean updated = orderService.updateStatus(id, status);
        return updated ? Result.success(updated) : Result.error("更新失败");
    }
    
    @DeleteMapping("/{id}")
    @RequiresPermission("order:delete")
    @OperationLog(module = "订单管理", operationType = "DELETE", businessType = "ProductionOrder")
    public Result<Boolean> delete(@PathVariable Long id) {
        ProductionOrder order = orderService.getById(id);
        if (order != null) {
            UserContext.setBusinessName("订单编号: " + order.getOrderNo() + ", 产品名称: " + order.getProductName());
        }
        boolean deleted = orderService.removeById(id);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
    
    @PostMapping("/batchDelete")
    @RequiresPermission("order:delete")
    @OperationLog(module = "订单管理", operationType = "DELETE", businessType = "ProductionOrder")
    public Result<Boolean> batchDelete(@RequestBody List<Long> ids) {
        UserContext.setBusinessName("批量删除订单, 数量: " + ids.size() + " 个");
        boolean deleted = orderService.removeByIds(ids);
        return deleted ? Result.success(deleted) : Result.error("删除失败");
    }
}
