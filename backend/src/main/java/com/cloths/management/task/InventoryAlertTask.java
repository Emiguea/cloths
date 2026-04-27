package com.cloths.management.task;

import com.cloths.management.service.InventoryAlertService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class InventoryAlertTask {
    
    private static final Logger logger = LoggerFactory.getLogger(InventoryAlertTask.class);
    
    @Autowired
    private InventoryAlertService inventoryAlertService;
    
    @Scheduled(cron = "0 0/30 * * * ?")
    public void checkInventory() {
        logger.info("开始执行库存预警检查定时任务...");
        try {
            inventoryAlertService.checkInventoryAndCreateAlerts();
            logger.info("库存预警检查定时任务执行完成");
        } catch (Exception e) {
            logger.error("库存预警检查定时任务执行失败", e);
        }
    }
}
