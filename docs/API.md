# 校园业务接口文档

核对日期：2026-12-10。以当前 Controller、DTO、Service 和 Mapper 为依据。后端默认地址 `http://localhost:8080`；前端开发请求前缀 `/dev-api` 由 Vite 去除。

## 通用约定

- 登录后请求携带 `Authorization: Bearer <token>`。当前用户身份由后端登录态取得，不传入他人用户 ID 代替身份。
- JSON 写请求使用 `Content-Type: application/json`；上传使用 `multipart/form-data`；导出通常使用表单参数并返回二进制文件。
- 普通响应为 `{"code":200,"msg":"操作成功","data":...}`；分页为 `{"code":200,"msg":"查询成功","rows":[],"total":0}`，分页参数 `pageNum`、`pageSize`。
- 部分操作没有 `data`。业务失败、无权限、未登录时须检查响应 `code` 和 `msg`，不能仅凭 HTTP 200 判断成功。
- 日期使用 `yyyy-MM-dd`，普通业务日期时间使用北京时间。路径中的主单 `id` 与时段明细 `itemId` 是不同实体。
- 下表权限是接口入口权限；Service 仍会核验本人／受派归属、状态和时间窗口。区域管理员完整数据范围尚待补齐。

## 认证与基础信息

| 方法 | 路径 | 说明 |
| --- | --- | --- |
| GET | `/captchaImage` | 获取验证码开关及启用时的图片、uuid |
| POST | `/login` | `{username,password,code,uuid}`，验证码字段按开关填写；成功响应顶层 `token` |
| GET | `/getInfo` | 当前用户、角色和权限 |
| GET | `/getRouters` | 当前用户的动态菜单路由 |
| POST | `/logout` | 退出当前登录 |

## 座位预约

下表权限统一加前缀 `campus:booking:`。

| 方法 | 路径 | 权限后缀 | 参数与用途 |
| --- | --- | --- | --- |
| GET | `/campus/booking/seats` | `seats` | `areaId`、`floorNo`、`bookingDate` 必填；楼层座位与占用情况 |
| POST | `/campus/booking` | `add` | `{seatId,bookingDate,slotNos}` 创建一个预约主单 |
| GET | `/campus/booking/my` | `my` | 分页查询当前用户预约 |
| GET | `/campus/booking/list` | `list` | 管理分页查询 |
| GET | `/campus/booking/{id}` | `query` | 预约详情 |
| PUT | `/campus/booking/{id}/cancel` | `cancel` | `{cancelReason}`，取消本人整单 |
| PUT | `/campus/booking/{id}/admin/cancel` | `manage` | `{cancelReason}`，管理员取消 |
| PUT | `/campus/booking/{id}/admin/remark` | `manage` | `{remark}`，管理员备注 |
| PUT | `/campus/booking/items/{itemId}/check-in` | `checkIn` | 无请求体；按明细 ID 签到 |
| PUT | `/campus/booking/items/{itemId}/check-out` | `checkout` | 无请求体；按明细 ID 签退 |
| POST | `/campus/booking/export` | `export` | 查询条件表单，导出预约 |

创建请求示例，日期和 ID 应替换成当前可预约数据：

```json
{"seatId":1,"bookingDate":"2026-12-10","slotNos":[2,3]}
```

`slotNos` 为 1～5 的数组，最多 5 项。时段依次为 06:00～10:00、10:00～14:00、14:00～18:00、18:00～22:00、22:00～次日 00:00。每天 22:00 前开放今天至今天＋2 天，22:00 起开放至今天＋3 天。

| 对象 | 状态编码 |
| --- | --- |
| 预约主单 | `0` 正常，`1` 已取消 |
| 时段明细 | `0` 待签到，`1` 使用中，`2` 已结束，`3` 已超时 |

签到截止为 `min(时段结束, max(时段开始, 下单时间) + 20分钟)`；最早在时段开始后签到，结束时刻不能签到。重新预约已释放时段按新下单时间计算。签退要求已签到且当前时间早于结束前 20 分钟；最后 20 分钟（含边界）禁止签退。定时任务负责超时与正常结束，没有供客户端调用的“强制到期”接口。

整单取消与时段签退不同。当前取消实现仍需完善明细状态和并发条件校验，不应仅根据前端按钮判断允许取消。

## 报修与维修

路径前缀 `/campus/order`，权限前缀 `campus:order:`。

| 方法 | 相对路径 | 权限后缀 | 请求／用途 |
| --- | --- | --- | --- |
| POST | 根路径 | `add` | 提交报修，见下方示例 |
| PUT | 根路径 | `edit` 或 `my:edit` | `id` 加可修改报修信息，后端校验身份和状态 |
| GET | `/my/list` | `my:query` | 本人报修分页，后端强制限定报修人 |
| GET | `/list` | `list` | 管理分页查询 |
| GET | `/{id}` | `query`、`my:query`、`technician:query` 任一 | 按管理权限、本人或受派归属返回详情 |
| GET | `/technicians` | `query` | 派单候选维修人员 |
| PUT | `/{id}/dispatch` | `edit` | `{assigneeId}` 派单 |
| PUT | `/{id}/reassign` | `edit` | `{assigneeId}` 改派 |
| PUT | `/{id}/reject` | `edit` | `{reason}` 驳回 |
| PUT | `/{id}/cancel` | `my:cancel` | 取消本人可取消工单，无请求体 |
| PUT | `/{id}/confirm` | `my:confirm` | 确认维修完成，无请求体 |
| PUT | `/{id}/reopen` | `my:reopen` | `{reason,attachments}` 反馈未修好 |
| GET | `/technician/list` | `technician:list` | 本人受派工单分页，后端强制限定受派人 |
| PUT | `/{id}/accept` | `technician:accept` | 接单，无请求体 |
| PUT | `/{id}/repair` | `technician:repair` | `{repairResult,attachments}` 提交维修结果 |
| POST | `/export` | `export` | 查询条件表单，导出工单 |

```json
{
  "reportedItemName":"自习室照明灯",
  "faultType":"<实际字典值>",
  "areaId":1,
  "floorNo":2,
  "locationDetail":"东侧自习室",
  "contactPhone":"<联系人电话>",
  "description":"照明灯无法正常点亮",
  "attachments":[]
}
```

报修对象最多 100 字、描述最多 2000 字、维修结果最多 2000 字、驳回／返修原因最多 500 字。报修、维修、返修每次附件最多 5 张；无需强制关联设备。

状态编码为 `0` 待派单、`1` 待接单、`2` 处理中、`3` 待确认、`4` 已完成、`5` 已取消、`6` 已驳回。正常流转为 `0 → 1 → 2 → 3 → 4`；待确认时反馈未修好回到 `2`，符合条件的改派回到 `1`。其余操作以 Service 当前校验为准。

详情 `data.logs` 是完整业务操作记录数组，每项含 `id`、`actionType`、`operatorName`、`content`、`createTime`。前端按时间及 ID 正序展示，不合并多轮维修；没有独立时间线接口。`reportImages`、`repairImages`、`feedbackImages` 继续分别展示，当前详情的图片分组不代表每轮历史附件均随日志返回。

常见列表条件和详情字段以 DTO／VO 及 OpenAPI 为准；前端工单页面的时间范围使用 `params[beginCreateTime]`、`params[endCreateTime]`，不要与统计接口日期参数混用。

## 管理统计

两个 GET 接口均要求 `campus:statistics:query`：

| 路径 | 返回字段 |
| --- | --- |
| `/campus/statistics/orders` | `startDate,endDate,granularity,totalOrders,statusCounts,trendCounts` |
| `/campus/statistics/bookings` | `startDate,endDate,granularity,totalBookingCount,cancelledBookingCount,totalItemCount,itemStatusCounts,trendCounts` |

```text
GET /campus/statistics/orders?startDate=2026-12-01&endDate=2026-12-10&granularity=AUTO
GET /campus/statistics/bookings?startDate=2026-12-01&endDate=2026-12-10
```

- `startDate`、`endDate` 必填且开始不晚于结束。整个结束日期计入，SQL 使用 `[开始日00:00, 结束日次日00:00)`。
- `granularity` 接受 `AUTO`、`DAY`、`MONTH`、`YEAR`；省略／空值视作 `AUTO`。按天超过 60 天自动转月，按月跨度超过 36 个月自动转年；响应返回实际粒度。
- 按**创建日期**选取工单／预约主单，不是按预约使用日期，也不是按超时或取消发生日期统计。今日、近七日、自选区间复用同一接口。
- 预约明细统计跟随区间内主单。`totalBookingCount` 为主单数，`totalItemCount` 为时段数；`cancelledBookingCount` 为这些主单当前已取消的数量。
- `statusCounts`／`itemStatusCounts` 每项为 `{status,count}`。时段状态 `3` 的数量表示该批预约当前超时未签到的时段数，不是超时人数，也不是该日期区间发生的超时事件数。
- `trendCounts` 每项为 `{period,count}`，只返回存在记录的日期／月份／年份，空桶由调用方补零。不存在的状态也不返回零项。
- 状态分布是查询时的当前状态，不是区间结束时的历史快照；首页尚未调用这些接口。

## 基础资料

区域 `/campus/area`、设备型号 `/campus/model`、设备 `/campus/device`、座位 `/campus/seat` 共用以下路由形态；权限分别使用 `campus:area:`、`campus:model:`、`campus:device:`、`campus:seat:`。

| 方法 | 相对路径 | 权限后缀 |
| --- | --- | --- |
| GET | `/list` | `list` |
| GET | `/{id}` | `query` |
| POST | 根路径 | `add` |
| PUT | 根路径 | `edit` |
| DELETE | `/{ids}` | `remove` |
| POST | `/export` | `export` |

`ids` 为逗号分隔 ID。创建／更新字段以对应实体及 OpenAPI 为准，不把这组管理员权限授予只需预约或报修的用户。

## 上传与附件

| 方法 | 路径 | 参数 |
| --- | --- | --- |
| POST | `/common/upload` | multipart `file` 单文件 |
| POST | `/common/uploads` | multipart `files` 多图片 |

单文件响应顶层含 `fileName`（OSS 对象键）、`newFileName`、`originalFilename`、`url`（临时签名预览）。多文件返回对应复数字段及逗号分隔内容，使用前核对当前上传组件封装。

提交业务附件的元素形态：

```json
{"fileName":"photo.png","fileUrl":"upload/2026-12-10/example.png","fileSize":1024,"mimeType":"image/png","sortOrder":0}
```

`fileUrl` 保存对象键，不能把会过期的签名 URL 当永久对象键持久化。类型、大小及归属仍需按实际后端约束核验；前端校验不代替服务端校验。接口调试中的 Token、手机号、签名 URL 和 OSS 密钥不得提交到仓库。
