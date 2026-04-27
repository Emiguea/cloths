package com.cloths.management.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cloths.management.annotation.OperationLog;
import com.cloths.management.annotation.RequiresPermission;
import com.cloths.management.common.Result;
import com.cloths.management.common.UserContext;
import com.cloths.management.entity.Notification;
import com.cloths.management.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/page")
    @RequiresPermission("notification:query")
    @OperationLog(module = "通知管理", operationType = "QUERY", businessType = "Notification")
    public Result<Page<Notification>> pageByUser(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer isRead) {
        Long userId = UserContext.getUserId();
        Page<Notification> page = notificationService.pageByUser(userId, pageNum, pageSize, isRead);
        return Result.success(page);
    }
    
    @GetMapping("/unread")
    @RequiresPermission("notification:query")
    @OperationLog(module = "通知管理", operationType = "QUERY", businessType = "Notification")
    public Result<List<Notification>> getUnread() {
        Long userId = UserContext.getUserId();
        List<Notification> notifications = notificationService.getUnreadByUser(userId);
        return Result.success(notifications);
    }
    
    @GetMapping("/unread/count")
    @RequiresPermission("notification:query")
    @OperationLog(module = "通知管理", operationType = "QUERY", businessType = "Notification")
    public Result<Map<String, Long>> countUnread() {
        Long userId = UserContext.getUserId();
        long count = notificationService.countUnreadByUser(userId);
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);
        return Result.success(result);
    }
    
    @PutMapping("/{id}/read")
    @RequiresPermission("notification:read")
    @OperationLog(module = "通知管理", operationType = "UPDATE", businessType = "Notification")
    public Result<Boolean> markAsRead(@PathVariable Long id) {
        Long userId = UserContext.getUserId();
        boolean result = notificationService.markAsRead(id, userId);
        return result ? Result.success(result) : Result.error("标记失败");
    }
    
    @PutMapping("/read-all")
    @RequiresPermission("notification:read")
    @OperationLog(module = "通知管理", operationType = "UPDATE", businessType = "Notification")
    public Result<Boolean> markAllAsRead() {
        Long userId = UserContext.getUserId();
        boolean result = notificationService.markAllAsRead(userId);
        return result ? Result.success(result) : Result.error("标记失败");
    }
}
