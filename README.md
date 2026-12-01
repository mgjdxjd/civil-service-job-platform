# 公考岗位智能推荐平台

[![CI](https://github.com/mgjdxjd/civil-service-job-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/mgjdxjd/civil-service-job-platform/actions/workflows/ci.yml)

一个面向公考/事业单位考生的岗位检索与智能推荐系统：岗位库检索与对比、7 因素加权匹配推荐、上岸率与竞争度分析、AI 报考顾问，配套前后台两套界面。

- **后端**：Spring Boot 2.7.9 + Spring Cloud Alibaba（Nacos）微服务，5 个模块、**135 个 REST 接口 / 19 个控制器**
- **数据**：MySQL 8，**30 张表 / 318 个字段 / 62 个二级索引**，MyBatis-Plus
- **前端**：Vue 3 + Element Plus + Pinia + Vite，**29 个页面 / 28 条路由**
- **AI**：DeepSeek Chat 统一调用层，**6 类场景**（岗位解读 / 报考规划 / 智能问答 / 匹配度分析 / 岗位对比 / 备考建议）

> 本项目为本科毕业设计，独立完成。仓库内不含任何真实用户数据与密钥。

## 界面预览

| 用户首页（岗位数 / 注册用户 / 平均上岸率） | AI 报考助手（DeepSeek 对话） |
|---|---|
| ![首页](docs/screenshots/home.png) | ![AI 助手](docs/screenshots/ai-center.png) |
| **岗位对比（多岗横向 + AI 分析）** | **后台数据看板（ECharts）** |
| ![岗位对比](docs/screenshots/post-compare.png) | ![后台看板](docs/screenshots/admin-dashboard.png) |

---

## 功能特性

| 功能域 | 能力 | 接口数 |
|---|---|---|
| 账号与权限 | 注册、登录（BCrypt + JWT 24h）、ADMIN/REVIEWER/USER 三角色、后台用户管理、重置密码 | 15 |
| 岗位与考试 | 岗位 CRUD、上岸率维护、三档推荐（精准/近似/保底）、报考预测、竞争度指数、多岗对比、收藏数定时同步 | 25 |
| 学习资源 | 列表、详情、后台上传、草稿、上下架、下载计数、热门、最新 | 13 |
| 公告通知 | 用户端列表/详情、后台发布、草稿、修改、置顶、归档 | 9 |
| 个人中心 | 资料、收藏、搜索历史、学习记录与统计、站内通知（未读数/已读/批量推送）、订阅 | 32 |
| 数据统计 | 总览、热门排行、地区分布、上岸率趋势、Dashboard、综合看板 | 6 |
| AI 助手 | 岗位解读、报考规划、智能问答、匹配度分析、岗位对比、备考建议 + 历史 | 7 |
| 文件与系统 | 通用/图片/文档/批量上传、删除、配置查询；系统配置、登录日志、操作日志 | 23 |
| 考试反馈 | 提交、我的反馈、全部列表、回复、删除 | 5 |

## 技术栈

**后端**：Java 17 · Spring Boot 2.7.9 · Spring Cloud 2021.0.5 · Spring Cloud Alibaba 2021.0.5.0 · Nacos · Spring Cloud Gateway · OpenFeign · MyBatis-Plus 3.5.3 · MySQL 8 · JWT(jjwt, HS256) · BCrypt · Apache HttpClient · JUnit 5 + Mockito

**前端**：Vue 3.5 · Element Plus 2.14 · Pinia 3 · Vue Router 4 · Axios · ECharts 6 · Vite 8

## 系统架构

```
                         ┌──────────────────────────┐
   Vue 3 (5173)  ──────▶ │  gateway-service :8080   │  JWT 校验 / 角色鉴权 / 11 条路由
                         └───────┬──────────┬───────┘
                                 │          │
              ┌──────────────────┘          └──────────────────┐
              ▼                                                ▼
   ┌────────────────────┐   Feign    ┌──────────────────┐   ┌──────────────────┐
   │ user-service :8081 │◀──────────▶│ exam-service:8082│──▶│  ai-service :8083 │
   │ 账号/资料/收藏/通知 │            │ 岗位/资源/公告/统计│   │ DeepSeek 调用层   │
   └─────────┬──────────┘            └────────┬─────────┘   └────────┬─────────┘
             │                                │                      │
             └──────────────┬─────────────────┴──────────────────────┘
                            ▼
                   MySQL 8 (graduation)          Nacos :8848（注册与发现）
```

## 数据模型

30 张表、318 个字段、62 个二级索引（8 个唯一约束、4 个联合索引，如 `uk_user_post(user_id, post_id)` 保证收藏幂等）。核心表：

| 表 | 说明 |
|---|---|
| `exam_post` | 岗位主表（29 字段：地区、学历、专业要求、招录人数、竞争度、浏览量、收藏数…） |
| `exam_pass_rate` | 历年上岸率，按岗位 × 年份 |
| `sys_user` / `sys_role` | 账号与角色 |
| `user_profile` | 考生画像（专业、学历、应届、意向地区） |
| `user_favorite` / `user_study_record` / `user_search_history` | 收藏、学习记录、搜索历史 |
| `user_notification` / `system_notice` | 站内通知与公告 |
| `ai_chat_history` / `ai_config` | AI 对话留痕与调用配置（模型、温度、max_tokens、API Key） |
| `login_log` / `operation_log` | 登录与操作审计 |

完整建表语句见 [`docs/schema.sql`](docs/schema.sql)（仅结构，无数据）。

## 性能优化

**问题**：岗位主表 29 个字段却只有主键索引，列表与排行查询走全表扫描 + `Using filesort`。

**做法**：用 `EXPLAIN` 定位 5 条高频查询，为 6 张表补 8 个组合索引（`exam_post(exam_type, create_time)`、`exam_post(favorite_count)`、`ai_chat_history(user_id, create_time)` 等）。

| 查询 | 优化前 | 优化后 |
|---|---|---|
| 岗位列表（类型 + 时间排序） | `type=ALL` rows=85 `Using filesort` | `type=ref` rows=6 `Backward index scan` |
| 热门排行（收藏数倒序） | `type=ALL` rows=85 `Using filesort` | `type=index` rows=10 |
| AI 历史 / 通知 / 学习记录 | `type=ALL` + `filesort` | `type=ref`，filesort 消除 |

5 万行压测副本（`EXPLAIN ANALYZE`，合成数据）：

| 查询 | 优化前 | 优化后 | 提升 |
|---|---|---|---|
| 岗位筛选 + 排序 | 22.7 ms | 0.97 ms | ≈ 23× |
| 热门排行 TOP10 | 18.2 ms | 0.04 ms | ≈ 480× |

另：统计接口由「全表加载 + JVM 聚合」改为 SQL 聚合，查库次数 **4 → 2**；并补全 MyBatis-Plus 分页插件，使 `page()` 真正生成 `LIMIT`。

## 快速开始

### 环境要求

- JDK 17+、Maven 3.8+
- MySQL 8（库名 `graduation`）
- Nacos 2.x（`127.0.0.1:8848`，单机模式即可）
- Node.js 18+（前端）

### 1. 建库并导入表结构

```bash
mysql -uroot -p -e "CREATE DATABASE graduation DEFAULT CHARACTER SET utf8mb4;"
mysql -uroot -p graduation < docs/schema.sql
```

### 2. 配置

数据库账号口令走环境变量，默认值仅供本地开发：

```bash
export DB_USERNAME=root
export DB_PASSWORD=你的密码
export JWT_SECRET=至少32位的随机字符串
```

AI 能力需要在 `ai_config` 表里填一行配置（`api_key` 填自己的 DeepSeek Key，`status=1` 启用），代码里不存任何密钥。

### 3. 启动（顺序：Nacos → 业务服务 → 网关）

**方式一：IDEA（推荐）**

分别运行四个主类，注意先起后两个依赖的服务：

| 顺序 | 主类 | 端口 |
|---|---|---|
| 1 | `Nacos`（`startup.cmd -m standalone`） | 8848 |
| 2 | `UserServiceApplication` | 8081 |
| 3 | `ExamServiceApplication` | 8082 |
| 4 | `AiServiceApplication` | 8083 |
| 5 | `GatewayServiceApplication` | 8080 |

**方式二：命令行**

```bash
cd graduation-project-microservice
mvn -Dmaven.test.skip=true clean install          # 首次构建需要联网下载依赖

# 每个服务开一个终端（-pl 指定模块，-am 连带构建 common-core）
mvn -pl user-service    -am spring-boot:run       # :8081
mvn -pl exam-service    -am spring-boot:run       # :8082
mvn -pl ai-service      -am spring-boot:run       # :8083
mvn -pl gateway-service -am spring-boot:run       # :8080
```

> 说明：当前 `pom.xml` 里只声明了 `spring-boot-maven-plugin` 的版本，没有绑定 `repackage`，
> 所以 `mvn package` 产出的是普通 jar，**不能用 `java -jar` 直接启动**（会报 `no main manifest attribute`）。
> 需要可执行 jar 的话，在四个服务模块的 `<build><plugins>` 里加上 repackage 执行即可。

### 4. 前端

```bash
cd frontend
npm install
npm run dev      # http://localhost:5173
```

## 目录结构

```
.
├── graduation-project-microservice/   后端（Maven 多模块）
│   ├── common-core/                   Result 统一响应、JwtUtil
│   ├── gateway-service/               网关：11 条路由 + JWT/角色过滤器
│   ├── user-service/                  账号、资料、收藏、通知、审计
│   ├── exam-service/                  岗位、资源、公告、统计、上传
│   └── ai-service/                    DeepSeek 调用层与对话留痕
├── frontend/                          Vue 3 前端（29 页面 / 28 路由）
├── docs/schema.sql                    数据库表结构（仅结构，无数据）
├── .env.example                       环境变量示例
└── LICENSE
```

## Roadmap

当前版本聚焦功能与查询性能，下面这些是下一步要补的工程化能力：

| 计划 | 说明 |
|---|---|
| 事务与一致性 | 为跨表写入补 `@Transactional` 边界；收藏数同步改为批量更新 |
| 缓存 | 岗位热点数据接入 Redis（`@Cacheable`），降低统计类查询压力 |
| 全局异常与校验 | 统一 `@RestControllerAdvice` + 业务异常码；请求参数补 `@Valid` |
| 测试覆盖 | `ai-service` 已有 7 个用例通过；`exam-service` 的用例基于早期 API，正按当前实现重写 |
| 统计埋点 | 统计页「近 7 天趋势」目前用演示数据，后续接入真实访问埋点 |
| 数据表收敛 | `user_feedbacks`、`study_records` 等 12 张迭代遗留表待清理；通知订阅表待建（功能开发中） |

## License

[MIT](LICENSE)
