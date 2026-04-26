package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("production_records")
public class ProductionRecord extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    private Long processId;
    private LocalDate recordDate;
    private Integer quantity;
    private String workerName;
    private String remark;
}
