# 高校社团活动报名管理系统

基于 **Spring Boot + Vue** 的前后端分离社团活动全流程管理平台，覆盖「社团申请 → 管理员审核 → 活动发布 → 报名审核 → 现场签到 → 数据统计」完整链路。

已交付模块：

1. **基础设施**：JWT 三角色鉴权（ADMIN / PRESIDENT / STUDENT）、统一响应体、全局异常、401/403 处理
2. **用户与权限**：注册登录、个人中心（资料 / 密码）、管理员用户管理（启停账号、分配社团负责人）
3. **社团模块**：学生申请社团 → 管理员审核 → 自动升级为社长、社长维护社团信息
4. **活动模块**：社长发布/编辑/提交审核/上下架、管理员审核、六态自动流转（草稿/待审核/已发布/进行中/已结束/已下架/已驳回）
5. **报名模块**：在线报名（唯一索引 + 条件更新防超报）、取消报名释放名额、我的报名、社长审核名单、Excel 导出
6. **签到模块**：社长开启/关闭签到与时间窗、学生签到、签到名单、签到率统计
7. **统计模块**：社团维度 / 活动维度 / 月度趋势，出参直接适配 ECharts 柱状图与饼图
8. **公告模块**：管理员发布/编辑/上下线/删除，按角色可见范围推送
9. **前端**：学生端（活动大厅、活动详情、我的报名、社团一览）、社长端（活动管理、报名审核、签到管理、数据统计、社团信息）、管理员端（用户管理、社团审核、活动审核、报名记录、公告管理、全校统计）

---

## 一、技术栈

| 分层 | 技术选型 |
| --- | --- |
| 后端框架 | Spring Boot 2.7.18（按 Java 8 编译） |
| 安全认证 | Spring Security 5.7 + JJWT 0.11.5 + BCrypt |
| 持久层 | MyBatis-Plus 3.5.3.1 + MySQL |
| 工具库 | Lombok、Apache POI 5.2.3（Excel 导出） |
| 前端框架 | Vue 2.7.16 + Element UI 2.15.14 |
| 前端生态 | Vue Router 3.6、Vuex 3.6、Axios、ECharts 5.5 |
| 构建工具 | Maven（或 Maven Wrapper）、Vue CLI 5（webpack 5） |

## 二、目录结构

```
毕设/
├── README.md
├── db/
│   ├── schema.sql                 # 建库建表（幂等，含唯一索引与名额字段）
│   └── data.sql                   # 系统配置基础数据（sys_config）
├── backend/                       # 后端工程（端口 8080）
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd            # Maven Wrapper
│   ├── target/club-signup-backend.jar
│   └── src/main/
│       ├── java/com/club/signup/
│       │   ├── common/            # Result / ResultCode / PageResult / BusinessException
│       │   ├── config/            # SecurityConfig / MybatisPlusConfig / JacksonConfig / DataInitializer
│       │   ├── security/          # JWT 工具、过滤器、LoginUser、401/403 处理器
│       │   ├── entity/            # SysUser / Club / ClubActivity / ActivitySignup / Notice / SysConfig
│       │   ├── mapper/            # MyBatis-Plus Mapper（含统计聚合 StatisticsMapper）
│       │   ├── dto/ vo/           # 请求参数与出参对象
│       │   ├── service/           # 业务接口与实现
│       │   └── controller/        # 三端 REST 接口
│       └── resources/
│           ├── application.yml
│           └── mapper/*.xml       # 自定义 SQL（报名、签到、统计等）
└── frontend/                      # 前端工程（端口 8081）
    ├── package.json
    ├── vue.config.js              # devServer 8081，/api 代理到 8080
    └── src/
        ├── api/                   # auth/user/club/activity/signup/checkin/statistics/notice
        ├── config/menu.js         # 三端菜单配置
        ├── router/                # 路由与角色守卫
        ├── layout/                # 侧边栏 + 顶栏 + 内容区
        ├── styles/                # 设计变量与全局样式
        └── views/                 # 学生端 / 社长端 / 管理员端页面
```

## 三、环境要求

| 组件 | 版本要求 | 本项目实测 | 说明 |
| --- | --- | --- | --- |
| JDK | 8 / 11 / 17 | 17.0.16 | `pom.xml` 中 `java.version=1.8`，用 17 编译会提示 "source value 8 is obsolete"，属正常警告 |
| MySQL | 5.7 / 8.0 | 5.7.26 | `schema.sql` 使用 `CREATE TABLE IF NOT EXISTS`，两个版本均可执行 |
| Node.js | 16+ | 26.14.0（npm 11.21.3） | 前端构建；`sass` 为纯 JS 实现，无需 node-sass |
| Maven | 3.6+ | 3.9.9 | 也可直接用 IDEA 内置 Maven，不必单独安装 |
| 浏览器 | Chrome / Edge | Edge | 前端为 Vue 2 单页应用 |

端口占用约定：**后端 8080**，**前端 8081**。

## 四、本地部署运行

### 4.1 初始化数据库（顺序不可颠倒）

| 顺序 | 脚本 | 作用 | 幂等性 |
| --- | --- | --- | --- |
| ① | `db/schema.sql` | 创建数据库 `club_signup` 与 6 张表（`sys_user`、`club`、`club_activity`、`activity_signup`、`notice`、`sys_config`） | 是，可重复执行 |
| ② | `db/data.sql` | 写入 `sys_config` 系统配置项 | 是，`INSERT IGNORE` |

> **演示账号、示例社团/活动/公告不是 SQL 生成的**，由后端启动时 `DataInitializer` 幂等创建（受 `app.init-demo-data` 控制）。

**Windows（phpStudy 自带 mysql.exe）**

```powershell
$mysql = "D:\phpstudy_pro\Extensions\MySQL5.7.26\bin\mysql.exe"

# 关键：先切到 db 目录并使用相对文件名，避免 mysql.exe 解析中文绝对路径失败
Set-Location "d:\毕设\毕设\db"

& $mysql -uroot -p你的root密码 --default-character-set=utf8mb4 -e "source schema.sql"
& $mysql -uroot -p你的root密码 --default-character-set=utf8mb4 -e "source data.sql"
```

**Linux / macOS，或 mysql 已在 PATH 中**

```bash
mysql -uroot -p --default-character-set=utf8mb4 < db/schema.sql
mysql -uroot -p --default-character-set=utf8mb4 < db/data.sql
```

**也可以**用 Navicat / DataGrip 依次打开两个脚本执行（同样先 schema 后 data）。

**校验初始化结果**

```sql
USE club_signup;
SHOW TABLES;                     -- 应返回 6 张表
SELECT COUNT(*) FROM sys_config; -- 应为 7
```

### 4.2 后端配置与启动

#### 4.2.1 必改配置

编辑 `backend/src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/club_signup?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true&rewriteBatchedStatements=true
    username: root
    password: root        # ← 改成你本机 MySQL 的 root 密码
```

#### 4.2.2 可选配置

| 配置项 | 默认值 | 说明 |
| --- | --- | --- |
| `server.port` | 8080 | 修改后需同步前端代理目标 |
| `jwt.secret` | 内置字符串 | 生产环境务必替换为随机串（≥32 字符），修改后旧 Token 立即失效 |
| `jwt.expiration` | 43200000 | Token 有效期 12 小时 |
| `app.init-demo-data` | `true` | 启动时创建演示账号与示例数据；正式部署建议改为 `false` |
| `app.cors.allowed-origins` | `http://localhost:8081` 等 | 前端换端口必须在此追加，否则浏览器报跨域 |
| `app.export.excel.max-rows` | 5000 | 报名名单单次导出上限 |

#### 4.2.3 启动方式（任选其一）

**方式 A：IDEA（推荐开发使用）**

1. 用 IDEA 打开 `backend` 目录，等待 Maven 依赖下载完成
2. 运行 `com.club.signup.ClubSignupApplication`
3. IDEA 读取 `src/main/resources/application.yml`，改配置立即生效

**方式 B：Maven 命令**

```powershell
cd "d:\毕设\毕设\backend"
mvn spring-boot:run          # 直接运行
# 或先打包再运行
mvn -DskipTests clean package
java -jar target\club-signup-backend.jar
```

**方式 C：直接运行已打好的 jar（最快）**

```powershell
C:\jdk\bin\java.exe -jar "d:\毕设\毕设\backend\target\club-signup-backend.jar"
```

打包产物名称固定为 `target/club-signup-backend.jar`（`pom.xml` 中 `<finalName>club-signup-backend</finalName>`）。

> 注意：jar 内打包的是构建当时的 `application.yml`。**修改 yml 后必须重新打包**才会生效，
> 或临时用命令行参数覆盖：
> `java -jar club-signup-backend.jar --spring.datasource.password=你的密码`

#### 4.2.4 启动成功判据

控制台出现以下日志：

```
Started ClubSignupApplication in x.xxx seconds
管理员   admin      / 123456
社团负责人 president1 / 123456（星火文学社）
```

简单自检：

```powershell
curl.exe -s http://localhost:8080/api/system/ping
```

### 4.3 前端依赖安装与启动

```powershell
cd "d:\毕设\毕设\frontend"
$env:Path = "C:\Program Files\nodejs;$env:Path"   # 若 node 未加入 PATH

npm install          # 仓库已带 node_modules，可跳过
npm run serve        # 开发模式，端口 8081
```

- 访问地址：<http://localhost:8081>
- `/api` 由 devServer 代理到 `http://localhost:8080`（后端接口自带 `/api` 前缀，**不做 pathRewrite**）
- 后端换端口时可用环境变量覆盖代理目标：`$env:VUE_APP_PROXY_TARGET="http://localhost:8082"; npm run serve`

### 4.4 生产打包与部署

```powershell
cd frontend
npm run build        # 产物输出到 frontend/dist
```

`vue.config.js` 关键项：`publicPath: '/'`、`outputDir: 'dist'`、`assetsDir: 'static'`、`productionSourceMap: false`。

Nginx 参考配置（history 路由回退 + 接口反向代理）：

```nginx
server {
    listen 80;
    server_name your.domain.com;
    root  /path/to/frontend/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8080;    # 保留 /api 前缀
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
    }
}
```

若部署在子路径（如 `http://host/club/`），需把 `publicPath` 改为 `'/club/'` 后重新打包，同时确认后端的 `app.cors.allowed-origins` 包含实际来源。

### 4.5 最短启动清单

```powershell
# 1. 数据库（仅首次需要）
Set-Location "d:\毕设\毕设\db"
& "D:\phpstudy_pro\Extensions\MySQL5.7.26\bin\mysql.exe" -uroot -proot --default-character-set=utf8mb4 -e "source schema.sql"
& "D:\phpstudy_pro\Extensions\MySQL5.7.26\bin\mysql.exe" -uroot -proot --default-character-set=utf8mb4 -e "source data.sql"

# 2. 后端（等待 Started 日志）
C:\jdk\bin\java.exe -jar "d:\毕设\毕设\backend\target\club-signup-backend.jar"

# 3. 前端（另开一个 PowerShell 窗口，等待 Compiled successfully）
Set-Location "d:\毕设\毕设\frontend"
$env:Path = "C:\Program Files\nodejs;$env:Path"
npm run serve

# 4. 浏览器打开 http://localhost:8081，使用下方演示账号登录
```

## 五、演示账号

统一初始密码 **`123456`**（数据库存 BCrypt 密文），登录使用「账号」列，不是姓名。

| 角色 | 账号 | 姓名 | 学号 / 工号 | 绑定社团 |
| --- | --- | --- | --- | --- |
| 系统管理员 | `admin` | 系统管理员 | A0001 | — |
| 社团负责人 | `president1` | 张明远 | T2019001 | 星火文学社 |
| 社团负责人 | `president2` | 李思彤 | T2020002 | 跃动篮球社 |
| 学生 | `student1` | 王梓涵 | 2021010101 | — |
| 学生 | `student2` | 陈亦凡 | 2021010102 | — |
| 学生 | `student3` | 赵嘉禾 | 2021020103 | — |

- 登录页底部提供「管理员 / 社团负责人 / 学生」三个演示按钮，点击即自动填充账号密码
- 演示数据包括 2 个社团、3 个活动（《活着》共读分享会、春季院系篮球联赛、春日散文征文比赛）、1 条全校公告
- 若 `app.init-demo-data: false`，上述账号与数据均不会创建，需自行注册

> 生产环境部署前请将 `app.init-demo-data` 置为 `false`，并替换 `jwt.secret`。

## 六、前端页面与路由

| 端 | 页面 | 路由 | 主要功能 |
| --- | --- | --- | --- |
| 通用 | 登录 / 注册 | `/login`、`/register` | 三角色登录、演示账号填充、学生注册 |
| 通用 | 工作台 | `/dashboard` | 角色化概览 |
| 通用 | 个人中心 | `/profile` | 修改资料、修改密码 |
| 学生 | 活动大厅 | `/activities` | 关键词 / 社团筛选、封面、时间地点、名额进度 |
| 学生 | 活动详情 | `/activities/:id` | 完整信息、报名 / 取消 / 签到按钮 |
| 学生 | 我的报名 | `/my-signups` | 审核状态、签到状态与签到时间 |
| 学生 | 社团一览 | `/clubs` | 社团列表、申请创建社团 |
| 社长 | 社团信息 | `/club` | 维护本社团资料 |
| 社长 | 活动管理 | `/activity-manage` | 新增 / 编辑、名额与时间、提交审核、上下架 |
| 社长 | 报名审核 | `/signup-audit` | 批量通过 / 拒绝、导出 Excel |
| 社长 | 签到管理 | `/checkin` | 开启 / 关闭签到、签到名单、签到率 |
| 社长 | 数据统计 | `/statistics` | 报名签到柱状图、签到占比饼图、参与率分布饼图、月度趋势 |
| 管理员 | 用户管理 | `/users` | 启停账号、分配社团负责人 |
| 管理员 | 社团审核 | `/club-audit` | 通过 / 驳回申请 |
| 管理员 | 活动审核 | `/activity-audit` | 通过 / 驳回活动 |
| 管理员 | 报名记录 | `/admin/signups` | 全校报名与签到记录 |
| 管理员 | 公告管理 | `/admin/notices` | 发布 / 编辑 / 上下线 / 删除 |
| 管理员 | 全校统计 | `/admin/statistics` | 社团维度、活动维度、月度趋势图表 |

## 七、接口清单

### 认证与系统

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/auth/login` | 公开 | 登录，返回 JWT 与角色信息 |
| POST | `/api/auth/register` | 公开 | 学生自助注册 |
| POST | `/api/auth/logout` | 登录用户 | 退出登录（无状态 JWT） |
| GET | `/api/auth/me` | 登录用户 | 当前登录用户资料 |
| PUT | `/api/auth/profile` | 登录用户 | 修改个人资料 |
| PUT | `/api/auth/password` | 登录用户 | 修改密码（校验原密码） |
| GET | `/api/system/ping` | 登录用户 | 鉴权自检 |
| GET | `/api/system/admin/ping` | 仅管理员 | 403 越权自检 |
| GET | `/api/system/president/ping` | 仅社长 | 角色隔离自检 |

### 用户管理（管理员）

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/api/admin/users` | 用户分页（关键字 / 角色 / 状态 / 社团） |
| GET | `/api/admin/users/{id}` | 用户详情 |
| PUT | `/api/admin/users/{id}/status` | 启用 / 禁用账号 |
| PUT | `/api/admin/users/{id}/president` | 分配社团负责人并绑定社团 |
| DELETE | `/api/admin/users/{id}/president` | 撤销负责人身份 |
| GET | `/api/admin/users/club-options` | 已通过审核的社团下拉 |

### 社团

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/clubs` | 登录用户 | 已通过社团分页 |
| GET | `/api/clubs/{id}` | 登录用户 | 社团详情 |
| GET | `/api/clubs/my` | 登录用户 | 我所属社团 / 最近一次申请进度 |
| POST | `/api/clubs/apply` | 仅学生 | 提交社团创建申请 |
| PUT | `/api/president/club` | 仅社长 | 修改本社团信息 |
| GET | `/api/admin/clubs` | 仅管理员 | 全部社团分页 |
| PUT | `/api/admin/clubs/{id}/audit` | 仅管理员 | 审核社团申请 |

### 活动

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/activities` | 登录用户 | 活动分页（默认仅报名中） |
| GET | `/api/activities/{id}` | 登录用户 | 活动详情 |
| GET | `/api/president/activities` | 仅社长 | 本社团活动分页 |
| GET | `/api/president/activities/{id}` | 仅社长 | 本社团活动详情 |
| POST | `/api/president/activities` | 仅社长 | 发布活动（草稿 / 提交审核） |
| PUT | `/api/president/activities/{id}` | 仅社长 | 编辑活动 |
| POST | `/api/president/activities/{id}/submit` | 仅社长 | 提交审核 |
| POST | `/api/president/activities/{id}/offline` | 仅社长 | 下架活动 |
| DELETE | `/api/president/activities/{id}` | 仅社长 | 删除草稿 / 已驳回活动 |
| GET | `/api/admin/activities` | 仅管理员 | 全部活动分页 |
| PUT | `/api/admin/activities/{id}/audit` | 仅管理员 | 审核活动 |
| POST | `/api/admin/activities/refresh-status` | 仅管理员 | 手动触发状态流转（演示用） |

### 报名与签到

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| POST | `/api/signups` | 学生 / 社长 | 报名活动（需审核时进入待审核） |
| DELETE | `/api/signups/{id}` | 学生 / 社长 | 取消报名（释放名额） |
| GET | `/api/signups/my` | 登录用户 | 我的报名分页 |
| GET | `/api/signups/my/activity/{activityId}` | 登录用户 | 我在某活动的报名记录 |
| POST | `/api/signups/checkin` | 学生 / 社长 | 学生签到（返回签到时间与状态） |
| GET | `/api/president/signups` | 仅社长 | 本社团报名名单分页 |
| PUT | `/api/president/signups/audit` | 仅社长 | 批量审核通过 / 拒绝 |
| GET | `/api/president/signups/export` | 仅社长 | 导出报名名单 Excel |
| GET | `/api/admin/signups` | 仅管理员 | 全校报名记录分页 |
| PUT | `/api/president/checkins/activity/{activityId}` | 仅社长 | 开启 / 修改签到时间窗 |
| DELETE | `/api/president/checkins/activity/{activityId}` | 仅社长 | 关闭签到 |
| GET | `/api/president/checkins` | 仅社长 | 签到名单（未签到排前） |
| GET | `/api/president/checkins/statistics/{activityId}` | 仅社长 | 签到率统计 |

签到相关业务码：`3013` 未开启签到、`3014` 未到签到时间、`3015` 签到已结束、`3016` 重复签到、`3017` 当前报名状态不支持签到。

### 数据统计

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/admin/statistics/overview` | 仅管理员 | 全校总览 |
| GET | `/api/admin/statistics/clubs` | 仅管理员 | 社团维度（活动数 / 报名人次 / 参与率） |
| GET | `/api/admin/statistics/activities` | 仅管理员 | 活动维度（可传 `clubId`） |
| GET | `/api/admin/statistics/trend` | 仅管理员 | 按月报名趋势（可传 `clubId`、`months`） |
| GET | `/api/president/statistics/overview` | 仅社长 | 本社团总览 |
| GET | `/api/president/statistics/activities` | 仅社长 | 本社团活动维度 |
| GET | `/api/president/statistics/trend` | 仅社长 | 本社团月度趋势 |

统计口径：有效报名 = `status IN (0,1,3)`；应到 = `status IN (1,3)`；实到 = `status = 3`；**参与率 = 实到 / 应到 × 100**（保留两位小数）。出参统一为 `{ rows, categories, series, pie }`，可直接渲染 ECharts 柱状图与饼图。

### 公告

| 方法 | 路径 | 权限 | 说明 |
| --- | --- | --- | --- |
| GET | `/api/notices` | 登录用户 | 可见公告（已发布 + 角色匹配） |
| GET | `/api/admin/notices` | 仅管理员 | 公告分页（含已下线） |
| POST | `/api/admin/notices` | 仅管理员 | 发布公告 |
| PUT | `/api/admin/notices/{id}` | 仅管理员 | 编辑公告 |
| PUT | `/api/admin/notices/{id}/status` | 仅管理员 | 上线 / 下线 |
| DELETE | `/api/admin/notices/{id}` | 仅管理员 | 删除公告（逻辑删除） |

## 八、鉴权说明

1. 登录成功返回 `token`，前端存于 `localStorage`，之后请求自动携带 `Authorization: Bearer {token}`
2. `JwtAuthenticationFilter` 每次请求校验用户最新状态，账号被禁用或删除后 Token 立即失效
3. 未携带或无效 Token → HTTP **401**：`{"code":401,"message":"登录状态已失效，请重新登录"}`
4. 角色不匹配 → HTTP **403**：`{"code":403,"message":"没有访问该资源的权限"}`
5. 业务异常返回 HTTP 200 + 业务码（如 `1001` 账号密码错误、`3005` 名额已满），便于前端精准提示

用 curl 快速验证：

```bash
# 1. 登录（Windows PowerShell 请使用 curl.exe 或 Invoke-RestMethod）
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student1","password":"123456"}'

# 2. 携带 Token 自检
curl http://localhost:8080/api/system/ping -H "Authorization: Bearer 上一步的token"

# 3. 学生 Token 访问管理员接口，应返回 403
curl http://localhost:8080/api/system/admin/ping -H "Authorization: Bearer 学生token"
```

## 九、数据库设计要点

| 表 | 说明 |
| --- | --- |
| `sys_user` | 三类角色共用一张表，`role` 区分 STUDENT / PRESIDENT / ADMIN，`club_id` 绑定所属社团 |
| `club` | 社团信息，`status` 支持 0待审核 / 1已通过 / 2已驳回 |
| `club_activity` | 活动信息，`status` 七种状态：0草稿 / 1待审核 / 2已发布(报名中) / 3进行中 / 4已结束 / 5已下架 / 6已驳回；`max_participants` + `current_participants` 支持名额原子扣减；`checkin_start_time` / `checkin_end_time` 保存签到时间窗 |
| `activity_signup` | 报名记录，`status` 0待审核 / 1已通过 / 2已取消 / 3已签到 / 4已驳回；**唯一索引 `uk_signup_activity_user(activity_id, user_id)`** 兜底防重复报名；`sign_time` 记录签到时间 |
| `notice` | 系统公告，`target_role` 控制可见范围 |
| `sys_config` | 系统配置项 |

并发防超报：

```sql
UPDATE club_activity
SET current_participants = current_participants + 1
WHERE id = #{activityId}
  AND deleted = 0
  AND (max_participants = 0 OR current_participants < max_participants);
```

受影响行数 1 表示抢到名额，0 表示已满；报名流程包裹在 `@Transactional` 中，配合唯一索引 + 条件更新，杜绝超报与重复报名。

## 十、常见启动报错排查

| 现象 | 原因 | 解决 |
| --- | --- | --- |
| `Access denied for user 'root'@'localhost'` | yml 中密码与本机不符 | 修改 `spring.datasource.password`；用 jar 启动则重新打包或用 `--spring.datasource.password=` 覆盖 |
| `Unknown database 'club_signup'` | 未执行 `schema.sql` | 按顺序执行 schema → data |
| `Table 'club_signup.sys_user' doesn't exist` | 只导入 `data.sql`，顺序颠倒 | 先 schema 后 data |
| 导入脚本报 `Failed to open file` 或中文乱码 | `mysql.exe` 无法解析中文绝对路径 | 先 `cd` 到 `db` 目录，用 `source schema.sql`；或复制到纯英文路径执行 |
| `Port 8080 was already in use` | 上次进程未退出 | `netstat -ano \| findstr :8080` 查 PID → `taskkill /PID 该PID /F`；8081 同理 |
| `mvnw.cmd` 执行后无输出、直接返回 0 | 本机 Wrapper 脚本异常（已实测） | 改用 IDEA 运行，或安装独立 Maven 使用 `mvn` 命令 |
| 编译提示 `source value 8 is obsolete` | JDK 17 编译 1.8 目标 | 仅警告，不影响运行 |
| Maven 依赖下载慢或超时 | 网络访问 Maven Central 慢 | 在 `~/.m2/settings.xml` 配置阿里云镜像 `https://maven.aliyun.com/repository/public` |
| `npm install` 卡住 / `ECONNRESET` | 网络 | `npm config set registry https://registry.npmmirror.com` 后重装；必要时删除 `node_modules` 重装 |
| 前端编译出现大量 `export 'default' not found` 警告 | sass-loader 13 与 style-loader 的已知告警 | 不影响样式与功能，忽略即可 |
| 页面能打开但接口 404 / 502 | 后端未启动或端口不一致 | 先启动后端；改端口时同步 `vue.config.js` 代理目标或设置 `VUE_APP_PROXY_TARGET` |
| 浏览器控制台报 CORS | 前端端口不在白名单 | 在 `app.cors.allowed-origins` 追加实际来源，或前端改回 8081 |
| 登录提示「登录状态已失效」 | Token 过期（12h）或 `jwt.secret` 被修改 | 重新登录 |
| 登录提示「账号已被禁用」 | 管理员在用户管理中禁用 | 换账号或让管理员启用 |
| 点「立即签到」提示 3013~3015 | 未开启签到 / 不在时间窗 / 已签到 | 社长在「签到管理」开启签到并确认当前时间在窗口内 |
| 页面刷新后 404 | 生产环境未配置 history 回退 | Nginx 增加 `try_files $uri $uri/ /index.html` |
| 时间显示差 8 小时 | 时区配置不一致 | 确认 `serverTimezone=Asia/Shanghai` 与 `spring.jackson.time-zone: GMT+8` |
| 导出 Excel 为空 | 该活动无报名数据或超过上限 | 确认有报名记录，必要时按状态筛选后导出 |

## 十一、已知限制

1. 本机实测数据库为 MySQL **5.7.26**，与 README 早期版本要求的 8.0 存在差异；内置统计 SQL 已兼容两版本（所有非聚合列均写入 `GROUP BY`），自行新增统计 SQL 时需注意 `ONLY_FULL_GROUP_BY`。
2. 活动状态采用定时任务自动流转（草稿/待审核需人工提交与审核），系统时间依赖服务器时间。
3. 签到不限制 IP / 定位，仅以签到时间窗为准，属于课程设计范围的功能边界。
4. 演示数据 `app.init-demo-data: true` 会在每次启动时幂等补齐缺失的演示账号与示例数据，正式环境请置为 `false`。
