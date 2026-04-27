package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("order_locks")
public class OrderLock extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private Long orderId;
    private String orderNo;
    private String lockType;
    private String lockReason;
    private String lockStatus;
    private Long lockUserId;
    private String lockUsername;
    private LocalDateTime lockTime;
    private Long unlockUserId;
    private String unlockUsername;
    private LocalDateTime unlockTime;
    private String unlockReason;
}
