# 校园资源预约与运维平台 · 后端

基于 RuoYi-Vue 扩展的校园服务平台，提供图书馆座位预约、按时段签到签退、校园报修和维修流转。采用前后端分离的单体架构，面向学生、教师、管理员和维修人员。

[前端仓库](https://github.com/cabbage-stdio/campus-platform-web) · [接口文档](docs/API.md) · [配置说明](docs/SETUP.md)

## 功能与当前边界

| 模块 | 已有实现 |
| --- | --- |
| 身份与权限 | 登录、用户、角色、菜单、按钮权限及业务归属校验 |
| 基础资料 | 校园区域、座位、设备、设备型号的维护与查询 |
| 座位预约 | 日期与时段查询、多时段预约、本人记录、取消、管理备注与导出 |
| 使用管理 | 每个时段独立签到、提前签退、超时释放、正常结束的定时处理 |
| 报修工单 | 提交、修改、取消、派单、改派、驳回、接单、维修提交、确认和返修 |
| 过程记录 | 详情返回完整操作日志，前端展示时间线和历次维修记录 |
| 管理统计 | 工单与预约的创建区间统计、状态分布、按日／月／年趋势 |
| 附件与审计 | OSS 上传、报修／维修／反馈图片分组、操作日志 |

当前仍需补齐的交付条件：完整业务数据库初始化包、校园管理员区域数据范围、部分缓存与取消预约边界的验收。新增统计接口已实现，首页目前仍复用列表查询，尚未接入这两个接口。源码编译通过不等于所有角色和业务场景已完成联调。

## 架构

```mermaid
flowchart LR
    U[学生 / 教师 / 管理员 / 维修人员] --> W[Vue 3 前端]
    W -->|HTTP + Bearer Token| A[ruoyi-admin / Controller]
    A --> F[ruoyi-framework / 认证与权限]
    A --> C[ruoyi-campus / Service 与业务事务]
    A --> S[ruoyi-system / 用户角色菜单]
    C --> M[MyBatis Mapper / XML]
    S --> M
    M --> DB[(MySQL)]
    F --> R[(Redis / 登录态)]
    C --> R
    A --> O[阿里云 OSS / 图片]
    Q[ruoyi-quartz / 座位定时任务] --> C
```

预约采用主单、时段明细、座位占用三层记录。单个时段签退或超时只释放对应占用；工单流转在事务中记录状态和业务日志。数据库唯一约束用于预约冲突兜底，部署时必须核验实际业务库索引。

## 技术栈与目录

Java 17、Spring Boot 3.5.16、Spring Security、MyBatis、MySQL 8、Redis、Quartz、阿里云 OSS、Springdoc OpenAPI。依赖版本以 [pom.xml](pom.xml) 为准。

```text
ruoyi-admin/       启动模块、校园 Controller、上传及 OSS 配置
ruoyi-campus/      校园实体、DTO、VO、Service、Mapper 与 XML
ruoyi-common/      公共响应、工具、常量与异常
ruoyi-framework/   认证、安全与框架配置
ruoyi-system/      用户、角色、菜单等基础管理
ruoyi-quartz/      定时任务基础设施与座位处理任务
ruoyi-generator/   代码生成模块
sql/              框架 SQL 与部分增量、测试账号脚本
docs/             启动配置、接口文档与页面截图
```

## 启动步骤

1. 准备 JDK 17、Maven、MySQL 8 和 Redis。需要可用的业务库、角色菜单授权及 OSS 配置；详细前提见 [SETUP.md](docs/SETUP.md)。
2. 克隆仓库并进入后端目录：

   ```powershell
   git clone --branch springboot3 https://github.com/cabbage-stdio/campus-platform-server.git
   cd campus-platform-server
   ```

3. 按 [配置说明](docs/SETUP.md) 设置数据库、Redis、上传目录、Token 密钥和 OSS。不要直接使用仓库中的本机路径或环境配置。
4. 构建并启动：

   ```powershell
   mvn -pl ruoyi-admin -am clean package -DskipTests
   java -jar ruoyi-admin/target/ruoyi-admin.jar
   ```

   也可以在 IDE 中运行 `ruoyi-admin` 的 `com.ruoyi.RuoYiApplication`。默认端口为 `8080`。命令中的 `-DskipTests` 仅跳过测试，不代表业务验收通过。

5. 启动前端；如需自动释放座位，在任务管理中登记并启用 `seatBookingTask.execute()`，建议 Cron 为 `0/30 * * * * ?`，禁止并发。只添加类不会自动启用任务。

## 接口文档

- [静态业务接口说明](docs/API.md)：认证方式、响应格式、权限、预约、工单、统计与上传示例。
- 后端启动后访问 [Swagger UI](http://localhost:8080/swagger-ui/index.html)，选择 `campus` 分组。
- [校园业务 OpenAPI JSON](http://localhost:8080/v3/api-docs/campus)。接口路径不带前端的 `/dev-api` 前缀。

## 页面截图

以下为当前前端组件的隔离浏览器截图，使用演示账号和模拟接口数据展示布局；不作为真实业务联调或统计结果的证明。截图采集于 2026-12-08，来源见 [截图说明](docs/screenshots/README.md)。

| 个性化管理员首页 | 本人预约与时段签到 |
| --- | --- |
| ![管理员首页，演示数据](docs/screenshots/admin-home.png) | ![本人预约，演示数据](docs/screenshots/my-booking.png) |

![工单操作时间线与多轮维修，演示数据](docs/screenshots/repair-timeline.png)

## 验证

```powershell
mvn -pl ruoyi-admin -am compile -DskipTests
```

修改业务后还需使用实际角色核验权限、状态冲突、重复提交、单时段释放和事务回滚。静态文档列出当前接口及已知边界，不能替代数据库迁移或部署验收。

## 开源来源

本项目在 [RuoYi-Vue](https://gitee.com/y_project/RuoYi-Vue) 的 Spring Boot 3 分支基础上扩展，保留 `ruoyi-*` 模块、`com.ruoyi` 包名和原作者版权说明，遵循仓库中的 [MIT License](LICENSE)。
