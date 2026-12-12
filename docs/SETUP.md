# 后端启动与环境配置

核对日期：2026-12-12。以下示例均为占位值，需要替换为自己的环境；不提供可登录的默认演示账号。

## 1. 数据库准备

**当前仓库没有完整的校园业务初始化包。** 仅执行框架 SQL，不能得到可运行的完整业务系统。已有业务库可以继续使用；新环境需另行准备与当前 Mapper 一致的业务建表、字典和菜单授权数据。

| 文件／数据 | 用途与顺序 |
| --- | --- |
| `sql/ry_20260417.sql` | 若依基础表和基础数据；仅用于新的空库，已有库不要重复导入 |
| `sql/quartz.sql` | 定时任务表；核对现有表后按需要执行 |
| 校园业务表、字典及菜单 | 完整导出尚未随仓库提供；需在首次运行前准备 |
| `repair_device_auto_code.sql`、`seat_booking_my_menu.sql`、`seat_expand_to_86.sql` | 针对已有业务表与既定数据的增量；先阅读前提，不要按文件名全部执行 |
| [20261210_statistics_menus.sql](../sql/20261210_statistics_menus.sql) | 部署统计页面后执行，补充缺失的统计目录和两个子菜单。已有菜单与角色授权保持不变 |
| `20261207_add_students_teachers_v2.sql` | 可选测试账号扩充脚本，依赖指定来源账号和角色；不是初始化脚本。历史已有成功执行记录，不要重复执行 |
| 旧版账号脚本与 `20261207_diagnose_accounts.sql` | 保留排查历史；诊断文件为只读，不推荐用旧版替代 v2 |

重点核对 `seat_booking`、`seat_booking_item`、`seat_slot_occupancy`、`repair_order`、`repair_order_log`、`repair_order_attachment` 等业务表。占用表应具备“座位＋日期＋时段”和“用户＋日期＋时段”的唯一约束；数据库必须包含签到截止、签到、签退、结束时间等当前字段。

### 统计菜单与授权

1. 确认已部署前端统计页面，并在目标业务库执行统计菜单脚本。脚本仅补充缺失的菜单，不修改业务记录。
2. 检查脚本末尾的查询结果。工单统计组件应为 `campus/statistics/orders/index`，预约统计组件应为 `campus/statistics/bookings/index`。已有菜单配置冲突时需手动核对。
3. 两个接口共用 `campus:statistics:query`，可查看全校数据。需要为非超级管理员开放统计时，在角色管理中仅向获准角色授予“统计分析”目录及相应子菜单。重新登录后核对页面访问和接口权限。

## 2. 本地配置

主配置位于 `ruoyi-admin/src/main/resources/application.yml`，默认激活 `druid`，数据库配置位于同目录 `application-druid.yml`。建议通过 IDE 环境变量或外部配置覆盖本机信息，避免把凭据提交进仓库。

可以在**仓库外**创建 `application-local.yml`，例如以下内容：

```yaml
spring:
  datasource:
    druid:
      master:
        url: ${CAMPUS_DB_URL}
        username: ${CAMPUS_DB_USER}
        password: ${CAMPUS_DB_PASSWORD}
  data:
    redis:
      host: ${CAMPUS_REDIS_HOST:127.0.0.1}
      port: ${CAMPUS_REDIS_PORT:6379}
      password: ${CAMPUS_REDIS_PASSWORD:}
ruoyi:
  profile: ${CAMPUS_UPLOAD_PATH}
token:
  secret: ${CAMPUS_TOKEN_SECRET}
aliyun:
  oss:
    endpoint: ${CAMPUS_OSS_ENDPOINT}
    region: ${CAMPUS_OSS_REGION}
    bucket: ${CAMPUS_OSS_BUCKET}
    public-url: ${CAMPUS_OSS_PUBLIC_URL}
```

先在启动进程的环境中设置以上变量，再通过明确文件路径加载外部配置，保留默认 `druid` profile：

```powershell
java -jar ruoyi-admin/target/ruoyi-admin.jar --spring.config.additional-location=file:C:/campus-config/application-local.yml
```

外部文件是普通附加配置，文件名含 `local` 不要求启用 `local` profile。数据库 URL 示例格式为 `jdbc:mysql://127.0.0.1:3306/campus_platform?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai`；上传路径应指向存在且可写的本地目录。使用独立的 Token 密钥。

## 3. OSS 与图片

OSS 客户端通过环境变量凭据提供器读取 `OSS_ACCESS_KEY_ID`、`OSS_ACCESS_KEY_SECRET`；在启动后端的终端或 IDE 运行配置中设置，不要写入 README、截图或源码。

单文件上传返回有效期约 10 分钟的预签名 `url` 和永久对象键 `fileName`。业务附件持久化对象键；详情预览当前按 `aliyun.oss.public-url` 拼接。该地址必须符合实际可访问方式；私有 Bucket 不能仅靠拼接地址获得访问权限，需按实际存储方案补齐签名访问逻辑。头像仍有独立的现有处理路径。

## 4. 定时任务

在“系统监控 → 定时任务”按实际菜单配置新增：

| 项目 | 值 |
| --- | --- |
| 调用目标 | `seatBookingTask.execute()` |
| Cron | `0/30 * * * * ?` |
| 并发执行 | 禁止 |
| 状态 | 正常／启用 |

任务扫描到期明细并以条件更新处理，超时与正常结束仅释放相关时段。扫描间隔会产生短暂处理延迟，不能把“到时”理解为恰好在同一毫秒执行。

## 5. 启动排查

| 现象 | 检查 |
| --- | --- |
| 数据库或 Redis 连接失败 | 进程实际收到的配置、服务端口、库名与网络权限 |
| Mapper 报表或字段不存在 | 是否只有若依基础表，校园业务表结构是否匹配 |
| 登录后没有菜单／接口无权限 | 数据库角色菜单、按钮权限和接口权限是否一致 |
| 上传失败或旧图片打不开 | 环境变量、OSS 地域、Bucket 权限、预览地址与签名有效期 |
| 超时后仍有占用 | 任务是否启用、任务日志、明细截止时间与状态 |
| 新增接口在正在运行的服务中不存在 | 重新构建并重启后端，检查实际启动的 JAR 与端口 |

开发验证在北京时间下进行。上线时另行配置 HTTPS、反向代理和私密配置；本仓库不包含已完成的生产部署。
