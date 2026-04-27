package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.OrderLock;

import java.util.List;

public interface OrderLockService extends IService<OrderLock> {
    
    boolean lockOrder(Long orderId, String lockType, String reason, Long userId, String username);
    
    boolean unlockOrder(Long lockId, Long userId, String username, String reason);
    
    List<OrderLock> getActiveLocksByOrderId(Long orderId);
    
    boolean isOrderLocked(Long orderId);
}
