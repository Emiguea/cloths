package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.InventoryAlert;
import com.cloths.management.service.InventoryAlertService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory-alerts")
public class InventoryAlertController {
    
    @Autowired
    private InventoryAlertService inventoryAlertService;
    
    @GetMapping("/page")
    @RequiresPermission("inventory:query")
    @OperationLog(module = "库存预警", operationType = "QUERY", businessType = "InventoryAlert")
    public Result<Page<InventoryAlert>> pageAlerts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String alertStatus,
            @RequestParam(required = false) String handleStatus) {
        Page<InventoryAlert> page = inventoryAlertService.pageAlerts(pageNum, pageSize, alertStatus, handleStatus);
        return Result.success(page);
    }
    
    @GetMapping("/active")
    @RequiresPermission("inventory:query")
    @OperationLog(module = "库存预警", operationType = "QUERY", businessType = "InventoryAlert")
    public Result<List<InventoryAlert>> getActiveAlerts() {
        List<InventoryAlert> alerts = inventoryAlertService.getActiveAlerts();
        return Result.success(alerts);
    }
    
    @GetMapping("/{id}")
    @RequiresPermission("inventory:query")
    @OperationLog(module = "库存预警", operationType = "QUERY", businessType = "InventoryAlert")
    public Result<InventoryAlert> getById(@PathVariable Long id) {
        InventoryAlert alert = inventoryAlertService.getById(id);
        return Result.success(alert);
    }
    
    @PutMapping("/{id}/handle")
    @RequiresPermission("inventory:handle")
    @OperationLog(module = "库存预警", operationType = "UPDATE", businessType = "InventoryAlert")
    public Result<Boolean> handleAlert(
            @PathVariable Long id,
            @RequestBody Map<String, String> params) {
        Long userId = UserContext.getUserId();
        String username = UserContext.getUsername();
        String remark = params.get("remark");
        
        UserContext.setBusinessName("处理库存预警ID: " + id);
        
        boolean result = inventoryAlertService.handleAlert(id, userId, username, remark);
        return result ? Result.success(result) : Result.error("处理失败");
    }
    
    @PostMapping("/check")
    @RequiresPermission("inventory:handle")
    @OperationLog(module = "库存预警", operationType = "UPDATE", businessType = "InventoryAlert")
    public Result<Boolean> manualCheck() {
        inventoryAlertService.checkInventoryAndCreateAlerts();
        return Result.success(true);
    }
}
