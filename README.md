# 护理管理平台

基于 RuoYi-Vue 3.9.2 二次开发的护理/养老管理系统，提供护理项目、护理等级、护理计划、护理任务等业务模块的录入与维护，配套完整的组织架构、权限、字典与日志能力。

> **项目性质**：本项目为 **RuoYi-Vue 开源框架的二次开发**。框架层（权限、代码生成器、定时任务、系统管理等）为 RuoYi 原有实现，
> 业务层的护理模块为本次开发内容。技术选型与目录结构遵循 RuoYi 约定，便于后续跟随上游升级。

## 技术栈

| 层 | 选型 |
|---|---|
| 后端 | Java 17、Spring Boot 3、Spring Security + JWT、MyBatis、Druid |
| 数据库 | MySQL 8 |
| 缓存 | Redis（登录态、验证码、字典缓存） |
| 前端 | Vue 3 + Vite + Element Plus + Pinia + ECharts |
| 构建 | Maven 多模块（后端） / Vite（前端） |

## 后端模块

| 模块 | 说明 | 来源 |
|---|---|---|
| `nursing-admin` | 启动模块、配置、Controller 入口 | 框架 |
| `nursing-common` | 通用工具、注解、异常、分页、Excel | 框架 |
| `nursing-framework` | Security、拦截器、数据源、AOP 日志 | 框架 |
| `nursing-system` | 用户/角色/菜单/部门/字典/日志 | 框架 |
| `nursing-quartz` | 定时任务 | 框架 |
| `nursing-generator` | 代码生成器 | 框架 |
| **`nursing-module`** | **护理业务模块（本次开发）** | **自研** |

护理业务模块包含三个已实现的功能：

| 功能 | 表 | 接口前缀 | 说明 |
|---|---|---|---|
| 护理项目 | `nursing_project` | `/nursing/project` | 项目名称、单价、单位、护理要求、上下架 |
| 护理计划 | `nursing_plan` + `nursing_project_plan` | `/nursing/nursingPlan` | 计划头 + 项目明细（执行时间 / 周期 / 频次），保存时明细整体覆盖 |
| 护理等级 | `nursing_level` | `/nursing/nursingLevel` | 绑定护理计划 + 护理费用，可上下架 |

## 前端模块

`frontend/src/views/nursing/` 下共 19 个功能目录（护理项目、护理计划、护理等级、老人档案、床位、设备、
告警、入住、预约、健康评估、知识库、AI 对话等），接口封装在 `frontend/src/api/nursing/`。

- **已打通后端**：`project`（护理项目）、`nursingPlan`（护理计划）、`nursingLevel`（护理等级）
- **仅前端页面、后端未实现**：其余模块（老人档案、楼层床位、设备、告警、入住、预约、健康评估、知识库、AI 对话等），
  调用会返回 404，且数据库中也还没有对应表，需要先做表设计。

> 说明：本项目是在框架基础上按「项目 → 计划 → 等级」这条护理业务主线补齐后端，
> 这条链路是完整的：等级引用计划、计划引用项目，删除时做了引用校验，不会产生悬空数据。

## 目录结构

```
nursing-platform
├── backend                       # Maven 多模块工程
│   ├── pom.xml
│   ├── nursing-admin                # 启动模块（application*.yml 在此）
│   ├── nursing-common / framework / system / quartz / generator
│   ├── nursing-module     # 护理业务模块（自研）
│   └── sql                       # 建表脚本（含 quartz 表）
├── frontend                      # Vue 3 + Vite
│   ├── src/api/nursing           # 护理模块接口封装
│   ├── src/views/nursing         # 护理模块页面
│   ├── .env.development          # 开发环境变量（含代理前缀）
│   └── vite.config.js
```

## 快速开始

### 1. 准备中间件

- MySQL 8（建库 `nursing`，字符集 utf8mb4）
- Redis 6+

导入表结构：

```bash
mysql -uroot -p nursing < backend/sql/ry_20260417.sql
mysql -uroot -p nursing < backend/sql/quartz.sql
# 护理业务表（如未包含在上面的脚本中，需单独执行 nursing_project 建表语句）
```

### 2. 配置后端

数据库连接支持环境变量注入，未设置时使用本机默认值：

```bash
export DB_HOST=127.0.0.1
export DB_PORT=3306
export DB_NAME=nursing
export DB_USERNAME=root
export DB_PASSWORD=你的密码
export XHZB_PROFILE=./uploadPath      # 文件上传根目录
```

Redis 连接在 `application.yml` 的 `spring.data.redis` 下配置。
登录验证码默认开启（`ruoyi.captchaType: math`）。

### 3. 启动

```bash
# 后端（默认 8080）
cd backend
mvn clean package -DskipTests
java -jar nursing-admin/target/nursing-admin.jar
# 或直接 mvn -pl nursing-admin spring-boot:run

# 前端（默认 80，开发模式 5173）
cd frontend
npm install            # 或 pnpm install
npm run dev            # 开发
npm run build:prod     # 生产构建
```

前端开发环境通过 `vite.config.js` 把 `/dev-api` 代理到 `http://localhost:8080`，无需处理跨域。

## 说明

本项目为个人项目，用于演示在成熟权限框架上做业务模块扩展的完整流程
（表设计 → 代码生成 → 分层实现 → 权限标识 → 前端页面）。
