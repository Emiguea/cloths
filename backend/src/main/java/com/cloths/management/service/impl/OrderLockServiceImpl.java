package com.cloths.management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.OrderLock;
import com.cloths.management.mapper.OrderLockMapper;
import com.cloths.management.service.OrderLockService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class OrderLockServiceImpl extends ServiceImpl<OrderLockMapper, OrderLock> implements OrderLockService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean lockOrder(Long orderId, String lockType, String reason, Long userId, String username) {
        if (isOrderLocked(orderId)) {
            return false;
        }
        
        OrderLock lock = new OrderLock();
        lock.setOrderId(orderId);
        lock.setLockType(lockType);
        lock.setLockReason(reason);
        lock.setLockStatus("LOCKED");
        lock.setLockUserId(userId);
        lock.setLockUsername(username);
        lock.setLockTime(LocalDateTime.now());
        
        return this.save(lock);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unlockOrder(Long lockId, Long userId, String username, String reason) {
        OrderLock lock = this.getById(lockId);
        if (lock == null || !"LOCKED".equals(lock.getLockStatus())) {
            return false;
        }
        
        lock.setLockStatus("UNLOCKED");
        lock.setUnlockUserId(userId);
        lock.setUnlockUsername(username);
        lock.setUnlockTime(LocalDateTime.now());
        lock.setUnlockReason(reason);
        
        return this.updateById(lock);
    }
    
    @Override
    public List<OrderLock> getActiveLocksByOrderId(Long orderId) {
        LambdaQueryWrapper<OrderLock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderLock::getOrderId, orderId);
        wrapper.eq(OrderLock::getLockStatus, "LOCKED");
        wrapper.orderByDesc(OrderLock::getLockTime);
        return this.list(wrapper);
    }
    
    @Override
    public boolean isOrderLocked(Long orderId) {
        LambdaQueryWrapper<OrderLock> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderLock::getOrderId, orderId);
        wrapper.eq(OrderLock::getLockStatus, "LOCKED");
        return this.count(wrapper) > 0;
    }
}
