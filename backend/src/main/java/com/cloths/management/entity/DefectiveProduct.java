package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("defective_products")
public class DefectiveProduct extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private String batchNo;
    private Long inspectionId;
    private Long orderId;
    private Long progressId;
    private String processName;
    private String defectiveCode;
    private String defectiveReason;
    private Integer defectiveQuantity;
    private String workerCode;
    private String workerName;
    private String handleMethod;
    private String handleResult;
    private String remark;
}
