package com.cloths.management.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("permissions")
public class Permission extends BaseEntity {
    private static final long serialVersionUID = 1L;
    
    private String permissionName;
    private String permissionCode;
    private String resourceType;
    private Long parentId;
    private String description;
}
