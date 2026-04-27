package com.cloths.management.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.cloths.management.entity.ProductionOrder;

public interface ProductionOrderService extends IService<ProductionOrder> {
    Page<ProductionOrder> pageOrders(Integer pageNum, Integer pageSize, String orderNo, String productName, String status);
    boolean updateStatus(Long orderId, String status);
    boolean updateCompletedQuantity(Long orderId, Integer quantity);
    String generateOrderNo();
}
