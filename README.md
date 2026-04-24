# Maya Code Mother 微服务项目

[![Java](https://img.shields.io/badge/Java-21-007396?style=flat&logo=openjdk)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.3-6DB33F?style=flat&logo=spring)](https://spring.io/projects/spring-boot)
[![Vue](https://img.shields.io/badge/Vue-3.5-42b883?style=flat&logo=vue.js)](https://vuejs.org/)

**一个基于 AI 的智能代码生成平台**，采用 Spring Cloud Alibaba 微服务架构，支持用户管理、应用创建、AI 代码生成、网页截图与对象存储等完整功能。

## 项目特色

- **微服务架构**：基于 Nacos 服务注册发现、Dubbo RPC、Higress 网关
- **AI 代码生成**：集成 DeepSeek、Qwen 等大模型，支持流式响应与智能路由
- **前后端分离**：Vue3 + Ant Design Vue 前端，Knife4j API 文档
- **高可用设计**：Redis 缓存 + MySQL 持久化 + Tencent COS 对象存储
- **完整开发运维**：本地开发配置、Docker 部署支持、OpenAPI 代码生成

## 技术栈

### 后端技术组件

| 技术组件              | 推荐版本          | 说明 |
|-----------------------|-------------------|------|
| Java                 | 21+              | 编程语言 |
| Spring Boot          | 3.5.3            | 应用框架 |
| Spring Cloud         | 2023.0.1         | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.1.0       | 阿里云微服务组件 |
| Nacos Server         | 2.3.2            | 服务注册与配置中心 |
| Dubbo                | 3.3.0            | RPC 通信框架 |
| Higress              | 2.1.6            | 云原生网关 |
| MySQL                | 8.x              | 关系型数据库 |
| Redis                | 7.x              | 缓存与 Session 管理 |
| Knife4j              | 4.4.0            | API 文档 |

### 前端技术组件

- **框架**：Vue 3.5 + TypeScript + Vite 7
- **UI**：Ant Design Vue 4
- **状态管理**：Pinia
- **HTTP**：Axios + JSON BigInt
- **其他**：Markdown 渲染、代码高亮、OpenAPI 自动生成 TypeScript 类型

**AI 模型**：DeepSeek Chat/Reasoner、Qwen Turbo（配置在 `application-local.yml`，不对外公开）

## 项目结构

```bash
maya-code-mother-microservice/
├── pom.xml                          # 父项目 POM（Java 21 + Spring Boot 3.5.3）
├── SQL/
│   └── create_table.sql             # 数据库初始化脚本
├── maya-code-mother-common/         # 通用模块（工具类、异常处理、常量、公共响应）
├── maya-code-mother-model/          # 实体类、DTO、VO、枚举、AI模型类型
├── maya-code-mother-client/         # 服务接口定义、内部调用契约
├── maya-code-mother-user/           # 用户服务 (8124, /api/user/**)
├── maya-code-mother-app/            # 应用服务 (8125, /api/app/** + /api/chatHistory/) - 集成 AI 模块
├── maya-code-mother-ai/             # AI 代码生成、模型管理（作为 SDK 集成到 app 服务）
├── maya-code-mother-screenshot/     # 截图服务 (8127, /api/screenshot/**)
└── maya-code-mother-frontend/       # Vue3 前端项目
```

> **注意**：AI 服务因 Dubbo 序列化对 Flux 流式响应的限制及性能考虑，**作为 SDK 模块集成到应用服务中**，不独立占用端口。

**服务划分表**（图1）：

| 服务名称              | 端口和路由前缀              | 主要功能                          | 依赖服务 |
|-----------------------|-----------------------------|-----------------------------------|----------|
| **通用模块**         | -                           | 注解、异常处理、工具类、常量、公共响应类 | - |
| yu-ai-code-common    | -                           | 通用工具与基础类                  | - |
| yu-ai-code-model     | -                           | 实体、DTO、VO、枚举、AI模型类型   | common |
| yu-ai-code-client    | -                           | 服务接口定义、内部调用契约        | common, model |
| **业务服务**         | -                           | -                                 | - |
| yu-ai-code-user      | 8124, `/api/user/**`        | 用户管理、权限认证、用户信息维护  | Redis, MySQL |
| yu-ai-code-app       | 8125, `/api/app/**` `/api/chatHistory/` | 应用管理、聊天历史、项目下载、代码解析保存 | Redis, MySQL, 用户服务, 截图服务 |
| yu-ai-code-ai        | - (集成至 app)              | AI代码生成、模型管理              | AI 大模型 |
| yu-ai-code-screenshot| 8127, `/api/screenshot/**`  | 网页截图、图片处理、对象存储      | 腾讯云 COS |

## 架构图

```mermaid
graph TD
    subgraph 前端 ["前端层"]
        Vue[Vue3 前端<br/>端口: 5173]
    end

    subgraph 网关层 ["网关层"]
        Higress[Higress 网关<br/>端口: 8080<br/>UI: 8001]
    end

    subgraph 微服务层 ["微服务层"]
        User[用户服务<br/>端口: 8124<br/>/api/user/**]
        App[应用服务<br/>端口: 8125<br/>/api/app/** + /api/chatHistory/<br/>集成AI模块]
        Screenshot[截图服务<br/>端口: 8127<br/>/api/screenshot/**]
    end

    subgraph 基础设施层 ["基础设施层"]
        MySQL[(MySQL<br/>3306)]
        Redis[(Redis<br/>6379)]
        Nacos[Nacos<br/>服务注册中心<br/>8848]
        COS[腾讯云 COS<br/>对象存储]
    end

    %% 数据流
    Vue -->|HTTP 请求| Higress
    Higress -->|路由转发| User
    Higress -->|路由转发| App
    Higress -->|路由转发| Screenshot

    %% 服务注册
    User -->|服务注册| Nacos
    App -->|服务注册| Nacos
    Screenshot -->|服务注册| Nacos

    %% 基础设施依赖
    User -->|持久化| MySQL
    App -->|持久化| MySQL
    User -->|缓存/Session| Redis
    App -->|缓存/Session| Redis
    Screenshot -->|图片存储| COS

    %% 内部调用
    App -.->|调用| Screenshot
    App -.->|AI集成| AI[AI代码生成<br/>集成在应用服务中]

    classDef frontend fill:#e8f5e9,stroke:#2e7d32,stroke-width:2px
    classDef gateway fill:#fff3e0,stroke:#f57c00,stroke-width:2px
    classDef service fill:#e3f2fd,stroke:#1976d2,stroke-width:2px
    classDef infra fill:#f3e5f5,stroke:#7b1fa2,stroke-width:2px

    class Vue frontend
    class Higress gateway
    class User,App,Screenshot service
    class MySQL,Redis,Nacos,COS,AI infra
```

**架构说明**（对应原图2）：

- **前端** → **Higress网关**（统一入口）→ **微服务层**
- **微服务** 均向 **Nacos** 注册，发现彼此服务
- **应用服务** 集成 AI 模块（因流式响应和 Dubbo 序列化限制，未独立部署）
- **基础设施**：MySQL 持久化、Redis 缓存、Nacos 注册中心、腾讯云 COS 对象存储

**技术栈版本表**（图3）已整合至上方「技术栈」表格。

## 快速开始

### 1. 环境准备

必需环境：
- Java 21
- Maven 3.8+
- Node.js 18+ 
- Docker + Docker Desktop (Higress)
- MySQL 8 + Redis
- Nacos Server 2.3.2

### 2. 启动基础设施

```bash
推荐直接安装Docker Desktop（https://www.docker.com/products/docker-desktop/），会自动安装Docker 以及可视化管理软件。
但是要注意，Windows上想运行Docker的话，必须要安装WSL(Linux子系统)，参考安装文档（https://learn.microsoft.com/zh-cn/windows/wsl/install），也可以在github上搜WLS下载msi文件。
docker安装完成后，运行下面命令：
# 启动 Higress 网关（推荐）
docker run -d --rm --name higress-ai \
  -v ${PWD}:/data -e O11Y=on \
  -p 8001:8001 -p 8080:8080 -p 8443:8443 \
  higress-registry.cn-hangzhou.cr.aliyuncs.com/higress/all-in-one:latest
```

**Higress 端口**：

- 8001：控制台 UI
- 8080：HTTP 网关入口（前端代理目标）
- 8443端口:网关HTTPS协议入口

### 3. 数据库初始化

```bash
# 执行初始化脚本
mysql -h127.0.0.1 -uroot -p < SQL/create_table.sql
```

数据库名称：`maya_code_mother`

### 4. 后端配置与启动

需要修改**用户模块(maya-code-mother-user)**的application.yml的数据库配置

```yml
spring:
  application:
    name: maya-code-mother-user
  # session
  session:
    store-type: redis
    # 30 days expire
    timeout: 2592000
  # mysql
  datasource:
    driver-class-name: com.mysql.cj.jdbc.Driver
    url: jdbc:mysql://192.168.56.10:3306/maya_code_mother #修改成实际的数据库地址和数据库名
    username: root # 用户名修改
    password: root # 密码修改
  # redis
  data:
    redis:
      host: 192.168.56.10 # redis修改
      port: 6379 
      database: 0 # 使用那个库
      password: #有密码就写，没有就空着
```

需要修改**截图服务(maya-code-mother-screenshot)**下创建application-local.yml文件[如何使用对象存储 COS ](https://cloud.tencent.com/developer/article/1947287)

```yml
#除了常规修改还要创建application-local.yml并填好下面内容
# 另外创建一个application-local.yml文件在application.yml一个目录下
# 添加 COS 对象存储配置（需要从腾讯云获取）
cos:
  client:
    host: < 你对象存储的域名 >
    secretId: <你对象存储的 secretId>
    secretKey: <你对象存储的 secreteky>
    region: < 对象存储所在的城市 >
    bucket: < 对象存储的容器名 >
```

应用服务除了需要修改数据库配置还需要在application.yml的同一目录的下创建application-local.yml并填好下面内容

```yml
# AI
langchain4j:
  open-ai:
    chat-model: #AI模型配置
      base-url: https://api.deepseek.com #这里实例是deepseek模型，根据你的模型地址来
      api-key: <Your API Key> # 你的APIkey
      model-name: deepseek-chat # 你需要调用模型的名称，这里是大语言模型
      log-requests: true
      log-responses: true
      max-tokens: 8192 
      max-retries: 3
    streaming-chat-model: #流式输出AI模型配置，可以与上面的一致，也可以使用不同ai模型
      base-url: https://api.deepseek.com #这里实例是deepseek模型，根据你的模型地址来
      api-key: <Your API Key> # 你的APIkey
      model-name: deepseek-chat # 你需要调用模型的名称，这里是大语言模型
      max-tokens: 8192
      log-requests: true
      log-responses: true
    # 推理 AI 模型配置（用于复杂的推理任务）
    reasoning-streaming-chat-model:
      base-url: https://api.deepseek.com #这里实例是deepseek模型，根据你的模型地址来
      api-key: <Your API Key> # 你的APIkey
      model-name: deepseek-reasoner # 这里推荐使用推理模型，当然学习使用可以用大语言模型
      max-tokens: 32768
      temperature: 0.1
      log-requests: true
      log-responses: true
    # 智能路由 AI 模型配置（用于简单的分类任务）
    routing-chat-model:
      base-url: https://api.deepseek.com
      api-key: <Your API Key>
      model-name: deepseek-chat
      log-requests: true
      log-responses: true
      max-tokens: 100
```

**注意**：`application-local.yml` 文件**不会对外公开**（已加入 .gitignore）。

```bash
# 1. 安装依赖
mvn clean install -DskipTests

# 2. 启动服务（推荐顺序）
cd maya-code-mother-user && mvn spring-boot:run
cd maya-code-mother-screenshot && mvn spring-boot:run  
cd maya-code-mother-app && mvn spring-boot:run
```

**关键配置**（application-local.yml 示例，**请替换敏感信息**）：

```yaml
spring:
  datasource:
    url: jdbc:mysql://127.0.0.1:3306/maya_code_mother?useSSL=false&serverTimezone=Asia/Shanghai
    username: root
    password: [YOUR_DB_PASSWORD]
  data:
    redis:
      host: 127.0.0.1
      port: 6379
      password: [YOUR_REDIS_PASSWORD]

# AI 配置示例（DeepSeek / 通义千问）
langchain4j:
  open-ai:
    chat-model:
      base-url: https://api.deepseek.com
      api-key: sk-[YOUR_DEEPSEEK_KEY]
      model-name: deepseek-chat
```

### 5. 前端启动

```bash
# node.js版本20+
cd maya-code-mother-frontend
npm install
npm run dev
```

**修改前端代理**（`vite.config.ts`）：
```ts
server: {
  proxy: {
    '/api': {
      target: 'http://127.0.0.1:8080',  # Higress 网关地址
      changeOrigin: true,
      secure: false,
    }
  }
}
```

### 6. 访问地址

- **前端页面**：http://localhost:5173
- **用户服务文档**：http://localhost:8124/api/doc.html
- **应用服务文档**：http://localhost:8125/api/doc.html
- **Higress 控制台**：http://localhost:8001
- **Nacos 控制台**：http://localhost:8848/nacos (nacos/nacos)

## 项目模块说明

- **maya-code-mother-common**：工具类、异常处理、公共响应
- **maya-code-mother-model**：实体、DTO、VO、枚举
- **maya-code-mother-client**：Feign/Dubbo 接口定义
- **maya-code-mother-user**：用户认证、权限管理
- **maya-code-mother-app**：核心业务 + 集成 AI 代码生成
- **maya-code-mother-ai**：AI 模型管理与代码生成逻辑
- **maya-code-mother-screenshot**：网页截图与腾讯云 COS 存储
- **maya-code-mother-frontend**：Vue3 + Ant Design Vue 管理后台与聊天界面

## 开发命令

**前端**：
```bash
cd maya-code-mother-frontend
npm run dev          # 开发
npm run build        # 打包
npm run openapi2ts   # 更新 TypeScript 接口类型
npm run lint         # 代码检查
```

**后端**：
```bash
mvn clean compile    # 编译检查
mvn spring-boot:run  # 启动单个服务
```

## 部署说明

1. 打包所有服务：`mvn clean package -DskipTests`
2. 部署 Nacos、MySQL、Redis
3. 通过 Higress 配置路由规则
4. **[待补充]** 完整 `docker-compose.yml`、K8s 部署脚本、CI/CD 配置

## 注意事项

- `application-local.yml` 包含数据库密码、AI API Key、COS 密钥等敏感信息，已配置不提交 Git
- AI 服务未独立部署，作为模块集成在应用服务中（避免 Dubbo 流式响应问题）
- 前端代理地址需指向 Higress 网关（8080）
- 接口文档使用 Knife4j + SpringDoc

---

**文档维护**：

如需补充特定模块细节、部署脚本、架构优化或其他内容，请随时告知。
