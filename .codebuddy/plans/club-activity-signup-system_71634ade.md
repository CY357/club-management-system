---
name: club-activity-signup-system
overview: 从零搭建「基于 SpringBoot 的高校社团活动报名管理系统」第一阶段可运行骨架：MySQL 库表脚本、后端分层骨架 + JWT/Spring Security 三角色鉴权、Vue CLI 5 + Vue 2.7 前端工程与登录/布局页面，实现前后端联通登录闭环。
design:
  architecture:
    framework: vue
  styleKeywords:
    - 现代学院风
    - 深靛蓝渐变
    - 轻玻璃拟态
    - 卡片化布局
    - 微交互动效
    - 清爽留白
  fontSystem:
    fontFamily: PingFang SC
    heading:
      size: 28px
      weight: 600
    subheading:
      size: 16px
      weight: 600
    body:
      size: 14px
      weight: 400
  colorSystem:
    primary:
      - "#3D5AFE"
      - "#5C7CFA"
      - "#00C2A8"
    background:
      - "#F4F6FB"
      - "#FFFFFF"
      - "#101A33"
    text:
      - "#1D2129"
      - "#4E5969"
      - "#A9AEB8"
      - "#FFFFFF"
    functional:
      - "#00B42A"
      - "#FF7D00"
      - "#F53F3F"
      - "#3D5AFE"
todos:
  - id: db-schema-init
    content: 编写 db/schema.sql 全量建表脚本与 db/data.sql 基础配置数据，含报名唯一索引
    status: completed
  - id: backend-skeleton
    content: 搭建后端工程：pom.xml、Maven Wrapper、application.yml、Result/异常处理/MyBatis-Plus 配置
    status: completed
    dependencies:
      - db-schema-init
  - id: jwt-security-auth
    content: 实现 SysUser 实体与 Mapper、JWT 工具、Security 过滤链、登录/登出/当前用户/改密接口及三角色鉴权
    status: completed
    dependencies:
      - backend-skeleton
  - id: seed-data-runner
    content: 实现 DataInitializer 幂等初始化管理员/社长/学生账号与示例数据并验证登录
    status: completed
    dependencies:
      - jwt-security-auth
  - id: frontend-scaffold
    content: 搭建 Vue CLI5 工程：依赖安装配置、Axios 封装、Vuex 用户态、路由守卫与代理
    status: completed
    dependencies:
      - backend-skeleton
  - id: login-layout-pages
    content: 实现分屏登录页与主框架布局（角色菜单、顶部栏、内容区）及首页/个人中心/404
    status: completed
    dependencies:
      - frontend-scaffold
  - id: e2e-verify-docs
    content: 前后端联调验证三角色登录、401/403 鉴权与登录态持久化，编写 README 运行说明
    status: completed
    dependencies:
      - seed-data-runner
      - login-layout-pages
---

## 用户需求

在空工作区 `c:/Users/admin/Desktop/毕设` 从零搭建「基于 SpringBoot 的高校社团活动报名管理系统」的**第一阶段：可运行工程骨架 + 登录鉴权闭环**（用户已确认本轮范围，后续按模块分期开发）。

## 产品概述

面向高校的社团活动全流程管理平台，覆盖活动发布、在线报名、资质审核、现场签到、数据统计。本轮交付底座：数据库脚本、后端分层骨架、JWT 三角色鉴权、前端工程与登录页，启动后可用三类角色账号登录并进入各自工作台。

## 本轮核心功能

- **数据库初始化**：提供完整表结构脚本（用户、社团、活动、报名、公告、系统配置），报名表预置 `(activity_id, user_id)` 唯一索引，活动表预置名额计数字段。
- **账号体系**：学生 / 社团负责人 / 管理员三角色；启动自动初始化演示账号，密码使用 BCrypt 加密存储。
- **登录鉴权**：账号密码登录签发 JWT；请求头携带 Token 访问受保护接口；Token 失效或缺失返回 401，越权返回 403；登出、修改密码、获取当前登录用户信息。
- **角色隔离**：同一套 API 按 `ROLE_STUDENT / ROLE_PRESIDENT / ROLE_ADMIN` 做接口级鉴权；前端按角色渲染菜单并做路由守卫。
- **前端界面**：用户要求的 Vue 2 + Element UI 工程化项目，含登录页、主框架布局（侧边栏 + 顶部栏 + 内容区）、角色化首页骨架、个人中心（资料查看、修改密码）、404 页；Axios 统一拦截、Token 持久化、断线提示。

## 视觉要求

登录页为分屏式设计：左侧深色渐变品牌区展示系统名与功能要点，右侧白色卡片登录表单，支持演示账号一键填充；主框架为浅色内容区 + 深色侧边栏，菜单按角色动态过滤，顶部显示角色标签与用户下拉菜单；整体现代、清爽、有质感，图表区（ECharts）预留下阶段接入位。

## 边界说明

本轮不实现报名、审核、签到、Excel 导出、统计图表等业务逻辑，仅预置表结构、依赖与页面占位，后续按模块逐步补全。

## 一、技术栈（严格遵循用户指定）

| 层 | 选型 |
| --- | --- |
| 后端 | Spring Boot 2.7.18（JDK 1.8，`maven.compiler.source/target=1.8`） |
| 安全 | Spring Security 5.7（`SecurityFilterChain` Bean 写法）+ JJWT 0.11.5（api/impl/jackson 三件套） |
| 持久层 | MyBatis-Plus 3.5.3.1（`mybatis-plus-boot-starter`）+ MySQL 8.0.33（`mysql-connector-j`） |
| 工具 | Lombok、Apache POI 5.2.3（本轮引入依赖，下阶段导出使用）、spring-boot-starter-validation |
| 前端 | Vue 2.7.16 + Element UI 2.15.14 + Axios + Vue Router 3.6 + Vuex 3.6 + ECharts 5.5 |
| 构建 | 后端 Maven Wrapper（mvnw/mvnw.cmd，用户免装 Maven）；前端 @vue/cli-service 5.0.8（webpack5，适配 Node 22） |


## 二、实现策略与关键决策

1. **环境适配**：本机为 JDK 8、Node 22、无 Maven、无 MySQL CLI。故锁定 Java 8 语法（`javax.servlet`，不得使用 jakarta），Maven 用 Wrapper 自动下载；前端用 Vue CLI 5 + dart-sass（`sass`+`sass-loader@13`，禁用 `node-sass`，规避 Node 22 编译失败）。
2. **鉴权链路**：无状态会话（`SessionCreationPolicy.STATELESS`），关闭 CSRF/formLogin/httpBasic；`JwtAuthenticationFilter` 置于 `UsernamePasswordAuthenticationFilter` 前，解析 `Authorization: Bearer xxx` → 校验签名与过期 → 构造 `LoginUser` 放入 `SecurityContext`；未认证由 `RestAuthenticationEntryPoint` 返回统一 JSON 401，无权限由 `RestAccessDeniedHandler` 返回 403。
3. **Token 载荷**：`userId`、`username`、`role`，HS256，密钥置于 `application.yml`（Base64），有效期 12 小时。角色写入 `GrantedAuthority("ROLE_" + role)`，接口用 `@PreAuthorize("hasRole('ADMIN')")` 控制，`@EnableGlobalMethodSecurity(prePostEnabled = true)`。
4. **密码与种子数据**：`BCryptPasswordEncoder(10)`。**不使用手写 BCrypt 哈希**（易与算法强度不匹配导致登录失败），改由 `DataInitializer`（`ApplicationRunner`）在 `sys_user` 为空时用 `passwordEncoder.encode("123456")` 写入 1 个管理员、2 个社长、3 个学生及示例社团/活动/公告，幂等可重复启动。
5. **统一响应与异常**：`Result<T>{code,message,data}`；`BusinessException` 承载业务码；`GlobalExceptionHandler` 处理参数校验、业务异常、AccessDenied、兜底异常，避免堆栈泄露到前端。
6. **并发与超报的前置设计（本轮只落库表）**：`club_activity.current_participants` + `max_participants`，下阶段用 `UPDATE ... SET current_participants=current_participants+1 WHERE id=? AND current_participants<max_participants` 条件更新实现原子扣减；`activity_signup` 建 `uk_signup_activity_user(activity_id,user_id)` 唯一索引兜底防重；相关逻辑加 `@Transactional(rollbackFor = Exception.class)`。
7. **前后端联调**：dev 环境 `vue.config.js` 代理 `/api` → `http://localhost:8080`，后端同时配置 CORS 白名单（`http://localhost:8081`），避免跨域与 Cookie 问题；Axios 拦截器统一注入 Token、401 自动清空登录态并跳转登录页、非 200 统一 `$message.error`。

```mermaid
flowchart LR
    A[登录页] -->|POST /api/auth/login| B[AuthController]
    B --> C[AuthenticationManager]
    C --> D[UserDetailsServiceImpl]
    D --> E[(sys_user)]
    C -->|BCrypt 校验通过| F[JwtTokenProvider 签发 Token]
    F --> G[返回 LoginVO: token + 用户信息 + 角色]
    G --> H[前端 Vuex + localStorage]
    H -->|Authorization: Bearer| I[JwtAuthenticationFilter]
    I --> J[SecurityContext]
    J -->|@PreAuthorize 角色校验| K[业务接口]
```

## 三、数据库设计（`db/schema.sql`，MySQL 8.0，utf8mb4，InnoDB）

| 表 | 关键字段 |
| --- | --- |
| `sys_user` | id、username(唯一)、password、real_name、student_no、gender、phone、email、college、major、class_name、avatar、role(枚举字符串 STUDENT/PRESIDENT/ADMIN)、club_id、status(1正常/0禁用)、deleted(逻辑删除)、create_time、update_time |
| `club` | id、name、logo、category、intro、president_id、president_name、member_count、status(0待审/1通过/2驳回)、reject_reason、deleted、时间戳 |
| `club_activity` | id、club_id、title、cover、content、location、start_time、end_time、signup_start_time、signup_end_time、max_participants、current_participants、need_audit(0/1)、status(0草稿/1待审/2报名中/3已结束/4已取消/5驳回)、reject_reason、creator_id、deleted、时间戳 |
| `activity_signup` | id、activity_id、user_id、status(0待审/1通过/2驳回/3已取消/4已签到)、apply_remark、audit_remark、audit_time、sign_time、create_time、update_time，**唯一索引 uk_signup_activity_user(activity_id,user_id)** |
| `notice` | id、title、content、publisher_id、publisher_name、target_role、status、create_time |
| `sys_config` | id、config_key(唯一)、config_value、remark、update_time |


索引：`sys_user(username)`、`club(status)`、`club_activity(club_id,status)`、`club_activity(signup_start_time,signup_end_time)`、`activity_signup(activity_id,status)`、`activity_signup(user_id)`。

## 四、目录结构（全新项目，全部为新增）

```
毕设/
├── README.md                                  # [NEW] 环境要求、建库导入、mvnw 与 npm 启动步骤、默认账号表、接口清单速查
├── db/
│   ├── schema.sql                             # [NEW] 全量建库建表 DDL（含唯一索引、逻辑删除字段、注释）
│   └── data.sql                               # [NEW] 基础配置数据（sys_config），并注明演示业务账号由 DataInitializer 生成
├── backend/
│   ├── pom.xml                                # [NEW] 父级依赖与版本、maven-compiler 1.8、spring-boot-maven-plugin
│   ├── mvnw / mvnw.cmd                        # [NEW] Maven Wrapper 启动脚本
│   ├── .mvn/wrapper/maven-wrapper.properties  # [NEW] Maven 3.9.x 分发地址
│   └── src/main/
│       ├── java/com/club/signup/
│       │   ├── ClubSignupApplication.java             # [NEW] 启动类（@MapperScan）
│       │   ├── common/Result.java                     # [NEW] 统一响应体 success/fail 静态工厂
│       │   ├── common/ResultCode.java                 # [NEW] 业务码枚举（200/401/403/500 及业务码段）
│       │   ├── common/PageResult.java                 # [NEW] 分页结果封装（后续模块复用）
│       │   ├── common/BusinessException.java          # [NEW] 运行时业务异常（code+message）
│       │   ├── common/GlobalExceptionHandler.java     # [NEW] @RestControllerAdvice 全局异常处理
│       │   ├── config/SecurityConfig.java             # [NEW] 过滤器链、密码编码器、AuthenticationManager、CORS、放行白名单
│       │   ├── config/MybatisPlusConfig.java          # [NEW] 分页插件、逻辑删除配置
│       │   ├── config/DataInitializer.java            # [NEW] 启动幂等写入演示账号/示例社团活动（BCrypt 实时加密）
│       │   ├── security/JwtTokenProvider.java         # [NEW] 生成/解析/校验 Token（userId、username、role、过期时间）
│       │   ├── security/JwtAuthenticationFilter.java  # [NEW] OncePerRequestFilter 解析 Bearer Token 并注入上下文
│       │   ├── security/LoginUser.java                # [NEW] 实现 UserDetails，持有 SysUser 与权限
│       │   ├── security/UserDetailsServiceImpl.java   # [NEW] 按用户名加载用户并校验状态
│       │   ├── security/RestAuthenticationEntryPoint.java # [NEW] 401 JSON 响应
│       │   ├── security/RestAccessDeniedHandler.java  # [NEW] 403 JSON 响应
│       │   ├── security/SecurityUtils.java            # [NEW] 从上下文取当前用户 id/role 的工具方法
│       │   ├── entity/SysUser.java                    # [NEW] 用户实体（@TableName/@TableLogic/@TableField fill）
│       │   ├── mapper/SysUserMapper.java              # [NEW] BaseMapper + 按用户名/学生号查询
│       │   ├── dto/LoginDTO.java                      # [NEW] username/password，@NotBlank
│       │   ├── dto/UpdatePasswordDTO.java             # [NEW] oldPassword/newPassword，长度校验
│       │   ├── vo/LoginVO.java                        # [NEW] token、userId、username、realName、role、avatar
│       │   ├── vo/UserProfileVO.java                  # [NEW] 个人资料（脱敏，不含 password）
│       │   ├── service/AuthService.java 及 impl/AuthServiceImpl.java   # [NEW] 登录、登出、当前用户、修改密码
│       │   ├── service/SysUserService.java 及 impl/SysUserServiceImpl.java # [NEW] 用户查询与资料更新
│       │   └── controller/AuthController.java         # [NEW] /api/auth/login | logout | me | password
│       └── resources/
│           ├── application.yml                        # [NEW] 端口 8080、数据源（占位账号密码+参数）、MyBatis-Plus、JWT 密钥与过期
│           └── mapper/SysUserMapper.xml               # [NEW] 自定义查询（沿用 MyBatis 映射约定）
└── frontend/
    ├── package.json                            # [NEW] Vue 2.7 + Element UI + Axios + Router + Vuex + ECharts 依赖与脚本
    ├── vue.config.js                           # [NEW] devServer 端口 8081、/api 代理、别名 @、按需去除 sourceMap 噪音
    ├── babel.config.js / .env.development      # [NEW] 预设与 VUE_APP_BASE_API
    └── src/
        ├── main.js                             # [NEW] 注册 Element UI（zh-CN）、全局样式、路由、store
        ├── App.vue                             # [NEW] 根组件
        ├── utils/request.js                    # [NEW] Axios 实例、请求拦截注入 Token、响应拦截统一报错与 401 跳转
        ├── utils/auth.js                       # [NEW] Token 与用户信息读写（localStorage）
        ├── api/auth.js                         # [NEW] login/logout/getProfile/updatePassword 接口封装
        ├── store/modules/user.js               # [NEW] token、用户信息、角色、登录登出与资料更新 action
        ├── router/index.js + router/guard.js   # [NEW] 静态路由表（meta.roles 角色白名单）+ 全局前置守卫
        ├── layout/index.vue                    # [NEW] 主框架：侧边栏 + 顶部栏 + 内容区
        ├── layout/components/Sidebar.vue       # [NEW] 按角色过滤菜单、折叠、Logo、当前路由高亮
        ├── layout/components/Navbar.vue        # [NEW] 面包屑、角色标签、用户下拉（个人中心/修改密码/退出）
        ├── layout/components/AppMain.vue       # [NEW] 路由出口与过渡动画
        ├── views/login/index.vue               # [NEW] 分屏登录页、表单校验、演示账号一键填充、登录后按角色跳转
        ├── views/dashboard/index.vue           # [NEW] 角色化首页：欢迎卡 + 指标卡骨架 + ECharts 占位容器
        ├── views/profile/index.vue             # [NEW] 个人资料展示与修改密码对话框
        ├── views/error/404.vue                 # [NEW] 404 页
        └── styles/index.scss + variables.scss  # [NEW] 主题变量、全局重置、滚动条、卡片与动效基础样式
```

## 五、执行要点（防回归）

- **JDK 8 约束**：`pom.xml` 锁定 `java.version=1.8`，MyBatis-Plus 3.5.3.1、Spring Boot 2.7.18 为 Java 8 兼容最高版本档；不可引入 Spring Boot 3 或 jakarta 相关依赖。
- **JJWT**：0.11.x 需同时引入 `jjwt-api`（compile）、`jjwt-impl`、`jjwt-jackson`（runtime），密钥长度 ≥32 字节（Base64 后），否则 HS256 抛 `WeakKeyException`。
- **Wrapper 可用性**：`mvnw.cmd` + `.mvn/wrapper/maven-wrapper.properties` 需与 Maven 3.9.x 分发地址匹配，Windows 下首次构建需联网下载（README 中说明可配置镜像）。
- **前端依赖**：`element-ui@2.15.14` 需配 `vue@2.7.16`；样式使用 dart-sass；`vue-router@3.6.5` + `vuex@3.6.2`（Vue 2 生态版本，不可用 4.x）。
- **登录态一致性**：Token 与用户信息同存同清；401 时清空并 `router.replace('/login')`，避免循环跳转（登录页请求排除拦截提示）。
- **数据安全**：所有返回对象使用 VO，禁止暴露 `password` 字段；日志只打印用户名与异常摘要，不打印密码与完整 Token。
- **示例账号**：README 明确 admin / president1 / student1 等账号与统一初始密码，并提示首次登录后修改密码。
- **可为空兜底**：`application.yml` 中数据库账号密码用明显占位（如 `root/123456`）并在 README 标注需修改；端口冲突时可在 README 说明改 `server.port` 与代理 target。

## 六、验收标准

1. 执行 `db/schema.sql` 后表结构完整，重复执行不报错（`CREATE TABLE IF NOT EXISTS`）。
2. `backend` 下 `mvnw.cmd spring-boot:run` 启动成功，控制台输出初始化账号信息，`/api/auth/login` 返回 token。
3. 无 Token 访问 `/api/auth/me` 返回 401 JSON；学生 Token 访问管理员接口返回 403。
4. `frontend` 下 `npm install && npm run serve` 启动，登录三类账号分别进入不同菜单与首页，刷新后登录态保持，退出后回到登录页。

## 设计风格

现代学院风 + 轻玻璃拟态。以「深靛蓝 + 青绿点缀」建立科技与活力兼具的校园气质，浅灰蓝背景衬托白色卡片，圆角 12-16px、柔和多层阴影、克制的渐变光斑，动效以 150-250ms 缓动为主，强调稳重、干净、可答辩展示的完成度。

## 登录页（重点页面）

左侧 55% 深靛蓝渐变品牌区：斜向渐变 + 两处高斯模糊光斑 + 细网格纹理；顶部 Logo 与系统名「高校社团活动报名管理系统」，中部大标题与三行功能要点（活动发布、在线报名与审核、签到与数据统计），底部版权信息。右侧 45% 白色背景：居中 380px 卡片，标题「欢迎回来」+ 副标题，账号/密码输入框（Element UI 前缀图标、明文切换）、记住我 + 忘记密码占位、全宽主色登录按钮（hover 上浮与阴影加深）、下方「演示账号」标签按钮组（管理员/社长/学生），点击一键填充。左侧在小屏（<992px）折叠为顶部渐变条。

## 主框架布局

固定 220px 深色侧边栏（#101A33）：顶部 Logo + 系统名，菜单按角色动态过滤（学生：活动广场/我的报名/我的签到/个人中心；社长：社团信息/活动管理/报名审核/签到管理/数据统计；管理员：用户管理/社团审核/活动审核/公告管理/全校统计/系统配置），未开发项显示「即将上线」灰态，当前项左侧 3px 主色条 + 渐变高亮。顶部 60px 白色导航栏：左侧折叠按钮与面包屑，右侧角色标签（学生/社长/管理员不同色系 Pill）、消息图标、头像下拉菜单（个人中心/修改密码/退出登录）。内容区浅灰蓝背景 + 24px 内边距，路由切换淡入上移过渡。

## 首页工作台

顶部欢迎横幅（渐变卡片 + 问候语 + 当前日期，右侧角色插画式 CSS 图形）；下方 4 张指标卡（活动总数/报名人次/待审核/签到率）带图标色块与悬浮上浮效果；再下方两栏：左侧「近期活动」列表骨架（空态插图 + 提示文案），右侧 ECharts 占位容器（虚线边框 + 「数据统计模块开发中」提示），为下阶段图表预留统一卡片容器。个人中心页为左资料卡 + 右表单卡，修改密码以对话框呈现。