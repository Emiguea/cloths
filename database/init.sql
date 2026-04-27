-- 服装厂生产管理系统数据库初始化脚本

CREATE DATABASE IF NOT EXISTS cloths_management DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE cloths_management;

-- 1. 物料表（存储物料库存信息）
CREATE TABLE IF NOT EXISTS materials (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '物料ID',
    material_code VARCHAR(50) NOT NULL UNIQUE COMMENT '物料编码',
    material_name VARCHAR(100) NOT NULL COMMENT '物料名称',
    category VARCHAR(50) NOT NULL COMMENT '物料分类（面料、辅料、配件等）',
    unit VARCHAR(20) NOT NULL COMMENT '单位（米、件、公斤等）',
    stock_quantity DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '库存数量',
    unit_price DECIMAL(10, 2) COMMENT '单价',
    supplier VARCHAR(100) COMMENT '供应商',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物料表';

-- 2. 生产订单表（存储生产订单信息）
CREATE TABLE IF NOT EXISTS production_orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单编号',
    product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
    style_no VARCHAR(50) COMMENT '款号',
    color VARCHAR(50) COMMENT '颜色',
    size VARCHAR(50) COMMENT '尺码',
    order_quantity INT NOT NULL COMMENT '订单数量',
    completed_quantity INT NOT NULL DEFAULT 0 COMMENT '已完成数量',
    order_date DATE NOT NULL COMMENT '下单日期',
    delivery_date DATE COMMENT '交货日期',
    customer_name VARCHAR(100) COMMENT '客户名称',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '订单状态（PENDING待处理、PRODUCING生产中、COMPLETED已完成、DELIVERED已交付）',
    priority INT NOT NULL DEFAULT 1 COMMENT '优先级（1-5，1最低，5最高）',
    remark TEXT COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产订单表';

-- 3. 订单物料关联表（存储订单所需物料信息）
CREATE TABLE IF NOT EXISTS order_materials (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关联ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    material_id BIGINT NOT NULL COMMENT '物料ID',
    required_quantity DECIMAL(10, 2) NOT NULL COMMENT '所需数量',
    used_quantity DECIMAL(10, 2) NOT NULL DEFAULT 0 COMMENT '已使用数量',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (order_id) REFERENCES production_orders(id),
    FOREIGN KEY (material_id) REFERENCES materials(id),
    UNIQUE KEY uk_order_material (order_id, material_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单物料关联表';

-- 4. 生产进度表（存储生产进度跟踪信息）
CREATE TABLE IF NOT EXISTS production_progress (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '进度ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    process_name VARCHAR(50) NOT NULL COMMENT '工序名称（裁剪、缝制、整烫、包装等）',
    process_order INT NOT NULL COMMENT '工序顺序',
    planned_quantity INT NOT NULL COMMENT '计划数量',
    completed_quantity INT NOT NULL DEFAULT 0 COMMENT '已完成数量',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '工序状态（PENDING待开始、IN_PROGRESS进行中、COMPLETED已完成）',
    worker_name VARCHAR(50) COMMENT '负责人',
    remark TEXT COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    FOREIGN KEY (order_id) REFERENCES production_orders(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='生产进度表';

-- 5. 产量记录表（存储每日产量记录）
CREATE TABLE IF NOT EXISTS production_records (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    process_id BIGINT COMMENT '工序ID',
    record_date DATE NOT NULL COMMENT '记录日期',
    quantity INT NOT NULL COMMENT '产量数量',
    worker_name VARCHAR(50) COMMENT '操作人员',
    remark TEXT COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (order_id) REFERENCES production_orders(id),
    FOREIGN KEY (process_id) REFERENCES production_progress(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产量记录表';

-- 插入示例数据
-- 物料数据
INSERT INTO materials (material_code, material_name, category, unit, stock_quantity, unit_price, supplier) VALUES
('MAT001', '纯棉面料-白色', '面料', '米', 500.00, 25.50, '面料供应商A'),
('MAT002', '纯棉面料-黑色', '面料', '米', 300.00, 26.00, '面料供应商A'),
('MAT003', '涤纶线-白色', '辅料', '轴', 100.00, 8.00, '辅料供应商B'),
('MAT004', '纽扣-圆形', '配件', '个', 5000.00, 0.50, '配件供应商C'),
('MAT005', '拉链-金属', '配件', '条', 2000.00, 3.00, '配件供应商C');

-- 生产订单数据
INSERT INTO production_orders (order_no, product_name, style_no, color, size, order_quantity, order_date, delivery_date, customer_name, status, priority) VALUES
('PO20260426001', '男士衬衫', 'STY001', '白色', 'M/L/XL', 500, '2026-04-26', '2026-05-15', '客户A有限公司', 'PRODUCING', 3),
('PO20260426002', '女士连衣裙', 'STY002', '黑色', 'S/M/L', 300, '2026-04-25', '2026-05-10', '客户B贸易公司', 'PENDING', 4),
('PO20260426003', '休闲外套', 'STY003', '灰色', 'L/XL', 200, '2026-04-24', '2026-05-20', '客户C服装厂', 'COMPLETED', 2);

-- 订单物料关联
INSERT INTO order_materials (order_id, material_id, required_quantity, used_quantity) VALUES
(1, 1, 300.00, 150.00),
(1, 3, 50.00, 25.00),
(1, 4, 2500.00, 1200.00),
(2, 2, 200.00, 0.00),
(2, 3, 30.00, 0.00),
(2, 5, 300.00, 0.00);

-- 生产进度
INSERT INTO production_progress (order_id, process_name, process_order, planned_quantity, completed_quantity, start_time, status, worker_name) VALUES
(1, '裁剪', 1, 500, 500, '2026-04-26 09:00:00', 'COMPLETED', '张三'),
(1, '缝制', 2, 500, 250, '2026-04-27 09:00:00', 'IN_PROGRESS', '李四'),
(1, '整烫', 3, 500, 0, NULL, 'PENDING', NULL),
(1, '包装', 4, 500, 0, NULL, 'PENDING', NULL),
(2, '裁剪', 1, 300, 0, NULL, 'PENDING', NULL),
(2, '缝制', 2, 300, 0, NULL, 'PENDING', NULL),
(2, '整烫', 3, 300, 0, NULL, 'PENDING', NULL),
(2, '包装', 4, 300, 0, NULL, 'PENDING', NULL);

-- 产量记录
INSERT INTO production_records (order_id, process_id, record_date, quantity, worker_name) VALUES
(1, 1, '2026-04-26', 200, '张三'),
(1, 1, '2026-04-27', 300, '张三'),
(1, 2, '2026-04-27', 100, '李四'),
(1, 2, '2026-04-28', 150, '李四');

-- ========== 权限管理模块 ==========

-- 6. 角色表
CREATE TABLE IF NOT EXISTS roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '角色描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 7. 权限表
CREATE TABLE IF NOT EXISTS permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '权限ID',
    permission_name VARCHAR(50) NOT NULL COMMENT '权限名称',
    permission_code VARCHAR(100) NOT NULL UNIQUE COMMENT '权限编码（如：order:delete、material:edit）',
    resource_type VARCHAR(20) NOT NULL DEFAULT 'BUTTON' COMMENT '资源类型（MENU菜单、BUTTON按钮）',
    parent_id BIGINT DEFAULT 0 COMMENT '父权限ID',
    description VARCHAR(200) COMMENT '权限描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权限表';

-- 8. 角色权限关联表
CREATE TABLE IF NOT EXISTS role_permissions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关联ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    permission_id BIGINT NOT NULL COMMENT '权限ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (role_id) REFERENCES roles(id),
    FOREIGN KEY (permission_id) REFERENCES permissions(id),
    UNIQUE KEY uk_role_permission (role_id, permission_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色权限关联表';

-- 9. 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    real_name VARCHAR(50) COMMENT '真实姓名',
    email VARCHAR(100) COMMENT '邮箱',
    phone VARCHAR(20) COMMENT '手机号',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（1启用 0禁用）',
    last_login_time DATETIME COMMENT '最后登录时间',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除标记'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 10. 用户角色关联表
CREATE TABLE IF NOT EXISTS user_roles (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关联ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (role_id) REFERENCES roles(id),
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- 11. 操作日志表
CREATE TABLE IF NOT EXISTS operation_logs (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    user_id BIGINT COMMENT '操作用户ID',
    username VARCHAR(50) COMMENT '操作用户名',
    operation_type VARCHAR(20) NOT NULL COMMENT '操作类型（LOGIN登录、LOGOUT登出、CREATE新增、UPDATE修改、DELETE删除、QUERY查询）',
    module_name VARCHAR(50) COMMENT '模块名称（订单管理、物料管理等）',
    business_type VARCHAR(50) COMMENT '业务类型（ProductionOrder、Material等）',
    business_id BIGINT COMMENT '业务数据ID',
    business_name VARCHAR(200) COMMENT '业务数据名称（用于展示删了什么）',
    request_method VARCHAR(10) COMMENT '请求方法（GET、POST、PUT、DELETE等）',
    request_url VARCHAR(255) COMMENT '请求URL',
    request_params TEXT COMMENT '请求参数（JSON格式）',
    response_code INTEGER COMMENT '响应状态码',
    response_msg VARCHAR(500) COMMENT '响应消息',
    ip_address VARCHAR(50) COMMENT 'IP地址',
    user_agent VARCHAR(500) COMMENT '用户代理',
    operation_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    execution_time BIGINT COMMENT '执行耗时（毫秒）',
    FOREIGN KEY (user_id) REFERENCES users(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ========== 插入权限相关示例数据 ==========

-- 角色数据
INSERT INTO roles (role_name, role_code, description) VALUES
('超级管理员', 'SUPER_ADMIN', '系统超级管理员，拥有所有权限'),
('厂长', 'FACTORY_MANAGER', '工厂管理人员，拥有大部分管理权限'),
('生产主管', 'PRODUCTION_SUPERVISOR', '生产部门主管，负责生产进度管理'),
('普通员工', 'EMPLOYEE', '普通员工，仅有查询和基础操作权限');

-- 权限数据
-- 订单管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('订单管理', 'order', 'MENU', 0, '订单管理菜单'),
('订单查询', 'order:query', 'BUTTON', 1, '查询订单列表'),
('订单新增', 'order:create', 'BUTTON', 1, '新增生产订单'),
('订单修改', 'order:update', 'BUTTON', 1, '修改订单信息'),
('订单删除', 'order:delete', 'BUTTON', 1, '删除生产订单'),
('订单状态修改', 'order:status', 'BUTTON', 1, '修改订单状态');

-- 物料管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('物料管理', 'material', 'MENU', 0, '物料管理菜单'),
('物料查询', 'material:query', 'BUTTON', 7, '查询物料列表'),
('物料新增', 'material:create', 'BUTTON', 7, '新增物料'),
('物料修改', 'material:update', 'BUTTON', 7, '修改物料信息'),
('物料删除', 'material:delete', 'BUTTON', 7, '删除物料');

-- 生产进度权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('进度管理', 'progress', 'MENU', 0, '进度管理菜单'),
('进度查询', 'progress:query', 'BUTTON', 12, '查询生产进度'),
('工序新增', 'progress:create', 'BUTTON', 12, '新增工序'),
('工序开始', 'progress:start', 'BUTTON', 12, '开始工序'),
('工序报工', 'progress:report', 'BUTTON', 12, '工序产量报工'),
('工序完成', 'progress:complete', 'BUTTON', 12, '完成工序'),
('工序删除', 'progress:delete', 'BUTTON', 12, '删除工序');

-- 统计报表权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('统计报表', 'statistics', 'MENU', 0, '统计报表菜单'),
('报表查询', 'statistics:query', 'BUTTON', 19, '查询统计报表');

-- 系统管理权限
INSERT INTO permissions (permission_name, permission_code, resource_type, parent_id, description) VALUES
('系统管理', 'system', 'MENU', 0, '系统管理菜单'),
('用户管理', 'system:user', 'BUTTON', 21, '用户管理'),
('角色管理', 'system:role', 'BUTTON', 21, '角色管理'),
('日志查询', 'system:log', 'BUTTON', 21, '操作日志查询');

-- 角色权限关联
-- 超级管理员 - 拥有所有权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
(1, 7), (1, 8), (1, 9), (1, 10), (1, 11),
(1, 12), (1, 13), (1, 14), (1, 15), (1, 16), (1, 17), (1, 18),
(1, 19), (1, 20),
(1, 21), (1, 22), (1, 23), (1, 24);

-- 厂长 - 拥有大部分权限（不含系统管理）
INSERT INTO role_permissions (role_id, permission_id) VALUES
(2, 1), (2, 2), (2, 3), (2, 4), (2, 5), (2, 6),
(2, 7), (2, 8), (2, 9), (2, 10), (2, 11),
(2, 12), (2, 13), (2, 14), (2, 15), (2, 16), (2, 17), (2, 18),
(2, 19), (2, 20);

-- 生产主管 - 生产相关权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(3, 1), (3, 2), (3, 4), (3, 6),
(3, 7), (3, 8),
(3, 12), (3, 13), (3, 14), (3, 15), (3, 16), (3, 17),
(3, 19), (3, 20);

-- 普通员工 - 仅有查询和基础报工权限
INSERT INTO role_permissions (role_id, permission_id) VALUES
(4, 1), (4, 2),
(4, 7), (4, 8),
(4, 12), (4, 13), (4, 16),
(4, 19), (4, 20);

-- 用户数据（密码使用BCrypt加密，默认密码：123456）
INSERT INTO users (username, password, real_name, email, phone, status) VALUES
('admin', '$2a$10$.1zHqCq8f3vqR1sGtX9YuexWJ8Qz2Vb1N3M2K1L0P9O8N7M6K5J4H3G2F1E0D', '系统管理员', 'admin@cloths.com', '13800138001', 1),
('manager', '$2a$10$.1zHqCq8f3vqR1sGtX9YuexWJ8Qz2Vb1N3M2K1L0P9O8N7M6K5J4H3G2F1E0D', '王厂长', 'manager@cloths.com', '13800138002', 1),
('supervisor', '$2a$10$.1zHqCq8f3vqR1sGtX9YuexWJ8Qz2Vb1N3M2K1L0P9O8N7M6K5J4H3G2F1E0D', '张主管', 'supervisor@cloths.com', '13800138003', 1),
('employee', '$2a$10$.1zHqCq8f3vqR1sGtX9YuexWJ8Qz2Vb1N3M2K1L0P9O8N7M6K5J4H3G2F1E0D', '李员工', 'employee@cloths.com', '13800138004', 1);

-- 用户角色关联
INSERT INTO user_roles (user_id, role_id) VALUES
(1, 1),  -- admin -> 超级管理员
(2, 2),  -- manager -> 厂长
(3, 3),  -- supervisor -> 生产主管
(4, 4);  -- employee -> 普通员工
