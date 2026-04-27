package com.cloths.management.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.OrderLock;
import com.cloths.management.service.OrderLockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/order-locks")
public class OrderLockController {
    
    @Autowired
    private OrderLockService orderLockService;
    
    @GetMapping("/page")
    @RequiresPermission("order:lock")
    @OperationLog(module = "订单锁定", operationType = "QUERY", businessType = "OrderLock")
    public Result<Page<OrderLock>> pageLocks(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long orderId,
            @RequestParam(required = false) String lockStatus) {
        LambdaQueryWrapper<OrderLock> wrapper = new LambdaQueryWrapper<>();
        if (orderId != null) {
            wrapper.eq(OrderLock::getOrderId, orderId);
        }
        if (lockStatus != null) {
            wrapper.eq(OrderLock::getLockStatus, lockStatus);
        }
        wrapper.orderByDesc(OrderLock::getLockTime);
        
        Page<OrderLock> page = new Page<>(pageNum, pageSize);
        Page<OrderLock> result = orderLockService.page(page, wrapper);
        return Result.success(result);
    }
    
    @GetMapping("/order/{orderId}")
    @RequiresPermission("order:lock")
    @OperationLog(module = "订单锁定", operationType = "QUERY", businessType = "OrderLock")
    public Result<List<OrderLock>> getByOrderId(@PathVariable Long orderId) {
        List<OrderLock> locks = orderLockService.getActiveLocksByOrderId(orderId);
        return Result.success(locks);
    }
    
    @GetMapping("/order/{orderId}/locked")
    @RequiresPermission("order:lock")
    @OperationLog(module = "订单锁定", operationType = "QUERY", businessType = "OrderLock")
    public Result<Map<String, Boolean>> isOrderLocked(@PathVariable Long orderId) {
        boolean locked = orderLockService.isOrderLocked(orderId);
        Map<String, Boolean> result = new HashMap<>();
        result.put("locked", locked);
        return Result.success(result);
    }
    
    @PostMapping("/lock")
    @RequiresPermission("order:lock")
    @OperationLog(module = "订单锁定", operationType = "CREATE", businessType = "OrderLock")
    public Result<Boolean> lockOrder(@RequestBody Map<String, Object> params) {
        Long orderId = params.get("orderId") != null ? Long.valueOf(params.get("orderId").toString()) : null;
        String lockType = (String) params.get("lockType");
        String reason = (String) params.get("reason");
        
        Long userId = UserContext.getUserId();
        String username = UserContext.getUsername();
        
        UserContext.setBusinessName("锁定订单ID: " + orderId + ", 原因: " + reason);
        
        boolean result = orderLockService.lockOrder(orderId, lockType, reason, userId, username);
        return result ? Result.success(result) : Result.error("订单已锁定或锁定失败");
    }
    
    @PostMapping("/{id}/unlock")
    @RequiresPermission("order:unlock")
    @OperationLog(module = "订单锁定", operationType = "UPDATE", businessType = "OrderLock")
    public Result<Boolean> unlockOrder(
            @PathVariable Long id,
            @RequestBody Map<String, Object> params) {
        Long userId = UserContext.getUserId();
        String username = UserContext.getUsername();
        String reason = (String) params.get("reason");
        
        UserContext.setBusinessName("解锁订单锁定记录ID: " + id);
        
        boolean result = orderLockService.unlockOrder(id, userId, username, reason);
        return result ? Result.success(result) : Result.error("解锁失败");
    }
}
