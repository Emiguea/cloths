package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("quality_inspections")
public class QualityInspection extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private String batchNo;
    private Long orderId;
    private Long progressId;
    private String processName;
    private Integer inspectionQuantity;
    private Integer qualifiedQuantity;
    private Integer unqualifiedQuantity;
    private String inspectionResult;
    private String inspectorCode;
    private String inspectorName;
    private String remark;
}
