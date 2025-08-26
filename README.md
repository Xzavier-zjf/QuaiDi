# 智能快递柜管理系统

## 项目简介

基于Spring Boot + Vue.js的现代化智能快递柜管理解决方案，实现前后端分离架构。

## 主要功能

- **快递存件**: 支持快递包裹的存放，自动分配柜格并生成取件码
- **快递取件**: 通过取件码和收件人电话进行身份验证取件
- **自助查询**: 支持按取件码或快递单号查询包裹信息
- **系统监控**: 实时监控柜格使用状态和统计信息
- **柜格管理**: 可视化柜格状态管理界面

## 技术栈

### 后端
- **框架**: Spring Boot 2.7.17
- **ORM**: MyBatis-Plus 3.5.2
- **数据库**: MySQL 8.0
- **连接池**: Druid
- **API文档**: Knife4j (Swagger3)
- **工具类**: Hutool

### 前端
- **框架**: Vue.js 3
- **UI库**: Bootstrap 5.1.3
- **HTTP客户端**: Axios

## 项目结构

```
QuaiDi/
├── src/main/java/com/quaidi/smartlocker/
│   ├── SmartLockerApplication.java          # 应用启动类
│   ├── common/                              # 通用类
│   │   ├── Result.java                      # 统一响应结果
│   │   └── ResultCode.java                  # 响应状态码
│   ├── config/                              # 配置类
│   │   ├── CorsConfig.java                  # 跨域配置
│   │   ├── GlobalExceptionHandler.java     # 全局异常处理
│   │   ├── Knife4jConfig.java              # API文档配置
│   │   └── MybatisPlusConfig.java           # MyBatis-Plus配置
│   ├── controller/                          # 控制器
│   │   ├── ExpressCompanyController.java   # 快递公司管理
│   │   ├── ExpressPackageController.java   # 快递包裹管理
│   │   └── LockerCompartmentController.java # 柜格管理
│   ├── dto/                                 # 数据传输对象
│   │   ├── PackageDepositRequest.java      # 存件请求
│   │   └── PackagePickupRequest.java       # 取件请求
│   ├── entity/                              # 实体类
│   │   ├── BaseEntity.java                 # 基础实体
│   │   ├── ExpressCompany.java             # 快递公司
│   │   ├── ExpressPackage.java             # 快递包裹
│   │   ├── LockerCompartment.java          # 智能柜格
│   │   └── OperationLog.java               # 操作日志
│   ├── mapper/                              # 数据访问层
│   │   ├── ExpressCompanyMapper.java
│   │   ├── ExpressPackageMapper.java
│   │   ├── LockerCompartmentMapper.java
│   │   └── OperationLogMapper.java
│   ├── service/                             # 业务逻辑层
│   │   ├── impl/                            # 实现类
│   │   ├── ExpressCompanyService.java
│   │   ├── ExpressPackageService.java
│   │   ├── LockerCompartmentService.java
│   │   └── OperationLogService.java
│   └── util/                                # 工具类
│       └── PickupCodeUtil.java              # 取件码生成工具
├── src/main/resources/
│   ├── application.yml                      # 主配置文件
│   ├── application-dev.yml                  # 开发环境配置
│   ├── application-prod.yml                 # 生产环境配置
│   ├── db/schema.sql                        # 数据库初始化脚本
│   └── static/index.html                    # 前端页面
└── pom.xml                                  # Maven配置
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 安装步骤

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd QuaiDi
   ```

2. **创建数据库**
   ```sql
   CREATE DATABASE smart_locker DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
   ```

3. **导入数据库表结构**
   ```bash
   mysql -u root -p smart_locker < src/main/resources/db/schema.sql
   ```

4. **配置数据库连接**
   
   修改 `src/main/resources/application-dev.yml` 中的数据库配置：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/smart_locker?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
       username: root
       password: 你的密码
   ```

5. **启动应用**
   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=dev
   ```

6. **访问应用**
   - 前端界面: http://localhost:8080
   - API文档: http://localhost:8080/api/doc.html

## API接口

### 快递公司管理
- `GET /api/express-companies/active` - 获取所有启用的快递公司
- `GET /api/express-companies/all` - 获取所有快递公司

### 柜格管理
- `GET /api/compartments/all` - 获取所有柜格
- `GET /api/compartments/by-floor` - 按楼层获取柜格
- `GET /api/compartments/statistics` - 获取柜格状态统计

### 快递包裹管理
- `POST /api/packages/deposit` - 存放快递包裹
- `POST /api/packages/pickup` - 取件
- `GET /api/packages/query` - 根据取件码查询包裹
- `GET /api/packages/track/{trackingNumber}` - 根据快递单号查询包裹

## 数据库设计

### 主要表结构

- **express_company**: 快递公司信息
- **locker_compartment**: 智能柜格信息
- **express_package**: 快递包裹信息
- **operation_log**: 操作日志记录

详细的表结构请参考 `src/main/resources/db/schema.sql`

## 开发说明

### 代码规范
- 使用标准的Java命名规范
- 所有公共方法需要添加注释
- 统一使用UTF-8编码

### 测试
```bash
# 运行所有测试
mvn test

# 运行特定测试
mvn test -Dtest="PickupCodeUtilTest"
```

## 许可证

本项目采用 MIT 许可证。