package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.InventoryAlert;

import java.util.List;

public interface InventoryAlertService extends IService<InventoryAlert> {
    
    Page<InventoryAlert> pageAlerts(Integer pageNum, Integer pageSize, String alertStatus, String handleStatus);
    
    List<InventoryAlert> getActiveAlerts();
    
    boolean handleAlert(Long alertId, Long userId, String username, String remark);
    
    void checkInventoryAndCreateAlerts();
}
