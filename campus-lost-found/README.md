# 基于 Spring Boot 的校园失物招领管理系统

> 23 软工 + 海康 ·《企业级应用开发实践》第 10 组课程设计  
> 技术栈：Spring Boot + Spring Data JPA + MySQL + Redis + Vue 3 + Element Plus

## 一、项目简介

校园里经常发生物品遗失或拾获的情况，信息分散在班级群、表白墙中，失主难以快速找回。本系统面向在校学生与管理员，提供失物/拾物信息发布、分类检索、在线认领申请（拾物）、捡到线索（失物，可上传照片和联系方式）、失主确认收到、招领统计与公告等功能，让每一件失物都能更快回家。

系统采用前后端分离架构：后端提供 RESTful API，使用 Spring Data JPA 操作 MySQL，并使用 Redis 缓存首页统计、分类与公告等热点数据；前端使用 Vue 3 + Element Plus 构建页面，ECharts 展示招领统计数据。

## 交接流程与旧库升级

已有 MySQL 库请先备份，停掉旧服务，在对应库执行 [增量升级脚本](database/upgrade-handover.sql)，再启动新服务。不要对已有数据执行 schema.sql，该文件会重建表。旧版已认领记录保持原状，旧公告如提及管理员审批请在后台更新。

- 失物允许多条线索同时采纳。采纳后双方可联系，物品仍在寻找中，失主拿到后填写找回方式确认完成。
- 拾物同一时间仅允许一人交接。标记已交付后不能直接取消。交接双方可提交争议，管理员在“交接纠纷与记录”中核实并填写处理理由。
- 待交接或待确认满 48 小时后，后台每 15 分钟检查并发送一次站内提醒，不自动释放。消息菜单每分钟刷新。
- 有申请记录的帖子不能编辑或删除。关闭时结束未完成的申请，重新开启后需重新提交。
- 联系方式不在公开列表或统计中返回。私密核验信息仅发布者和管理员可见，图片仍由静态资源服务提供，请勿上传完整身份证件。

## 界面预览（旧版截图）

| 首页 | 失物招领大厅 |
| --- | --- |
| ![首页](docs/screenshots/home.png) | ![失物招领大厅](docs/screenshots/items.png) |
| **物品详情** | **登录页** |
| ![物品详情](docs/screenshots/detail.png) | ![登录页](docs/screenshots/login.png) |
| **管理后台 · 认领审核** | **管理后台 · 物品管理** |
| ![认领审核](docs/screenshots/admin-claims.png) | ![物品管理](docs/screenshots/admin-items.png) |

> 截图使用系统首次启动自动初始化的演示数据生成。

## 二、系统功能模块

| 序号 | 模块 | 主要功能 |
| --- | --- | --- |
| 1 | 用户与权限模块 | 注册、登录、个人资料修改、修改密码；JWT 登录校验；普通用户 / 管理员两种角色权限控制；账号禁用 |
| 2 | 失物 / 拾物信息模块 | 发布失物信息、发布拾物信息、编辑、删除、关闭 / 重新开启；查看详情与浏览量统计 |
| 3 | 物品分类管理模块 | 分类列表展示、新增、编辑、删除；分类被物品引用时禁止删除 |
| 4 | 分类检索模块 | 按类型（失物/拾物）、分类、状态、关键词、地点、丢失/拾取时间范围筛选；分页与多种排序 |
| 5 | 认领申请与审核模块 | 拾物信息下用户提交“认领申请”（填写物品特征与联系方式）；失物信息下用户提交“捡到线索”（描述捡到物品，可上传照片并留下联系方式）；取消申请；发布者核验；交接后失主确认，管理员仅处理争议 |
| 6 | 招领统计与首页模块 | 首页统计卡片、近 6 个月发布趋势折线图、分类分布环形图、热门地点、最新待认领/寻找中信息、认领成功率 |
| 7 | 公告管理模块 | 首页展示启用中的公告；管理员发布、编辑、删除、切换是否展示 |
| 8 | 图片上传模块 | 物品图片上传、预览与替换，限制图片格式与 5MB 大小，静态资源访问 |
| 9 | 用户管理模块（管理员） | 用户分页搜索、启用 / 禁用账号、重置密码 |
| 10 | Redis 缓存模块 | 缓存物品分类、首页统计、公告；数据变更自动清除缓存；Redis 不可用时自动降级查询数据库 |

## 三、技术栈与课程要求对应

| 要求 | 实现 |
| --- | --- |
| Spring Boot 框架 | Spring Boot 3.3.5，Java 17 编译，内嵌 Tomcat |
| Web 应用 | Spring MVC REST API + Vue 3 单页应用（前后端分离） |
| JPA 数据库访问 | Spring Data JPA：`JpaRepository`、`JpaSpecificationExecutor`、方法名派生查询、JPQL 聚合统计、实体关系映射 |
| 数据库 | MySQL 8，5 张业务表；提供 `database/schema.sql`；首次启动自动建表 |
| Redis 缓存 | Spring Cache + Redis 缓存首页统计、分类、公告，TTL 10 分钟，写操作清除缓存；支持 `CACHE_TYPE=simple` 关闭 Redis 依赖 |
| 模板技术 | 前端采用 Vue 3 实现，未使用 Thymeleaf（课程要求中“等技术”为举例，以实际选题说明为准） |
| 分组与人数 | 建议 5 人，每人负责 1-2 个模块，见“小组分工建议” |
| 功能模块数量 | 10 个功能模块，满足 4-6 个以上的要求 |
| 测试 | JUnit 5 + MockMvc + H2，共 8 组集成测试，覆盖登录注册、物品 CRUD 与检索、认领审核、分类公告用户管理、统计与缓存失效、图片上传 |

> 补充：若课程老师明确要求必须使用 Thymeleaf 模板，可将前端页面改为 Thymeleaf 服务端渲染；本系统当前按确认的“Spring Boot + MySQL + Vue”方案实现，Redis 缓存与 JPA 均已实际接入。

## 四、项目结构

```
campus-lost-found/
├── backend/                         # Spring Boot 后端
│   ├── pom.xml
│   ├── mvnw、mvnw.cmd、.mvn/         # Maven Wrapper（可选）
│   ├── src/main/java/com/campus/lostfound/
│   │   ├── LostFoundApplication.java
│   │   ├── common/                  # 统一返回、分页、异常处理
│   │   ├── config/                  # Web、缓存、Jackson、数据初始化
│   │   ├── controller/              # Auth/User/Category/Item/Claim/Announcement/Statistics/Upload
│   │   ├── dto/                     # 请求/响应对象
│   │   ├── entity/                  # User、Category、Item、Claim、Announcement
│   │   ├── repository/              # Spring Data JPA 仓库接口
│   │   ├── security/                # JWT、鉴权拦截器、管理员注解
│   │   └── service/                 # 业务逻辑
│   ├── src/main/resources/application.yml
│   └── src/test/                    # 集成测试（H2 + 本地缓存）
├── frontend/                        # Vue 3 前端
│   ├── package.json
│   ├── vite.config.js
│   └── src/
│       ├── api/                     # Axios 封装与接口定义
│       ├── components/              # 头部、底部、物品卡片、登录布局
│       ├── router/                  # 路由与登录/管理员守卫
│       ├── stores/                  # 登录状态
│       ├── utils/                   # 日期、状态、分类图标等
│       ├── views/                   # 首页、大厅、详情、发布、我的发布、我的申请、登录注册
│       └── views/admin/             # 管理后台各标签页
├── database/schema.sql              # 数据库建表脚本
├── docs/screenshots/                # 系统界面截图
└── README.md
```

## 五、快速开始

### 1. 环境要求

- JDK 17 及以上（项目在 JDK 22 下验证通过）
- Maven 3.9 及以上（IDEA 自带 Maven 也可）
- Node.js 18 及以上（已验证 Node 24）
- MySQL 8.0
- Redis 5.0 及以上（可选，不安装时设置 `CACHE_TYPE=simple`）

### 2. 准备数据库

方式一：让应用自动建库建表（推荐，需要账号有建库权限）：

```sql
CREATE DATABASE IF NOT EXISTS lost_found
  CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

默认 JDBC URL 已带 `createDatabaseIfNotExist=true`，且 `spring.jpa.hibernate.ddl-auto=update`，首次启动会自动建表并初始化演示数据。

方式二：手动导入建表脚本：

```bash
mysql -u root -p lost_found < database/schema.sql
```

演示数据（用户、分类、物品、认领申请、公告）由 `DataInitializer` 在首次启动时自动写入；`database/schema.sql` 只包含表结构，导入后演示数据仍由应用初始化。

### 3. 修改数据库配置

默认配置在 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/lost_found?...
    username: root
    password: 123456
```

可通过环境变量覆盖，无需改动源码：

| 环境变量 | 默认值 | 说明 |
| --- | --- | --- |
| `SERVER_PORT` | `8080` | 后端端口 |
| `DB_URL` | `jdbc:mysql://localhost:3306/lost_found?...` | JDBC 连接串 |
| `DB_USERNAME` | `root` | 数据库用户名 |
| `DB_PASSWORD` | `123456` | 数据库密码 |
| `REDIS_HOST` / `REDIS_PORT` | `localhost` / `6379` | Redis 地址 |
| `CACHE_TYPE` | `redis` | 缓存类型，可选 `redis` / `simple` |
| `JWT_SECRET` | 内置开发密钥 | 生产环境请至少 32 字节 |
| `UPLOAD_DIR` | `./uploads` | 图片上传目录 |
| `INIT_DATA` | `true` | 是否初始化演示数据 |

PowerShell 示例：

```powershell
$env:DB_PASSWORD = "你的数据库密码"
# 如果未安装 Redis，可使用本地缓存：
$env:CACHE_TYPE = "simple"
cd backend
mvn spring-boot:run
```

### 4. 启动 Redis（默认启用）

```bash
redis-server
# 验证
redis-cli ping   # 返回 PONG
```

默认缓存：`categories::all`、`statistics-v2::overview`、`announcements::active`，TTL 10 分钟。新增/修改/删除物品、认领审核、分类或公告变更时会自动清除相关缓存。即使 Redis 未启动，系统也会自动降级为直接查询数据库，不会阻断业务（控制台会打印“缓存读取失败，已降级为查询数据库”警告）。

### 5. 启动后端

```bash
cd backend
mvn spring-boot:run
```

如果本机没有单独安装 Maven，也可以使用项目自带的 Maven Wrapper（首次运行会自动下载 Maven 3.9.9）：

```powershell
# Windows PowerShell
.\mvnw.cmd spring-boot:run
# macOS / Linux
./mvnw spring-boot:run
```

或者在 IDEA 中直接运行 `LostFoundApplication`。启动后访问 `http://localhost:8080/api/statistics/overview` 应返回 JSON 数据。

### 6. 启动前端

```bash
cd frontend
npm install
npm run dev
```

浏览器打开：`http://127.0.0.1:5173`

Vite 已配置 `/api` 与 `/uploads` 代理到 `http://127.0.0.1:8080`。生产构建：

```bash
npm run build
# 输出 frontend/dist
```

### 7. 演示账号

| 角色 | 用户名 | 密码 | 说明 |
| --- | --- | --- | --- |
| 管理员 | `admin` | `admin123` | 审核认领、管理物品分类公告用户 |
| 普通用户 | `zhangxc` | `123456` | 演示学生账号（张鑫诚） |
| 普通用户 | `wangtao` | `123456` | 演示学生账号（王韬） |
| 普通用户 | `qianyucheng` | `123456` | 演示学生账号（钱宇成） |
| 普通用户 | `yewuwen` | `123456` | 演示学生账号（叶吴问） |
| 普通用户 | `shikeliang` | `123456` | 演示学生账号（施科良） |

登录页已提供“点击自动填入”管理员/学生演示账号按钮，方便答辩演示。

### 8. 运行测试

```bash
cd backend
mvn test
# 或使用 Maven Wrapper：.\mvnw.cmd test
```

测试使用 H2 内存数据库和本地内存缓存，不依赖本机 MySQL / Redis，共 8 组集成测试。测试类：`LostFoundIntegrationTest`。

## 六、功能演示建议（答辩路线）

1. 打开首页：展示统计卡片、近 6 个月发布趋势、物品分类分布、最新待认领、校园公告。
2. 以普通用户登录（如 `zhangxc / 123456`），点击“发布信息”，选择“拾物”，填写标题、分类、地点、时间、描述并上传图片，发布后自动跳转详情页。
3. 切换到另一个用户（或新注册用户）：在拾物详情页点击“申请认领”，填写物品特征和联系方式；在失物详情页点击“我捡到了，提供线索”，描述捡到的物品、上传照片并留下联系方式；重复提交会被拦截。
4. 发布者在“我的发布 → 认领记录 / 线索记录”中查看申请人信息和照片。
5. 发布者在详情页选择一名认领人交接，其余人等待。交接前可取消并恢复其他申请。交付后由失主确认收到，其他申请结束。失物发布者可采纳多条线索并亲自确认已找回。
6. 管理员在“物品管理 / 分类管理 / 公告管理 / 用户管理”中演示增删改查；首页统计和公告缓存会在写操作后自动失效并返回最新数据。
7. 在失物招领大厅按类型、分类、关键词、地点、日期范围组合筛选并分页。
8. 执行 `redis-cli keys "*"` 可以看到 `categories::all`、`statistics-v2::overview`、`announcements::active` 等缓存键。

## 七、数据库设计

| 表名 | 说明 | 主要字段 |
| --- | --- | --- |
| `users` | 用户表 | id、username（唯一）、password（BCrypt）、nickname、phone、role（USER/ADMIN）、enabled、created_at |
| `categories` | 物品分类表 | id、name（唯一）、description、created_at |
| `items` | 失物/拾物信息表 | id、title、description、type（LOST/FOUND）、category_id、owner_id、location、event_time、contact、image_url、status（OPEN/HANDOVER/CLAIMED/CLOSED）、view_count、created_at、updated_at |
| `claims` | 认领申请 / 捡到线索与审核表 | id、item_id、applicant_id、description、contact、image_url（捡到物品照片或认领凭证图片）、status（PENDING/WAITING/HANDOVER/DELIVERED/DISPUTED/ACCEPTED/APPROVED/REJECTED/CANCELLED/ENDED）、review_remark、reviewer_id、created_at、reviewed_at |
| `announcements` | 校园公告表 | id、title、content、active、created_at、updated_at |

完整 DDL 见 `database/schema.sql`。实体关系中：Item 多对一 Category/User，Claim 多对一 Item/User（申请人、审核人）。

## 八、接口一览

统一返回：`{ "code": 200, "message": "操作成功", "data": ... }`；除标注“公开”外均需请求头 `Authorization: Bearer <token>`。

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/register` | 公开 | 注册并自动登录 |
| POST | `/api/auth/login` | 公开 | 登录获取 JWT |
| GET | `/api/auth/me` | 登录 | 当前登录用户 |
| PUT | `/api/auth/profile` | 登录 | 修改昵称、手机号 |
| PUT | `/api/auth/password` | 登录 | 修改登录密码（校验当前密码） |
| GET | `/api/items` | 公开 | 分页筛选检索：type、categoryId、status、keyword、location、startDate、endDate、sort、page、size |
| GET | `/api/items/{id}` | 公开 | 物品详情（浏览量 +1） |
| GET | `/api/items/my` | 登录 | 我的发布（分页） |
| POST | `/api/items` | 登录 | 发布失物/拾物 |
| PUT | `/api/items/{id}` | 发布者/管理员 | 修改信息 |
| DELETE | `/api/items/{id}` | 发布者/管理员 | 仅删除无申请且未完成的信息 |
| PATCH | `/api/items/{id}/status` | 发布者/管理员 | 关闭或重开；仅发布者可填写 reason 确认找回或线下归还 |
| POST | `/api/claims` | 登录 | 提交申请：拾物为认领申请，失物为捡到线索（可带 imageUrl 照片） |
| GET | `/api/claims/my` | 登录 | 我的申请（认领申请/捡到线索） |
| GET | `/api/claims/item/{itemId}` | 物品发布者/管理员 | 查看某物品的申请记录 |
| GET | `/api/claims/admin` | 管理员 | 分页查询申请（status、keyword） |
| PATCH | `/api/claims/{id}/review` | 发布者 | 同意交接、采纳线索或驳回 |
| PATCH | `/api/claims/{id}/action` | 当事人或纠纷管理员 | action 可选 deliver、confirm、release、dispute、invalid、withdraw、resolve、reopen。取消交接、标记无效、申请介入及裁决需填写 reason |
| GET | `/api/notices` | 登录用户 | 最近 50 条站内消息 |
| PATCH | `/api/notices/{id}` | 收件人 | 标记已读 |
| PATCH | `/api/claims/{id}/cancel` | 申请人 | 取消待审核申请 |
| GET | `/api/categories` | 公开 | 分类列表（Redis 缓存） |
| POST/PUT/DELETE | `/api/categories...` | 管理员 | 分类增删改 |
| GET | `/api/announcements` | 公开 | 首页启用的公告（Redis 缓存） |
| GET | `/api/announcements/all` | 管理员 | 全部公告 |
| POST/PUT/DELETE | `/api/announcements...` | 管理员 | 公告增删改 |
| GET | `/api/statistics/overview` | 公开 | 首页统计数据（Redis 缓存） |
| GET | `/api/users` | 管理员 | 用户分页搜索 |
| PATCH | `/api/users/{id}/status` | 管理员 | 启用/禁用非管理员账号 |
| PATCH | `/api/users/{id}/reset-password` | 管理员 | 重置密码为 123456 |
| POST | `/api/upload` | 登录 | 上传物品图片（multipart，字段名 file） |

## 九、常见问题

1. **MySQL 连接失败**：检查 MySQL 服务是否启动、`DB_USERNAME` / `DB_PASSWORD` 是否正确、3306 端口是否被占用；MySQL 8 建议保留 URL 中的 `allowPublicKeyRetrieval=true&useSSL=false`。
2. **Redis 没安装 / 未启动**：设置环境变量 `CACHE_TYPE=simple` 即可使用本地内存缓存；或者保持默认 `redis`，Redis 不可用时系统会自动降级为查询数据库，仅控制台输出警告。
3. **前端请求 404 / 跨域**：请确保后端运行在 8080 端口且前端通过 `npm run dev` 启动（使用 Vite 代理）。如修改了后端端口，请同步修改 `frontend/vite.config.js` 中的代理地址。
4. **图片无法显示**：图片保存在后端 `uploads/` 目录，通过 `/uploads/**` 访问；请确认后端进程对上传目录有写权限，并保证前端代理生效。
5. **首次启动没有演示数据**：`DataInitializer` 仅在 `users` 表为空时初始化。如需重新初始化，可清空数据库后重启，或设置 `INIT_DATA=false` 关闭初始化。
6. **端口被占用**：后端可通过 `SERVER_PORT` 调整；前端可在 `vite.config.js` 中修改 `server.port`。
7. **前端依赖安装慢**：可使用国内镜像：`npm install --registry=https://registry.npmmirror.com`。

## 十、小组分工建议（5 人）

| 成员 | 负责模块 | 主要工作 |
| --- | --- | --- |
| 成员 A（组长） | 用户与权限、Redis 缓存、整体架构 | 后端骨架、数据库设计、JWT 登录鉴权、缓存配置、集成与部署 |
| 成员 B | 失物/拾物信息、图片上传 | 物品实体与接口、发布/编辑页面、图片上传与展示 |
| 成员 C | 认领申请与线索审核 | 认领/捡到线索流程、纠纷处理、我的申请、我的发布页面 |
| 成员 D | 分类检索、统计与公告 | 多条件筛选分页、首页统计与 ECharts 图表、公告管理 |
| 成员 E | 用户管理、测试与文档 | 管理后台（用户/分类/公告）、集成测试、README、演示 PPT 与答辩 |

> 可按实际成员情况调整；5 人正好每人负责 1-2 个模块，符合“根据人员调整功能模块”的要求。
