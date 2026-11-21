# 后端服务（护理养老管理平台）

本目录为基于 **RuoYi-Vue 3.9.2** 二次开发的后端工程，Maven 多模块结构：

| 模块 | 说明 |
|---|---|
| `nursing-admin` | 启动模块与配置文件（`src/main/resources/application*.yml`） |
| `nursing-common` | 通用工具、注解、异常、分页、Excel |
| `nursing-framework` | Security、拦截器、数据源、AOP 操作日志 |
| `nursing-system` | 用户 / 角色 / 菜单 / 部门 / 字典 / 日志 |
| `nursing-quartz` | 定时任务 |
| `nursing-generator` | 代码生成器 |
| `nursing-module` | **护理业务模块（自研）**：护理项目 CRUD |

## 构建与启动

```bash
mvn clean package -DskipTests
java -jar nursing-admin/target/nursing-admin.jar
```

数据库、Redis、上传目录等配置见 `README.md`（项目根目录）与 `application-druid.yml`，
支持通过 `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USERNAME` / `DB_PASSWORD` / `XHZB_PROFILE` 环境变量注入。

完整说明见项目根目录 `README.md`。
