package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_materials")
public class OrderMaterial extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    private Long materialId;
    private BigDecimal requiredQuantity;
    private BigDecimal usedQuantity;
}
