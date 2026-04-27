-- 服装厂生产管理系统数据库升级脚本 - 库存预警与质检追溯模块

USE cloths_management;

-- ========== 1. 物料表添加安全库存字段 ==========
ALTER TABLE materials ADD COLUMN safety_stock DECIMAL(10, 2) DEFAULT 100.00 COMMENT '安全库存阈值' AFTER supplier;
ALTER TABLE materials ADD COLUMN alert_status TINYINT DEFAULT 0 COMMENT '预警状态（0正常 1已预警 2已处理）' AFTER safety_stock;

-- 更新现有物料的安全库存（默认100）
UPDATE materials SET safety_stock = 100.00 WHERE safety_stock IS NULL;

-- ========== 2. 库存预警表 ==========
CREATE TABLE IF NOT EXISTS inventory_alerts (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '预警记录ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    material_code VARCHAR(50) COMMENT '物料编码',
    material_name VARCHAR(100) COMMENT '物料名称',
    current_stock DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '当前库存量',
    safety_stock DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '安全库存阈值',
    shortage_quantity DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '缺料数量',
    alert_level VARCHAR(20) DEFAULT 'NORMAL' COMMENT '预警级别（NORMAL正常 WARNING一般 CRITICAL紧急）',
    alert_status VARCHAR(20) DEFAULT 'ACTIVE' COMMENT '预警状态（ACTIVE活动 RESOLVED已解决）',
    handle_status VARCHAR(20) DEFAULT 'PENDING' COMMENT '处理状态（PENDING待处理 PROCESSING处理中 DONE已完成）',
    handle_user_id BIGINT COMMENT '处理人ID',
    handle_username VARCHAR(50) COMMENT '处理人姓名',
    handle_remark VARCHAR(500) COMMENT '处理备注',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    FOREIGN KEY (material_id) REFERENCES materials(id),
    INDEX idx_material_id (material_id),
    INDEX idx_alert_status (alert_status),
    INDEX idx_handle_status (handle_status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='库存预警表';

-- ========== 3. 生产订单锁定表（用于防止超领） ==========
CREATE TABLE IF NOT EXISTS order_locks (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '锁定记录ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) COMMENT '订单编号',
    lock_type VARCHAR(50) NOT NULL COMMENT '锁定类型（MATERIAL_SHORTAGE物料短缺）',
    lock_reason VARCHAR(500) COMMENT '锁定原因',
    lock_status VARCHAR(20) DEFAULT 'LOCKED' COMMENT '锁定状态（LOCKED已锁定 UNLOCKED已解锁）',
    lock_user_id BIGINT COMMENT '锁定人ID',
    lock_username VARCHAR(50) COMMENT '锁定人姓名',
    lock_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '锁定时间',
    unlock_user_id BIGINT COMMENT '解锁人ID',
    unlock_username VARCHAR(50) COMMENT '解锁人姓名',
    unlock_time DATETIME COMMENT '解锁时间',
    unlock_reason VARCHAR(500) COMMENT '解锁原因',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    FOREIGN KEY (order_id) REFERENCES production_orders(id),
    INDEX idx_order_id (order_id),
    INDEX idx_lock_status (lock_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单锁定表';

-- ========== 4. 质检记录表 ==========
CREATE TABLE IF NOT EXISTS quality_inspections (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '质检记录ID',
    batch_no VARCHAR(50) NOT NULL COMMENT '生产批次号',
    order_id BIGINT COMMENT '订单ID',
    progress_id BIGINT COMMENT '工序进度ID',
    process_name VARCHAR(50) COMMENT '工序名称',
    inspection_quantity INT NOT NULL DEFAULT 0 COMMENT '抽检数量',
    qualified_quantity INT NOT NULL DEFAULT 0 COMMENT '合格数量',
    unqualified_quantity INT NOT NULL DEFAULT 0 COMMENT '不合格数量',
    inspection_result VARCHAR(20) DEFAULT 'PENDING' COMMENT '质检结果（QUALIFIED合格 UNQUALIFIED不合格 PENDING待检）',
    inspector_code VARCHAR(50) COMMENT '检验员工号',
    inspector_name VARCHAR(50) COMMENT '检验员姓名',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    FOREIGN KEY (order_id) REFERENCES production_orders(id),
    FOREIGN KEY (progress_id) REFERENCES production_progress(id),
    INDEX idx_batch_no (batch_no),
    INDEX idx_order_id (order_id),
    INDEX idx_progress_id (progress_id),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='质检记录表';

-- ========== 5. 不合格品记录表 ==========
CREATE TABLE IF NOT EXISTS defective_products (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '不合格品ID',
    batch_no VARCHAR(50) NOT NULL COMMENT '生产批次号',
    inspection_id BIGINT COMMENT '质检记录ID',
    order_id BIGINT COMMENT '订单ID',
    progress_id BIGINT COMMENT '工序进度ID',
    process_name VARCHAR(50) COMMENT '工序名称',
    defective_code VARCHAR(50) COMMENT '不合格品编号',
    defective_reason VARCHAR(200) COMMENT '不合格原因',
    defective_quantity INT NOT NULL DEFAULT 0 COMMENT '不合格数量',
    worker_code VARCHAR(50) COMMENT '操作员工号',
    worker_name VARCHAR(50) COMMENT '操作员工姓名',
    handle_method VARCHAR(50) COMMENT '处理方式（REWORK返工 SCRAP报废 REWORKED已返工）',
    handle_result VARCHAR(200) COMMENT '处理结果',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    FOREIGN KEY (inspection_id) REFERENCES quality_inspections(id),
    FOREIGN KEY (order_id) REFERENCES production_orders(id),
    FOREIGN KEY (progress_id) REFERENCES production_progress(id),
    INDEX idx_batch_no (batch_no),
    INDEX idx_inspection_id (inspection_id),
    INDEX idx_order_id (order_id),
    INDEX idx_worker_code (worker_code),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='不合格品记录表';

-- ========== 6. 通知消息表 ==========
CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '通知ID',
    user_id BIGINT COMMENT '接收用户ID',
    notification_type VARCHAR(50) NOT NULL COMMENT '通知类型（INVENTORY_ALERT库存预警 QUALITY_ALERT质量预警 SYSTEM系统通知）',
    title VARCHAR(200) NOT NULL COMMENT '通知标题',
    content VARCHAR(1000) COMMENT '通知内容',
    related_type VARCHAR(50) COMMENT '关联类型',
    related_id BIGINT COMMENT '关联ID',
    is_read TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读（0未读 1已读）',
    read_time DATETIME COMMENT '阅读时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记',
    INDEX idx_user_id (user_id),
    INDEX idx_is_read (is_read),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='通知消息表';

-- ========== 7. 添加权限数据 ==========

-- 库存预警管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('库存预警', 'inventory', 'MENU', 0, '库存预警管理菜单'),
('预警查询', 'inventory:query', 'BUTTON', 25, '查询库存预警'),
('预警处理', 'inventory:handle', 'BUTTON', 25, '处理库存预警'),
('预警统计', 'inventory:stats', 'BUTTON', 25, '预警统计报表');

-- 质检追溯权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('质检追溯', 'quality', 'MENU', 0, '质检追溯管理菜单'),
('质检记录', 'quality:inspection', 'BUTTON', 29, '质检记录管理'),
('不合格品管理', 'quality:defective', 'BUTTON', 29, '不合格品管理'),
('质量追溯', 'quality:trace', 'BUTTON', 29, '质量追溯查询');

-- 订单锁定权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('订单锁定', 'order:lock', 'BUTTON', 1, '订单锁定操作'),
('订单解锁', 'order:unlock', 'BUTTON', 1, '订单解锁操作');

-- 通知权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('通知管理', 'notification', 'MENU', 0, '通知管理菜单'),
('通知查询', 'notification:query', 'BUTTON', 37, '查询通知'),
('通知标记已读', 'notification:read', 'BUTTON', 37, '标记通知已读');

-- ========== 8. 角色权限关联 ==========

-- 超级管理员 - 新增权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(1, 25), (1, 26), (1, 27), (1, 28),
(1, 29), (1, 30), (1, 31), (1, 32),
(1, 35), (1, 36),
(1, 37), (1, 38), (1, 39);

-- 厂长 - 新增权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(2, 25), (2, 26), (2, 27), (2, 28),
(2, 29), (2, 30), (2, 31), (2, 32),
(2, 35), (2, 36),
(2, 37), (2, 38), (2, 39);

-- 生产主管 - 新增权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(3, 25), (3, 26), (3, 27),
(3, 29), (3, 30), (3, 31), (3, 32),
(3, 35),
(3, 37), (3, 38), (3, 39);

-- 普通员工 - 新增权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(4, 25), (4, 26),
(4, 29), (4, 30),
(4, 37), (4, 38), (4, 39);
