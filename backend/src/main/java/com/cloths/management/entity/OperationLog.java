package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("operation_logs")
public class OperationLog extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private Long userId;
    private String username;
    private String operationType;
    private String moduleName;
    private String businessType;
    private Long businessId;
    private String businessName;
    private String requestMethod;
    private String requestUrl;
    private String requestParams;
    private Integer responseCode;
    private String responseMsg;
    private String ipAddress;
    private String userAgent;
    private LocalDateTime operationTime;
    private Long executionTime;
}
