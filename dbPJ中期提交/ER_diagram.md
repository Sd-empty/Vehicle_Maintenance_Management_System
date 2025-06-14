# 车辆维修管理系统 ER图设计

## 实体关系图

```mermaid
erDiagram
    USERS ||--o{ VEHICLES : owns
    USERS ||--o| MECHANICS : is
    USERS ||--o{ REPAIR_ORDERS : creates
    USERS ||--o{ USER_FEEDBACK : gives
    USERS ||--o{ OPERATION_LOGS : performs
    
    MECHANICS ||--o{ ORDER_MECHANICS : assigned_to
    MECHANICS ||--o{ MATERIAL_RECORDS : records
    MECHANICS ||--o{ REPAIR_PROGRESS : updates
    
    VEHICLES ||--o{ REPAIR_ORDERS : has
    
    REPAIR_ORDERS ||--o{ ORDER_MECHANICS : contains
    REPAIR_ORDERS ||--o{ MATERIAL_RECORDS : uses
    REPAIR_ORDERS ||--o{ REPAIR_PROGRESS : tracks
    REPAIR_ORDERS ||--o| USER_FEEDBACK : receives
    
    USERS {
        bigint id PK
        string username UK
        string password
        string realName
        string phone
        string email
        string role
        timestamp createdAt
        timestamp updatedAt
    }
    
    MECHANICS {
        bigint id PK
        bigint userId FK
        string workType
        decimal hourlyRate
        string status
        decimal totalHours
        decimal totalIncome
    }
    
    VEHICLES {
        bigint id PK
        bigint userId FK
        string licensePlate UK
        string brand
        string model
        string color
        string vin
        string engineNumber
        date purchaseDate
        timestamp createdAt
    }
    
    REPAIR_ORDERS {
        bigint id PK
        string orderNo UK
        bigint vehicleId FK
        bigint userId FK
        text description
        string status
        decimal totalCost
        decimal laborCost
        decimal materialCost
        decimal estimatedHours
        decimal actualHours
        timestamp createdAt
        timestamp assignedAt
        timestamp startedAt
        timestamp completedAt
    }
    
    ORDER_MECHANICS {
        bigint id PK
        bigint orderId FK
        bigint mechanicId FK
        timestamp assignedAt
        string status
        decimal workHours
        decimal laborCost
    }
    
    MATERIAL_RECORDS {
        bigint id PK
        bigint orderId FK
        bigint mechanicId FK
        string materialName
        decimal quantity
        string unit
        decimal unitPrice
        decimal totalPrice
        timestamp createdAt
    }
    
    REPAIR_PROGRESS {
        bigint id PK
        bigint orderId FK
        bigint mechanicId FK
        text progressDescription
        int progressPercentage
        timestamp createdAt
    }
    
    USER_FEEDBACK {
        bigint id PK
        bigint orderId FK
        bigint userId FK
        int rating
        text comment
        string feedbackType
        timestamp createdAt
    }
    
    OPERATION_LOGS {
        bigint id PK
        bigint userId FK
        string operationType
        string targetTable
        bigint targetId
        json oldValue
        json newValue
        timestamp createdAt
    }
```

## 实体说明

### 1. 用户表 (USERS)
- 存储所有系统用户的基本信息
- 通过role字段区分普通用户、维修人员和管理员
- 支持用户认证和授权

### 2. 维修人员表 (MECHANICS)
- 存储维修人员的专业信息
- 与用户表一对一关系
- 记录工种、时薪、状态等信息

### 3. 车辆表 (VEHICLES)
- 存储用户的车辆信息
- 一个用户可以拥有多辆车
- 车牌号作为唯一标识

### 4. 维修工单表 (REPAIR_ORDERS)
- 核心业务表，记录维修请求
- 跟踪工单状态和费用
- 支持时间追踪

### 5. 工单-维修人员关联表 (ORDER_MECHANICS)
- 实现工单与维修人员的多对多关系
- 支持一个工单分配给多个维修人员
- 记录每个维修人员的工作时间和费用

### 6. 材料记录表 (MATERIAL_RECORDS)
- 记录维修过程中使用的材料
- 支持费用计算和库存管理

### 7. 维修进度表 (REPAIR_PROGRESS)
- 记录维修进度更新
- 支持进度追踪和客户通知

### 8. 用户反馈表 (USER_FEEDBACK)
- 收集用户对维修服务的评价
- 支持服务质量分析

### 9. 操作日志表 (OPERATION_LOGS)
- 记录所有数据变更操作
- 支持数据审计和回溯

## 关系说明

1. **用户与车辆**：一对多关系，一个用户可以拥有多辆车
2. **用户与维修人员**：一对一关系，维修人员是特殊的用户
3. **车辆与工单**：一对多关系，一辆车可以有多个维修记录
4. **工单与维修人员**：多对多关系，通过关联表实现
5. **工单与材料**：一对多关系，一个工单可以使用多种材料
6. **工单与进度**：一对多关系，一个工单可以有多次进度更新
7. **工单与反馈**：一对一关系，一个工单只有一个最终反馈

## 索引设计

1. **主键索引**：所有表的id字段
2. **唯一索引**：username, licensePlate, orderNo
3. **外键索引**：所有外键字段自动创建
4. **业务索引**：
   - users.role：支持按角色查询
   - mechanics.workType：支持按工种查询
   - mechanics.status：支持查询可用维修人员
   - repair_orders.status：支持按状态查询工单
   - repair_orders.createdAt：支持时间范围查询 