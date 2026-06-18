# LifeSkillSystem 生活技能内容分享平台

LifeSkillSystem 是一个基于 Spring Boot 的生活技能内容分享平台。项目最初来自课程小组作业中的基础 CRUD 系统，后续重点对后端链路做了工程化升级，补充了认证授权、缓存治理、消息队列、全文检索、排行榜和后台管理等能力。

这个仓库适合作为 Java 后端项目展示：不只展示业务功能，也展示如何把普通内容系统升级成更接近真实后端工程的单体应用。

## 项目亮点

- **安全认证**：基于 Spring Security + JWT 实现无状态登录认证，使用 RBAC 区分普通用户和管理员权限。
- **缓存治理**：使用 Redis Cache Aside 模式缓存高频读数据，并通过空值缓存、SETNX 互斥锁、双重检查、随机 TTL 处理缓存穿透、击穿和雪崩。
- **实时排行榜**：基于 Redis ZSet 维护热门内容榜和作者榜，支持浏览量原子自增和懒加载重建。
- **异步解耦**：使用 RabbitMQ 解耦内容审核、站内通知、操作日志和 ES 同步链路，发布接口响应由约 60ms 优化到约 15ms。
- **全文检索**：基于 Elasticsearch + IK 分词实现文章搜索、字段权重、高亮展示和搜索联想，搜索耗时由 800ms+ 优化到约 30ms。
- **权限加固**：对后台、统计、敏感词、公告管理等接口进行角色级限制，并修复通知已读等水平越权风险。
- **SQL 优化**：重构首页 N+1 查询，将循环查询作者信息改为 LEFT JOIN + LIMIT，SQL 次数由约 40 次降至 16 次。

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 4、Spring MVC |
| 安全认证 | Spring Security、JWT、BCrypt、RBAC |
| 数据访问 | JdbcTemplate、MyBatis、OpenGauss/PostgreSQL、HikariCP |
| 缓存与排行 | Redis、Cache Aside、SETNX、ZSet |
| 消息队列 | RabbitMQ、Topic Exchange、Direct Exchange、Manual ACK |
| 搜索引擎 | Elasticsearch、IK 分词、高亮查询、match_phrase_prefix |
| 前端页面 | Thymeleaf、HTML、CSS、JavaScript、AJAX |
| 构建测试 | Maven、JUnit |

## 功能模块

- 用户注册、登录、资料查看和密码修改
- 内容发布、编辑、删除、详情查看
- 内容敏感词审核和审核状态流转
- 管理员后台、用户管理、内容审核、公告管理、敏感词管理
- 站内通知、未读数量、通知已读
- 全文搜索、搜索高亮、搜索联想、搜索历史和热词
- 热门内容排行榜、热门作者排行榜
- 管理员操作日志审计

## 架构概览

```text
Browser / Thymeleaf / AJAX
        |
Spring Security Filter Chain
        |
Controller -> Service -> DAO / Mapper -> OpenGauss
        |          |             |
        |          |             +-> Elasticsearch
        |          +-> Redis
        +-> RabbitMQ Producer -> Consumer -> DB / Notification / ES
```

核心数据流：

1. 用户发布内容后写入数据库，状态为待审核。
2. 后端向 RabbitMQ 投递 contentId，接口立即返回。
3. 审核消费者二次查库，进行敏感词检查并更新内容状态。
4. 审核完成后投递站内通知消息，并触发 ES 同步消息。
5. ES 同步消费者再次校验数据库中的最新状态，只允许已发布内容进入索引。
6. 浏览内容时更新 Redis ZSet 排行榜分数。

## 本地运行

### 1. 环境要求

- JDK 17+
- Maven 3.8+
- OpenGauss 或 PostgreSQL 兼容数据库
- Redis
- RabbitMQ
- Elasticsearch（如需完整搜索功能）
- IK 分词插件（如需中文分词效果）

### 2. 准备配置文件

仓库不会提交真实 `application.yml`，请复制示例配置：

```bash
cp src/main/resources/application-example.yml src/main/resources/application.yml
```

Windows PowerShell：

```powershell
Copy-Item src\main\resources\application-example.yml src\main\resources\application.yml
```

然后通过环境变量或本地 `application.yml` 配置数据库、Redis、RabbitMQ、Elasticsearch 和 JWT 密钥。

常用环境变量：

| 变量名 | 说明 |
| --- | --- |
| `DB_HOST` / `DB_PORT` / `DB_NAME` | 数据库地址、端口和库名 |
| `DB_USER` / `DB_PASSWORD` | 数据库账号和密码 |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | Redis 配置 |
| `RABBITMQ_HOST` / `RABBITMQ_USER` / `RABBITMQ_PASSWORD` | RabbitMQ 配置 |
| `ES_URIS` / `ES_USER` / `ES_PASSWORD` | Elasticsearch 配置 |
| `JWT_SECRET` | JWT 签名密钥，建议至少 32 字节 |

### 3. 初始化数据库

项目提供公开安全的数据库脚本：

- `docs/sql/schema.sql`：表结构、函数、索引、约束和触发器。
- `docs/sql/init-data.sql`：少量脱敏演示数据，便于本地启动后查看页面效果。

OpenGauss / PostgreSQL 初始化示例：

```bash
psql -h localhost -p 7654 -U your_user -d life_skill_system -f docs/sql/schema.sql
psql -h localhost -p 7654 -U your_user -d life_skill_system -f docs/sql/init-data.sql
```

如果只想使用空库，可以只执行 `schema.sql`。本地全量转储文件不建议提交到 GitHub，避免暴露本地 IP、真实账号、邮箱、操作日志等信息。

### 4. 启动项目

```bash
./mvnw spring-boot:run
```

Windows：

```powershell
.\mvnw.cmd spring-boot:run
```

默认访问地址：

```text
http://localhost:8888
```

## 测试

运行全部测试：

```bash
./mvnw test
```

Windows：

```powershell
.\mvnw.cmd test
```

项目中包含 Redis 缓存、缓存穿透/击穿/雪崩、RabbitMQ 异步审核、ES 搜索同步、排行榜、通知和安全权限相关测试。

## 配置安全说明

仓库仅提供 `application-example.yml`，真实 `application.yml` 已加入 `.gitignore`。本地数据库、中间件连接信息和 JWT 密钥请通过环境变量或本地配置文件填写，不需要提交到仓库。

## 当前已知改进方向

- RabbitMQ 消费失败目前主要是拒绝且不重新入队，生产环境应补充死信队列、重试次数、告警和人工补偿。
- Redis 分布式锁可升级为 UUID + Lua 校验释放，或使用 Redisson。
- ES 可补充全量索引重建脚本，提升搜索服务恢复能力。
- JWT 可进一步加入 Redis 黑名单或 Refresh Token 机制，实现服务端主动失效。
- 数据库初始化脚本可以进一步整理成 Flyway/Liquibase 迁移。

## 简历描述参考

> 基于课程小组项目的生活技能内容分享平台，负责后端核心链路重构与工程化升级。引入 Spring Security + JWT 实现无状态认证与 RBAC 权限控制；使用 Redis 完成高频数据缓存、缓存三大问题治理和 ZSet 实时排行榜；通过 RabbitMQ 解耦内容审核、通知、日志和 ES 同步链路；基于 Elasticsearch + IK 分词实现全文检索和搜索联想，并优化首页 N+1 查询与核心接口性能。
