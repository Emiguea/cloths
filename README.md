# 服装厂生产管理系统

一个基于 Spring Boot + Vue.js 的前后端分离生产管理系统，用于服装厂的生产订单管理、物料库存查询、生产进度跟踪和产量统计报表。

## 技术栈

### 后端技术
- **Spring Boot 2.7.18** - 核心框架
- **MyBatis Plus 3.5.3.1** - ORM 框架
- **MySQL 8.0+** - 关系型数据库
- **Hutool 5.8.18** - Java 工具类库
- **Lombok** - 代码简化工具

### 前端技术
- **Vue.js 2.6.14** - 前端框架
- **Element UI 2.15.14** - UI 组件库
- **Vue Router 3.5.3** - 路由管理
- **Axios 1.6.0** - HTTP 客户端
- **ECharts 5.4.3** - 图表库

## 功能模块

### 1. 工作台 (Dashboard)
- 订单统计概览（总订单数、生产中、已完成）
- 低库存物料预警
- 近7日产量趋势图表
- 订单状态分布图表
- 最新生产订单列表

### 2. 生产订单管理
- 订单列表展示（支持搜索、筛选、分页）
- 新增生产订单（自动生成订单编号）
- 编辑订单信息
- 删除/批量删除订单
- 订单状态管理（待处理、生产中、已完成、已交付）
- 优先级设置（1-5级）
- 生产进度可视化

### 3. 物料库存查询
- 物料列表展示（支持搜索、分类筛选、分页）
- 新增物料信息
- 编辑物料信息
- 删除/批量删除物料
- 库存数量监控（低库存预警）
- 物料分类管理（面料、辅料、配件）

### 4. 生产进度跟踪
- 工序进度列表展示
- 按订单ID和状态筛选
- 新增工序进度
- 工序操作（开始、报工、完成、删除）
- 进度可视化（进度条展示）
- 责任人管理

### 5. 产量统计报表
- 每日产量趋势图（折线图）
- 员工产量统计图（柱状图）
- 每日产量详情表格
- 员工产量排名
- 产量记录明细列表
- 按日期范围查询

## 数据库设计

### 核心数据表

| 表名 | 说明 |
|------|------|
| materials | 物料表（存储物料库存信息） |
| production_orders | 生产订单表 |
| order_materials | 订单物料关联表 |
| production_progress | 生产进度表 |
| production_records | 产量记录表 |

### 订单状态
- `PENDING` - 待处理
- `PRODUCING` - 生产中
- `COMPLETED` - 已完成
- `DELIVERED` - 已交付

### 工序状态
- `PENDING` - 待开始
- `IN_PROGRESS` - 进行中
- `COMPLETED` - 已完成

## 项目结构

```
cloths/
├── backend/                    # 后端项目
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/cloths/management/
│   │   │   │   ├── common/         # 通用类（统一响应）
│   │   │   │   ├── config/         # 配置类（跨域、MyBatisPlus）
│   │   │   │   ├── controller/     # 控制器层
│   │   │   │   ├── entity/         # 实体类
│   │   │   │   ├── mapper/         # Mapper 接口
│   │   │   │   └── service/        # 服务层
│   │   │   └── resources/
│   │   │       └── application.yml # 应用配置
│   └── pom.xml                 # Maven 配置
├── frontend/                   # 前端项目
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── api/                # API 接口
│   │   ├── router/             # 路由配置
│   │   ├── utils/              # 工具类（Axios 封装）
│   │   ├── views/              # 页面组件
│   │   │   ├── materials/      # 物料页面
│   │   │   ├── orders/         # 订单页面
│   │   │   ├── progress/       # 进度页面
│   │   │   ├── statistics/     # 统计页面
│   │   │   ├── Dashboard.vue   # 工作台
│   │   │   └── Layout.vue      # 布局组件
│   │   ├── App.vue
│   │   └── main.js
│   ├── babel.config.js
│   ├── package.json
│   └── vue.config.js
├── database/                   # 数据库脚本
│   └── init.sql                # 初始化脚本（含示例数据）
└── README.md
```

## 快速开始

### 环境要求
- JDK 1.8+
- Maven 3.6+
- Node.js 14+
- MySQL 8.0+

### 后端启动

1. **创建数据库并导入数据**
```sql
-- 执行数据库脚本
mysql -u root -p < database/init.sql
```

2. **修改数据库配置**

编辑 `backend/src/main/resources/application.yml`：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/cloths_management
    username: root
    password: your_password  # 修改为你的数据库密码
```

3. **启动后端服务**
```bash
cd backend
mvn clean install
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动

### 前端启动

1. **安装依赖**
```bash
cd frontend
npm install
```

2. **启动开发服务器**
```bash
npm run dev
```

前端服务将在 `http://localhost:3000` 启动

3. **生产构建**
```bash
npm run build
```

## API 接口

### 订单管理接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/orders/page | 分页查询订单列表 |
| GET | /api/orders/{id} | 根据ID获取订单 |
| GET | /api/orders/generateNo | 生成订单编号 |
| POST | /api/orders | 新增订单 |
| PUT | /api/orders | 更新订单 |
| PUT | /api/orders/{id}/status | 更新订单状态 |
| DELETE | /api/orders/{id} | 删除订单 |

### 物料管理接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/materials/page | 分页查询物料列表 |
| GET | /api/materials/list | 查询所有物料 |
| GET | /api/materials/{id} | 根据ID获取物料 |
| POST | /api/materials | 新增物料 |
| PUT | /api/materials | 更新物料 |
| DELETE | /api/materials/{id} | 删除物料 |

### 生产进度接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/progress/page | 分页查询进度列表 |
| GET | /api/progress/order/{orderId} | 根据订单ID查询进度 |
| POST | /api/progress | 新增进度 |
| PUT | /api/progress/{id}/start | 开始工序 |
| PUT | /api/progress/{id}/complete | 完成工序 |
| DELETE | /api/progress/{id} | 删除进度 |

### 产量统计接口
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /api/records/page | 分页查询产量记录 |
| POST | /api/records | 新增产量记录 |
| GET | /api/records/statistics/daily | 每日产量统计 |
| GET | /api/records/statistics/worker | 员工产量统计 |

## 示例数据

数据库初始化脚本包含以下示例数据：

### 物料
- 5种物料：纯棉面料、涤纶线、纽扣、拉链等
- 包含面料、辅料、配件三种分类

### 订单
- 3个生产订单（男士衬衫、女士连衣裙、休闲外套）
- 不同状态（生产中、待处理、已完成）

### 生产进度
- 为订单1和订单2预设了4个工序（裁剪、缝制、整烫、包装）
- 包含不同的完成状态

### 产量记录
- 包含4条产量记录示例
- 用于统计图表展示

## 部署说明

### 本地部署
1. 确保 MySQL 服务已启动
2. 导入数据库脚本
3. 修改数据库连接配置
4. 分别启动后端和前端服务

### 生产部署
1. 后端执行 `mvn clean package` 生成 jar 包
2. 前端执行 `npm run build` 生成 dist 目录
3. 配置 Nginx 反向代理
4. 部署到服务器

## 扩展建议

### 功能扩展
- 用户权限管理（登录认证、角色权限）
- 物料出入库管理
- 成本核算模块
- 消息通知系统
- 报表导出功能

### 技术优化
- 添加 Redis 缓存
- 集成消息队列
- 实现文件上传下载
- 添加接口文档（Swagger/ Knife4j）
- 单元测试覆盖

## 许可证

MIT License
