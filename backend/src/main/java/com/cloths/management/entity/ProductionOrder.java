package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("production_orders")
public class ProductionOrder extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private String orderNo;
    private String productName;
    private String styleNo;
    private String color;
    private String size;
    private Integer orderQuantity;
    private Integer completedQuantity;
    private LocalDate orderDate;
    private LocalDate deliveryDate;
    private String customerName;
    private String status;
    private Integer priority;
    private String remark;
}
