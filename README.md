# 基于 Spring Cloud 的农产品溯源系统

> 毕业设计工程骨架 · 已在本机（Windows 11 + JDK 23 + MySQL 8.0.15）完整跑通

系统按“生产 → 检测 → 加工 → 仓储 → 物流 → 销售”的链条组织数据，为每一批农产品生成唯一溯源码，
消费者输入溯源码即可查看全链路档案；后台按角色区分管理员、企业、农户三类用户。

---

## 一、技术栈（均为本机实测版本）

| 层次 | 技术 | 版本 |
|---|---|---|
| 运行环境 | OpenJDK | 23.0.1 |
| 构建 | Maven（IDEA 内置） | 3.9.8 |
| 基础框架 | Spring Boot | 3.3.5 |
| 微服务 | Spring Cloud | 2023.0.3 |
| 注册中心 | Netflix Eureka | 随 Spring Cloud |
| 网关 | Spring Cloud Gateway | 随 Spring Cloud |
| 服务调用 | OpenFeign | 随 Spring Cloud |
| 持久层 | MyBatis-Plus | 3.5.7 |
| 数据库 | MySQL | 8.0.15（独立实例，端口 3307） |
| 缓存 | Caffeine（Spring Cache 注解） | 随 Spring Boot |
| 鉴权 | JJWT | 0.12.6 |
| 消费者端 | 溯源查询页（原生 HTML + JS，`/`） | - |
| 管理端 | Vue 3 + Vite + Element Plus（`/admin/`） | Vue 3.4 / Vite 5.4 / Element Plus 2.8 |

> **为什么注册中心用 Eureka 而不是 Nacos**：本机无法访问 GitHub，Nacos 服务端只有 GitHub Release 提供下载，
> 而 Eureka 是纯 Maven 依赖，可以从中央仓库/阿里云镜像直接拉取。两者在“服务注册与发现”能力上等价，
> 论文里可以作为架构选型对比的一节来写。

---

## 二、模块与端口

| 模块 | 端口 | 职责 |
|---|---|---|
| `farm-eureka` | 8761 | 注册中心，查看实例列表：http://localhost:8761 |
| `farm-gateway` | 8080 | 统一入口：路由转发 + JWT 鉴权 + 角色校验（ADMIN）+ 管理端静态页 |
| `farm-auth-service` | 8081 | 登录、JWT 签发、用户与角色（增删改）、数据字典 |
| `farm-production-service` | 8082 | 农户、企业、基地、地块、品类、产品、批次、农事、检测（含报告上传）、投入品 |
| `farm-circulation-service` | 8083 | 加工批次、包装、仓库、出入库、物流、经销商、销售、召回 |
| `farm-trace-service` | 8084 | 溯源码生成、溯源聚合查询（Feign + Caffeine）、看板统计 |
| `farm-common` | - | 统一响应 `R`、全局异常、JWT 工具、通用 CRUD 控制器 |
| `dev/mysql` | 3307 | 独立 MySQL 实例（不占用你原有的 3306） |

调用链：`浏览器 → 网关(8080) → 溯源服务(8084) → OpenFeign → 生产服务(8082) / 流通服务(8083)`

---

## 三、快速开始

### 1. 启动数据库

```bat
dev\start-db.cmd
```
首次启动会检测到空数据目录并自动初始化（`--initialize-insecure`），之后直接启动。

### 2. 初始化库表与演示数据

```bat
dev\init-db.cmd
```
执行 `sql/schema.sql`（29 张表）和 `sql/data.sql`（一套完整的苹果溯源演示数据）。

> 数据库账号：`farm / Farm@2026`（应用使用），`root / Root@2026`（管理用）。
> 若 `init-db.cmd` 提示 root 密码错误，说明实例是旧的空密码状态，先执行：
> `"C:\MySQL\mysql-8.0.15-winx64\bin\mysql.exe" -h127.0.0.1 -P3307 -uroot --skip-password -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH mysql_native_password BY 'Root@2026';"`

### 3. 构建

```bat
dev\build.cmd
```
等价于 `mvn -s dev\settings.xml -DskipTests package`（`settings.xml` 里配了阿里云镜像）。

### 4. 启动全部服务

```bat
dev\start-all.cmd
```
按 eureka → gateway → auth → production → circulation → trace 的顺序在**后台静默启动**（每步有等待，不弹窗口，日志写入 `dev\logs\*.log`），
启动完成后访问：

- 消费者溯源查询页：http://localhost:8080
- 管理端：http://localhost:8080/admin/（admin / 123456）
- 注册中心：http://localhost:8761
- 停止全部服务：`dev\stop-all.cmd`；服务日志：`dev\logs\eureka.log`、`gateway.log`、`trace.log` 等

**演示账号**：`admin / 123456`（管理员）、`lvyuan / 123456`（企业）；管理端登录页与消费者首页均可自助注册（默认农户角色）
**演示溯源码**：`FT2026000001`

### 5. IDEA 终端一键启动（推荐）

在 IDEA 中打开 `farm-trace` 目录，按 `Alt+F12` 打开终端（默认当前目录即项目根），执行：

```bat
dev\run.cmd
```

脚本会依次：启动 MySQL(3307) → 检查数据库（缺失或为空时自动执行 `init-db`）→ 检查 jar（缺失时自动 `build.cmd`）→ 启动 6 个服务。

- PowerShell 终端请写 `.\dev\run.cmd`（也可以用 `cmd /c dev\run.cmd`）
- 手动分步执行：`dev\start-db.cmd` → `dev\init-db.cmd` → `dev\build.cmd` → `dev\start-all.cmd`
- 停止全部服务：`dev\stop-all.cmd`；服务日志：`dev\logs\eureka.log`、`gateway.log`、`trace.log` 等
- IDEA 终端继承启动时的环境变量；若 `java` / `mvn` / `node` 找不到，完全退出 IDEA 再重新打开即可（本机用户 PATH 已配置）

---

## 四、验证接口（curl）

```bash
# 1) 登录拿 token
curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d "{\"username\":\"admin\",\"password\":\"123456\"}"

# 2) 带 token 访问受保护接口
curl http://localhost:8080/api/batch/1/detail -H "Authorization: Bearer <token>"

# 3) 不带 token 会被网关拦截（HTTP 401）
curl -i http://localhost:8080/api/batch/1/detail

# 4) 溯源查询（公开接口，无需 token）
curl http://localhost:8080/api/trace/FT2026000001
```

> PowerShell 5.1 的 `Invoke-RestMethod` 会把 JSON 按 ISO-8859-1 解码导致中文乱码，
> 用浏览器、Postman 或 curl 查看即可；也可在代码里显式按 UTF-8 解析。

### 压测（JMeter，可选）

```bat
dev\jmeter-test.ps1
```
一键跑 3 个场景（经网关冷缓存 / 经网关热缓存 / 直连 8084 热缓存），
参数：50 线程、加压 2 s、持续 20 s、100 个溯源码。实测结果见 `docs\性能测试-初稿.md`。

手动跑（服务已启动时）：
```bat
cd farm-trace\jmeter
jmeter -n -t farm-trace-load-test.jmx -Jthreads=50 -Jramp=2 -Jduration=20 -Jport=8080 -l result.jtl
```
GUI 查看：`jmeter -t farm-trace-load-test.jmx` 里右键 Test Plan 添加 Summary Report / Aggregate Report。

### 一键自测（可选）

```bat
powershell -NoProfile -ExecutionPolicy Bypass -File dev\e2e-test.ps1
```
脚本会自动：起数据库 → 建表灌数据 → 启动 6 个服务 → 验证登录 / 401 拦截 / 全链路溯源 / 演示页 →
输出结果 → 关闭所有进程。本机实测输出：

```
OK  mysql 3307 up
OK  database ready, table count = 27
OK  eureka 8761 up after 13s
OK  gateway 8080 up after 12s
OK  eureka registered services = 5
OK  login code=200 user=admin role=ADMIN token.length=171
OK  protected api /api/batch/1/detail code=200 batchNo=BATCH2026001
OK  unauthorized request rejected: 401
OK  trace query code=200
    product=红富士苹果（5kg 礼盒） batch=BATCH2026001 records=4 inspection=合格
    process=JH2026001 logistics=LG2026001 nodes=3 events=7 scanCount=1
OK  demo page http=200
OK  admin page http=200
OK  dict api code=200 record_type items=5
OK  recall api code=200 items=1
OK  degradation: http 200, productionError captured
OK  cache fix: recovered after restart
```

---

## 五、目录结构

```
farm-trace/
├─ pom.xml                      父 POM（统一版本、Lombok 注解处理配置）
├─ sql/
│  ├─ schema.sql                29 张表建表脚本（utf8mb4）
│  └─ data.sql                  演示数据
├─ dev/
│  ├─ start-db.cmd / stop-db.cmd    独立 MySQL 实例（3307）
│  ├─ init-db.cmd                   建库 + 建表 + 灌数据
│  ├─ build.cmd                     一键构建
│  ├─ start-all.cmd / stop-all.cmd  一键启停 6 个服务
│  ├─ settings.xml                  Maven 阿里云镜像
│  └─ mysql/                        my.ini + data + log（data 已加入 .gitignore）
├─ frontend/                    Vue 3 管理端源码（构建后复制到网关 static/admin）
├─ farm-eureka/                 注册中心
├─ farm-gateway/                网关 + 静态演示页（resources/static/index.html）
├─ farm-auth-service/           登录、用户
├─ farm-production-service/     生产环节
└─ farm-circulation-service/    流通环节
└─ farm-trace-service/          溯源查询（Feign + 缓存）
```

---

## 六、数据库设计（29 张表）

| 分组 | 表 | 说明 |
|---|---|---|
| 权限（3） | `sys_user` `sys_role` `sys_user_role` | 用户、角色、关联 |
| 生产（11） | `t_farmer` `t_enterprise` `t_base` `t_plot` `t_category` `t_product` `t_batch` `t_farming_record` `t_input_material` `t_input_usage` `t_inspection` | 主体、产地、品类、批次、农事、投入品、检测 |
| 流通（8） | `t_process_batch` `t_package` `t_warehouse` `t_stock_record` `t_logistics` `t_logistics_node` `t_dealer` `t_sale_order` | 加工、包装、仓储、物流、经销、销售 |
| 溯源（5） | `t_trace_code` `t_trace_event` `t_scan_log` `t_attachment` `t_operation_log` | 溯源码、事件时间轴、查询日志、附件、操作日志 |
| 基础（2） | `t_dict` `t_recall` | 数据字典、召回记录（闭环） |

核心链路：`t_batch` → `t_farming_record` / `t_inspection` → `t_process_batch` → `t_package`
→ `t_sale_order` → `t_dealer` / `t_logistics` → `t_trace_code`（一码对应一个包装）→ `t_trace_event`（时间轴）

---

## 七、接口清单

| 服务 | 方法与路径 | 说明 |
|---|---|---|
| auth | `POST /api/auth/login` | 登录，返回 JWT |
| auth | `GET /api/auth/info` | 当前用户（需 token） |
| auth | `GET /api/auth/users` | 用户列表（仅 ADMIN） |
| auth | `POST/PUT /api/auth/users`、`DELETE /api/auth/users/{id}` | 用户增改删（仅 ADMIN，密码 BCrypt） |
| auth | `GET /api/auth/roles` | 角色列表（仅 ADMIN） |
| auth | `GET /api/dict/type/{dictType}` | 按类型取字典项（下拉框） |
| production | `GET /api/batch/{id}/detail` | **批次全量档案**（供溯源服务 Feign 调用） |
| production | `GET /api/batch/count` | 批次总数（看板用） |
| production | `GET /api/farming/by-batch/{batchId}` | 某批次农事记录 |
| production | `GET /api/inspection/by-batch/{batchId}` | 某批次检测报告 |
| production | `POST /api/inspection/upload` | **上传检测报告**（pdf/jpg/png，≤10MB） |
| production | `GET /files/**` | 上传文件静态访问（公开） |
| circulation | `GET /api/process/by-batch/{batchId}` | **按批次聚合加工/包装/销售/物流**（供 Feign 调用） |
| circulation | `GET /api/logistics/{id}/nodes` | 物流轨迹 |
| circulation | `GET /api/recall/by-batch/{batchId}` | 某批次召回记录 |
| trace | `GET /api/trace/{code}` | **溯源查询全链路**（公开） |
| trace | `GET /api/trace/stats` | **看板统计**（溯源码数/批次/查询量/趋势/Top10） |
| trace | `POST /api/trace/generate?batchId=&packageId=` | 生成溯源码 |
| trace | `GET /api/trace/events/{code}` | 溯源事件时间轴 |
| trace | `POST /api/trace/event?code=&eventType=&title=` | 追加溯源事件 |
| 各业务服务 | `GET /list`、`GET /{id}`、`POST`、`PUT`、`DELETE /{id}` | 通用 CRUD（继承 `SimpleCrudController`） |

网关白名单：`/api/auth/login`、`/api/auth/register`、`GET /api/trace/{code}`、`GET /api/trace/events/{code}`、`/files/**` 与静态页面；`/api/trace/generate`、`/api/trace/event`、`/api/trace/list`、`/api/trace/stats` 必须登录；`/api/auth/users`、`/api/auth/roles` 仅 ADMIN 可访问。写操作按角色限制：FARMER 只能写农事/投入品（`/api/farming`、`/api/usage`），ENTERPRISE 可写批次、检测、加工、仓储、物流、销售、召回与溯源生成/事件，ADMIN 不受限；字典等其余写接口仅 ADMIN。

---

## 八、已完成 / 待扩展（对照开题报告）

**已完成（可运行）**
- 微服务拆分与注册发现、网关统一路由与 JWT 鉴权、Feign 服务间调用
- 29 张表的完整数据模型与演示数据
- 全链路溯源查询（生产 + 加工 + 物流 + 检测 + 事件时间轴）并带 Caffeine 缓存
- 登录鉴权、BCrypt 密码加密（首次启动自动把明文升级为密文）
- 通用 CRUD 基类：新增业务实体只需写一行 Mapper 就能获得 5 个接口
- **Vue 3 管理端**（登录 / 注册 / 数据看板 / 批次管理 / 农事记录 / 检测报告 / 溯源码 / 召回管理 / 用户管理），已构建并挂在网关 `/admin/`
- **数据字典**与**召回记录**两张表及其接口
- **缓存降级修复**：下游失败的结果不写入缓存（`@Cacheable(unless=...)`），并补了端到端验证
- **JMeter 压测**：50 并发 × 20 s，实测 P95 125~142 ms、TPS 520~569、0 错误（`dev\jmeter-test.ps1`，结果见 `docs\性能测试-初稿.md`）
- **检测报告上传**：`POST /api/inspection/upload`，支持 pdf/jpg/png、10MB 限制，文件经网关 `/files/**` 访问
- **监管数据看板**：`GET /api/trace/stats`，统计溯源码数、批次、查询量、事件分布、最近 7 天趋势、查询 Top10（ECharts 图表）
- **用户与角色管理**：`/api/auth/users` 增删改查 + `/api/auth/roles`，密码 BCrypt 加密
- **角色鉴权**：网关对 `/api/auth/users`、`/api/auth/roles` 仅放行 ADMIN，其余角色返回 403
- **单元测试**：JUnit 5 + Mockito，8 个用例（`TraceServiceTest` 5 个 + `JwtUtilTest` 3 个），`mvn test` 全绿

**待你继续做（毕设主要工作量）**
1. 查询计数异步化（当前每次查询写 `t_scan_log` + 更新 `scan_count`，是压测瓶颈，见 `docs\性能测试-初稿.md`）
2. 限流熔断（Sentinel 已可从中央仓库获取 `sentinel-core`，控制台需另找下载源）
3. 检测报告在线预览（当前为新窗口打开原文件）与 `t_attachment` 附件表接入
4. 地图可视化（查询地区分布，目前 `t_scan_log.region` 为"未知"）

---

## 九、常见问题

**Q1：`mvn` 不是内部或外部命令**
本机没有单独安装 Maven，用 `dev\build.cmd`（自动使用 IDEA 内置的 Maven 3.9.8），
或在 IDEA 右侧 Maven 面板直接点 `package`。

**Q2：编译报 `找不到符号 setXxx()`**
JDK 23 默认关闭注解处理器，Lombok 不生效。父 `pom.xml` 已加 `-proc:full` 配置，
若仍报错，检查 IDEA：`Settings → Build → Compiler → Annotation Processors → Enable annotation processing`。

**Q3：想改回用本机的 3306 MySQL**
把各服务 `application.yml` 里的 `url/username/password` 改成 3306 那一套，
并执行 `sql/schema.sql` 建库（`CREATE DATABASE farm_trace` 那句会生效）。
你原有 3306 实例的 root 密码未知，可先用 `--skip-grant-tables` 方式重置（需管理员权限）。

**Q4：端口被占用**
`netstat -ano | findstr ":8080"` 找到 PID 后 `taskkill /F /PID <pid>`。

**Q5：`dev/mysql/data` 需要提交到 Git 吗**
不需要，已在 `.gitignore` 中排除；换机器后重新跑 `start-db.cmd` + `init-db.cmd` 即可。

---

## 十、说明

本项目是**可运行的工程骨架**，而不是全部完成的作品：数据模型、微服务骨架、鉴权、
核心溯源链路、管理端、字典与召回都已跑通并验证，剩余扩展功能按第八节的清单继续开发即可。
论文中的系统设计章节可以直接使用本工程的模块划分、表结构与接口清单。

---

## 十一、本机工具链（便携版，放在 `workspace\tools`）

| 工具 | 版本 | 路径 | 用途 |
|---|---|---|---|
| JDK | 23.0.1 | `C:\Users\20763\.jdks\openjdk-23.0.1`（IDEA 管理） | 需手动设 `JAVA_HOME` |
| Maven | 3.9.8 | `tools\apache-maven-3.9.8` | 命令行构建 |
| JMeter | 5.6.3 | `tools\apache-jmeter-5.6.3` | 第 6 章压测（`bin\jmeter.bat` / GUI `jmeterw.cmd`） |
| Git | 2.47.1 | `tools\PortableGit` | 版本管理（`git-bash.exe` 可开 bash） |
| Node | 20.18.0 | `tools\node-v20.18.0-win-x64` | 前端构建 |
| MySQL | 8.0.15 | `C:\MySQL\mysql-8.0.15-winx64` | 系统已有；项目用 3307 独立实例 |

**激活环境变量**：在 cmd 里执行 `tools\env.cmd`（只对当前窗口生效）；
永久生效的方法见 `tools\README.md`。上述软件都是解压版，不写注册表、不需要管理员权限。
---

## 十二、版本管理与推送

- 远程仓库：<https://github.com/pandisen-pang/farm-trace>，分支 `main`
- 本机仓库级配置（已在 `farm-trace/.git/config` 中设置）：
  - `http.sslBackend=openssl`（本机 Git 默认的 schannel 在受限环境会取不到凭据）
  - `http.proxy=http://127.0.0.1:7897`（使用本机系统代理访问 GitHub）
- 每完成一个阶段：

```bat
dev\push.cmd "阶段说明，例如：阶段二 完成检测报告上传与数据看板"
```

脚本会 `git add -A`、`git commit`、`git push`。

> 首次推送需要 GitHub 认证：可用 Git Credential Manager 浏览器登录，或使用具有该仓库写权限的 Personal Access Token。
> 数据库口令、JWT 密钥等均为本地演示配置，公开仓库如介意可改为环境变量注入。