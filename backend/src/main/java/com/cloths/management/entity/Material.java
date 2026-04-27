package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("materials")
public class Material extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private String materialCode;
    private String materialName;
    private String category;
    private String unit;
    private BigDecimal stockQuantity;
    private BigDecimal unitPrice;
    private String supplier;
    
    private BigDecimal safetyStock;
    private Integer alertStatus;
}
