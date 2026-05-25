# 智能快递柜管理系统

基于 Spring Boot、MyBatis-Plus、MySQL 和静态 Vue 3 页面的智能快递柜管理系统。系统覆盖快递存件、取件、查询、柜格维护、超期预警、通知记录、运营看板和实时柜体可视化，适合作为课程设计、毕业设计或小型管理系统原型。

## 主要功能

- **智能存件**：录入快递单号、收寄件信息和包裹尺寸，系统自动分配兼容柜格并生成取件码。
- **智能柜格分配**：小件可用小/中/大柜，中件可用中/大柜，大件仅用大柜；柜格占用使用条件更新，避免并发抢占同一柜格。
- **快递取件**：通过取件码和收件人电话验证身份，取件成功后自动释放柜格。
- **自助查询**：支持按取件码+手机号查询，也支持按快递单号查询。
- **运营看板**：展示柜格使用率、今日存件、今日取件、临期件、超期件、异常件和尺寸余量。
- **实时柜体可视化**：首页按楼层展示快递柜门状态，区分可用、占用、维护，并每 15 秒刷新。
- **包裹生命周期管理**：支持已存放、已取走、已过期、异常件状态；管理员可标记异常件并完成处理。
- **超期预警与通知记录**：管理员可触发超期扫描，系统模拟存件通知、临期提醒、超期提醒和异常通知。
- **柜格管理**：管理员可新增、编辑、删除柜格，支持筛选和批量维护状态调整。

## 技术栈

### 后端

- Spring Boot 2.7.17
- MyBatis-Plus 3.5.2
- MySQL 8.0
- Druid 数据源
- Hutool

### 前端

- Vue 3 CDN 版
- Bootstrap 5.1.3
- Axios
- 静态单页：`src/main/resources/static/index.html`

## 目录结构

```text
src/main/java/com/quaidi/smartlocker/
├── controller/        # REST 接口
├── dto/               # 请求对象
├── entity/            # 实体类
├── mapper/            # MyBatis-Plus Mapper
├── service/           # 业务服务
├── config/            # Web、CORS、MyBatis 配置
└── util/              # 工具类

src/main/resources/
├── application.yml
├── application-dev.yml
├── db/
│   ├── schema.sql                 # 新库完整初始化脚本
│   └── upgrade-smart-locker.sql   # 旧库升级脚本
└── static/index.html
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- MySQL 8.0+

### 1. 配置数据库连接

默认开发环境配置在 `src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/smart_locker?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: 123456
```

如本机密码不同，请先修改该文件。

### 2. 初始化数据库

如果是第一次创建数据库，执行完整脚本：

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

如果你已经导入过旧版数据库，只需要执行升级脚本：

```bash
mysql -u root -p smart_locker < src/main/resources/db/upgrade-smart-locker.sql
```

PowerShell 不支持 Bash 风格的 `<` 重定向时，可使用：

```powershell
Get-Content src\main\resources\db\upgrade-smart-locker.sql | mysql --default-character-set=utf8mb4 -u root -p smart_locker
```

### 3. 启动项目

```bash
mvn spring-boot:run
```

或先打包再运行：

```bash
mvn package
java -jar target/smart-express-locker-1.0.0.jar
```

### 4. 访问系统

请通过 HTTP 地址访问：

- 前端页面：[http://127.0.0.1:8080](http://127.0.0.1:8080)
- 后端接口示例：[http://127.0.0.1:8080/api/express-companies/active](http://127.0.0.1:8080/api/express-companies/active)

不要直接打开 `src/main/resources/static/index.html` 的 `file:///...` 路径，否则浏览器会把 `/api/...` 解析成文件路径并触发 CORS 错误。页面已做本地文件兜底，但推荐始终通过 Spring Boot 服务访问。

## 默认账号

管理员登录：

```text
用户名：admin
密码：admin123
```

如果你在页面中修改过管理员密码，请以数据库中的新密码为准。`schema.sql` 中默认密码使用 `PasswordUtil.simpleEncrypt("admin123")` 生成。

## 主要接口

### 快递公司

- `GET /api/express-companies/active`：获取启用快递公司
- `GET /api/express-companies/all`：获取全部快递公司

### 柜格

- `GET /api/compartments/all`：获取所有柜格
- `GET /api/compartments/by-floor`：按楼层获取柜格
- `GET /api/compartments/statistics`：柜格状态统计
- `POST /api/compartments`：新增柜格，管理员
- `PUT /api/compartments/{id}`：更新柜格，管理员
- `PUT /api/compartments/batch-status`：批量更新柜格状态，管理员

### 包裹

- `POST /api/packages/deposit`：存件
- `POST /api/packages/pickup`：取件
- `GET /api/packages/query`：按取件码和手机号查询
- `GET /api/packages/track/{trackingNumber}`：按快递单号查询
- `GET /api/packages/list`：管理员筛选包裹列表
- `POST /api/packages/scan-expired`：管理员超期扫描
- `PUT /api/packages/{id}/exception`：管理员标记异常件
- `PUT /api/packages/{id}/exception/complete`：管理员完成异常件处理

### 看板与通知

- `GET /api/dashboard/overview`：运营看板统计
- `GET /api/notifications/list`：通知记录列表，管理员

## 测试

```bash
mvn test
```

当前测试覆盖：

- 取件码生成与格式校验
- 智能柜格尺寸兼容策略
- 并发抢占柜格时的条件占用重试

## 开发注意

- `target/`、`.idea/`、`.vscode/`、`.playwright-cli/` 等本地构建和工具产物已加入 `.gitignore`。
- 如果仓库历史中已经跟踪了 `target/` 或 IDE 文件，仅新增 `.gitignore` 不会自动取消跟踪，需要单独从索引中移除。
- 本项目的通知为系统内模拟通知，不接入真实短信平台或硬件开锁设备。

## 需求分析

完整需求分析见 [REQUIREMENTS.md](REQUIREMENTS.md)。
