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
