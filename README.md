# AIHOM 审批系统

English | [中文](./README.md)

## 项目简介

AIHOM 审批系统是一个独立部署的 Spring Boot 应用，专门为企业提供智能审批流程管理能力。该系统完全剥离自 JeecgBoot 框架，不依赖任何 JeecgBoot 组件，可独立运行。

### 核心特性

- **审批流程管理**：支持项目申请、审批记录等业务功能
- **Superset 集成**：内置 Apache Superset 仪表板嵌入能力，实现数据可视化审批
- **RESTful API**：基于 Spring Boot + MyBatis-Plus 构建，提供完整的 API 接口
- **JWT 认证**：安全的身份认证与授权机制
- **API 文档**：集成 Knife4j (Swagger 3)，提供交互式 API 文档

## 技术栈

| 分类 | 技术 |
|------|------|
| 框架 | Spring Boot 3.2.1 |
| ORM | MyBatis-Plus 3.5.5 |
| 数据库 | MySQL 8.0 |
| API 文档 | Knife4j (Swagger 3) |
| HTTP 客户端 | OkHttp 4.12.0 |
| JWT | Auth0 java-jwt |

## 项目结构

```
approval-boot/
├── src/main/java/org/aihom/
│   ├── ApprovalApplication.java      # 应用启动类
│   ├── common/
│   │   └── Result.java               # 统一响应封装
│   ├── config/
│   │   └── Knife4jConfig.java        # Swagger 配置
│   └── modules/
│       ├── approval/                 # 审批业务模块
│       │   ├── entity/               # 实体类 (AppProject, AppRecord)
│       │   ├── mapper/               # 数据访问层
│       │   ├── service/              # 业务逻辑层
│       │   ├── controller/           # REST 接口
│       │   └── vo/                   # 值对象
│       ├── superset/                 # Superset 集成模块
│       │   ├── mapper/
│       │   ├── service/
│       │   └── controller/
│       └── system/                   # 系统模块
│           └── controller/           # 登录认证
└── src/main/resources/
    ├── application.yml               # 主配置
    ├── application-dev.yml            # 开发环境配置
    └── sql/
        └── init.sql                  # 数据库初始化脚本
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.8+
- MySQL 8.0+

### 步骤 1：克隆项目

```bash
git clone https://github.com/white-birds/Bi-Springboot.git
cd Bi-Springboot/approval-boot
```

### 步骤 2：配置数据库

修改 `src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    dynamic:
      datasource:
        master:
          url: jdbc:mysql://localhost:3306/approval_boot
          username: root
          password: your_password
```

### 步骤 3：初始化数据库

```bash
mysql -u root -p < src/main/resources/sql/init.sql
```

### 步骤 4：编译运行

```bash
# 编译
mvn clean package -DskipTests

# 运行
java -jar target/approval-boot-1.0.0.jar
```

或直接：

```bash
mvn spring-boot:run
```

### 步骤 5：访问服务

| 服务 | 地址 |
|------|------|
| API 文档 | http://localhost:8081/approval-boot/doc.html |
| Swagger UI | http://localhost:8081/approval-boot/swagger-ui/index.html |

## API 接口文档

### 1. 用户登录

```http
POST /approval-boot/sys/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin"
}
```

### 2. 审批列表查询

```http
GET /approval-boot/approval/appProject/list
```

**Query 参数：**

| 参数 | 类型 | 默认值 | 说明 |
|------|------|--------|------|
| pageNo | int | 1 | 页码 |
| pageSize | int | 10 | 每页条数 |
| title | string | - | 申请标题（模糊查询） |
| type | string | - | 申请类型 |
| status | int | - | 审批状态 |
| applicant | string | - | 申请人（模糊查询） |

### 3. 审批统计

```http
GET /approval-boot/approval/appProject/statistics
```

### 4. Superset 集成

#### 获取仪表板列表

```http
GET /approval-boot/superset/dashboards
```

#### 获取 Guest Token

```http
GET /approval-boot/superset/system-token?dashboardId=xxx
```

## 配置文件说明

### 核心配置项

```yaml
server:
  port: 8081                              # 服务端口
  servlet:
    context-path: /approval-boot         # 上下文路径

spring:
  datasource:
    dynamic:
      primary: master
      datasource:
        master:                          # 主业务数据库
          url: jdbc:mysql://localhost:3306/approval_boot
          username: root
          password: 123456
        superset:                        # Superset 数据库（可选）
          url: jdbc:mysql://localhost:3306/superset
          username: root
          password: 123456

superset:
  url: http://localhost:8088             # Superset 地址
  auth:
    username: admin                      # Superset 用户名
    password: admin                      # Superset 密码
```

## 常见问题

**Q: 启动失败，提示数据库连接错误？**

A: 请确保 MySQL 已启动，且 `application-dev.yml` 中的数据库连接信息正确。

**Q: Superset 集成功能如何使用？**

A: 需要先部署 Apache Superset，然后配置 `superset.url` 和 `superset.auth` 参数。

**Q: 如何修改 JWT 密钥？**

A: 在 `application.yml` 中修改 `jwt.secret` 配置项。

## 许可证

MIT License

---

如有问题，欢迎提交 Issue。
