package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("inventory_alerts")
public class InventoryAlert extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private Long materialId;
    private String materialCode;
    private String materialName;
    private BigDecimal currentStock;
    private BigDecimal safetyStock;
    private BigDecimal shortageQuantity;
    private String alertLevel;
    private String alertStatus;
    private String handleStatus;
    private Long handleUserId;
    private String handleUsername;
    private String handleRemark;
    private java.time.LocalDateTime handleTime;
}
