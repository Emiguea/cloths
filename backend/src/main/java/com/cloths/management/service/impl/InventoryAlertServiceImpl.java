package com.cloths.management.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.InventoryAlert;
import com.cloths.management.entity.Material;
import com.cloths.management.mapper.InventoryAlertMapper;
import com.cloths.management.service.InventoryAlertService;
import com.cloths.management.service.MaterialService;
import com.cloths.management.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryAlertServiceImpl extends ServiceImpl<InventoryAlertMapper, InventoryAlert> implements InventoryAlertService {
    
    @Autowired
    private MaterialService materialService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Override
    public Page<InventoryAlert> pageAlerts(Integer pageNum, Integer pageSize, String alertStatus, String handleStatus) {
        LambdaQueryWrapper<InventoryAlert> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(alertStatus)) {
            wrapper.eq(InventoryAlert::getAlertStatus, alertStatus);
        }
        if (StrUtil.isNotBlank(handleStatus)) {
            wrapper.eq(InventoryAlert::getHandleStatus, handleStatus);
        }
        wrapper.orderByDesc(InventoryAlert::getCreateTime);
        
        Page<InventoryAlert> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    public List<InventoryAlert> getActiveAlerts() {
        LambdaQueryWrapper<InventoryAlert> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InventoryAlert::getAlertStatus, "ACTIVE");
        wrapper.orderByDesc(InventoryAlert::getCreateTime);
        return this.list(wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean handleAlert(Long alertId, Long userId, String username, String remark) {
        InventoryAlert alert = this.getById(alertId);
        if (alert == null) {
            return false;
        }
        alert.setHandleStatus("DONE");
        alert.setAlertStatus("RESOLVED");
        alert.setHandleUserId(userId);
        alert.setHandleUsername(username);
        alert.setHandleRemark(remark);
        alert.setHandleTime(LocalDateTime.now());
        
        return this.updateById(alert);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkInventoryAndCreateAlerts() {
        LambdaQueryWrapper<Material> wrapper = new LambdaQueryWrapper<>();
        wrapper.isNotNull(Material::getSafetyStock);
        List<Material> materials = materialService.list(wrapper);
        
        for (Material material : materials) {
            if (material.getStockQuantity() == null || material.getSafetyStock() == null) {
                continue;
            }
            
            if (material.getStockQuantity().compareTo(material.getSafetyStock()) < 0) {
                BigDecimal shortage = material.getSafetyStock().subtract(material.getStockQuantity());
                
                String alertLevel = "WARNING";
                if (material.getStockQuantity().compareTo(material.getSafetyStock().multiply(new BigDecimal("0.5"))) < 0) {
                    alertLevel = "CRITICAL";
                }
                
                LambdaQueryWrapper<InventoryAlert> existingWrapper = new LambdaQueryWrapper<>();
                existingWrapper.eq(InventoryAlert::getMaterialId, material.getId());
                existingWrapper.eq(InventoryAlert::getAlertStatus, "ACTIVE");
                InventoryAlert existingAlert = this.getOne(existingWrapper);
                
                if (existingAlert == null) {
                    InventoryAlert alert = new InventoryAlert();
                    alert.setMaterialId(material.getId());
                    alert.setMaterialCode(material.getMaterialCode());
                    alert.setMaterialName(material.getMaterialName());
                    alert.setCurrentStock(material.getStockQuantity());
                    alert.setSafetyStock(material.getSafetyStock());
                    alert.setShortageQuantity(shortage);
                    alert.setAlertLevel(alertLevel);
                    alert.setAlertStatus("ACTIVE");
                    alert.setHandleStatus("PENDING");
                    this.save(alert);
                    
                    material.setAlertStatus(1);
                    materialService.updateById(material);
                    
                    String title = "库存预警: " + material.getMaterialName();
                    String content = String.format("物料 %s 当前库存 %s，低于安全库存 %s，缺料 %s",
                            material.getMaterialName(), material.getStockQuantity(),
                            material.getSafetyStock(), shortage);
                    notificationService.createNotification(null, "INVENTORY_ALERT", title, content, "InventoryAlert", alert.getId());
                }
            } else {
                LambdaQueryWrapper<InventoryAlert> activeWrapper = new LambdaQueryWrapper<>();
                activeWrapper.eq(InventoryAlert::getMaterialId, material.getId());
                activeWrapper.eq(InventoryAlert::getAlertStatus, "ACTIVE");
                InventoryAlert activeAlert = this.getOne(activeWrapper);
                
                if (activeAlert != null) {
                    activeAlert.setAlertStatus("RESOLVED");
                    activeAlert.setHandleStatus("DONE");
                    activeAlert.setHandleRemark("库存已恢复正常");
                    activeAlert.setHandleTime(LocalDateTime.now());
                    this.updateById(activeAlert);
                    
                    material.setAlertStatus(0);
                    materialService.updateById(material);
                }
            }
        }
    }
}
