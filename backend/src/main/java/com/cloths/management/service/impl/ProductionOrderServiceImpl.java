package com.cloths.management.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cloths.management.entity.ProductionOrder;
import com.cloths.management.mapper.ProductionOrderMapper;
import com.cloths.management.service.ProductionOrderService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

@Service
public class ProductionOrderServiceImpl extends ServiceImpl<ProductionOrderMapper, ProductionOrder> implements ProductionOrderService {
    
    @Override
    public Page<ProductionOrder> pageOrders(Integer pageNum, Integer pageSize, String orderNo, String productName, String status) {
        LambdaQueryWrapper<ProductionOrder> wrapper = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(orderNo)) {
            wrapper.like(ProductionOrder::getOrderNo, orderNo);
        }
        if (StrUtil.isNotBlank(productName)) {
            wrapper.like(ProductionOrder::getProductName, productName);
        }
        if (StrUtil.isNotBlank(status)) {
            wrapper.eq(ProductionOrder::getStatus, status);
        }
        wrapper.orderByDesc(ProductionOrder::getPriority);
        wrapper.orderByDesc(ProductionOrder::getCreateTime);
        
        Page<ProductionOrder> page = new Page<>(pageNum, pageSize);
        return this.page(page, wrapper);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long orderId, String status) {
        ProductionOrder order = this.getById(orderId);
        if (order == null) {
            return false;
        }
        order.setStatus(status);
        return this.updateById(order);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCompletedQuantity(Long orderId, Integer quantity) {
        ProductionOrder order = this.getById(orderId);
        if (order == null) {
            return false;
        }
        order.setCompletedQuantity(order.getCompletedQuantity() + quantity);
        
        if (order.getCompletedQuantity() >= order.getOrderQuantity()) {
            order.setStatus("COMPLETED");
        }
        
        return this.updateById(order);
    }
    
    @Override
    public String generateOrderNo() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String dateStr = LocalDate.now().format(formatter);
        
        LambdaQueryWrapper<ProductionOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.likeRight(ProductionOrder::getOrderNo, "PO" + dateStr);
        wrapper.orderByDesc(ProductionOrder::getCreateTime);
        wrapper.last("LIMIT 1");
        
        ProductionOrder lastOrder = this.getOne(wrapper);
        
        int sequence = 1;
        if (lastOrder != null) {
            String lastNo = lastOrder.getOrderNo();
            String lastSeq = lastNo.substring(lastNo.length() - 3);
            sequence = Integer.parseInt(lastSeq) + 1;
        }
        
        return String.format("PO%s%03d", dateStr, sequence);
    }
}
