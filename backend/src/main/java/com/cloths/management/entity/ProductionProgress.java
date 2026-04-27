package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("production_progress")
public class ProductionProgress extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    private String processName;
    private Integer processOrder;
    private Integer plannedQuantity;
    private Integer completedQuantity;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String status;
    private String workerName;
    private String remark;
}
