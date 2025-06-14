# 车辆维修管理系统

## 项目简介

车辆维修管理系统是一个基于Spring Boot和MySQL的综合性管理平台，旨在提高车辆维修业务的管理效率，为用户、维修人员和管理员提供便捷的服务。

## 功能特性

### 用户端
- 用户注册和登录
- 车辆信息管理
- 提交维修申请
- 实时查询维修进度
- 查看历史维修记录
- 提交服务评价反馈

### 维修人员端
- 查看分配的维修工单
- 接收或拒绝工单任务
- 记录材料消耗情况
- 更新维修进度
- 查询工时和收入统计

### 管理员端
- 系统用户管理
- 维修人员管理
- 工单全流程管理
- 数据统计分析
- 系统配置维护

## 技术架构

- **后端框架**: Spring Boot 2.7.14
- **数据库**: MySQL 8.0
- **ORM**: Spring Data JPA
- **安全**: Spring Security + JWT
- **API文档**: Swagger/OpenAPI
- **构建工具**: Maven

## 快速开始

### 环境要求

- JDK 11+
- MySQL 8.0+
- Maven 3.6+

### 安装步骤

1. **克隆项目**
```bash
git clone https://github.com/your-repo/vehicle-maintenance-system.git
cd vehicle-maintenance-system
```

2. **创建数据库**
```bash
mysql -u root -p
source database/schema.sql
```

3. **修改配置**

编辑 `src/main/resources/application.yml`，修改数据库连接信息：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/vehicle_maintenance
    username: your_username
    password: your_password
```

4. **运行项目**
```bash
mvn clean install
mvn spring-boot:run
```

5. **访问系统**
- API文档: http://localhost:8080/api/swagger-ui.html
- 健康检查: http://localhost:8080/api/actuator/health

## 项目结构

```
Vehicle_Maintenance_Management_System/
├── src/
│   ├── main/
│   │   ├── java/com/vehicle/maintenance/
│   │   │   ├── controller/     # 控制器层
│   │   │   ├── service/        # 业务逻辑层
│   │   │   ├── repository/     # 数据访问层
│   │   │   ├── entity/         # 实体类
│   │   │   ├── dto/            # 数据传输对象
│   │   │   ├── config/         # 配置类
│   │   │   └── utils/          # 工具类
│   │   └── resources/
│   │       └── application.yml # 配置文件
│   └── test/                   # 测试代码
├── database/
│   ├── schema.sql              # 数据库结构
│   └── ER_diagram.md           # ER图设计
├── docs/
│   └── development_plan.md     # 开发计划
├── pom.xml                     # Maven配置
└── README.md                   # 项目说明
```

## API接口示例

### 用户登录
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "user123",
  "password": "password"
}
```

### 提交维修申请
```http
POST /api/orders
Authorization: Bearer {token}
Content-Type: application/json

{
  "vehicleId": 1,
  "description": "发动机异响，需要检查"
}
```

## 数据库设计

系统包含以下核心数据表：
- `users` - 用户信息表
- `mechanics` - 维修人员表
- `vehicles` - 车辆信息表
- `repair_orders` - 维修工单表
- `material_records` - 材料记录表
- `user_feedback` - 用户反馈表

详细设计请参考 [数据库ER图](database/ER_diagram.md)

## 开发指南

详细的开发计划和任务分解请参考 [开发计划文档](docs/development_plan.md)

## 贡献指南

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 提交 Pull Request

## 许可证

本项目采用 MIT 许可证 - 详见 [LICENSE](LICENSE) 文件

## 联系方式

- 项目负责人: Vehicle Maintenance Team
- Email: support@vehicle-maintenance.com
- 项目地址: https://github.com/your-repo/vehicle-maintenance-system 