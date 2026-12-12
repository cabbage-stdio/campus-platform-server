-- 统计分析菜单。前端文件先部署，再执行本脚本，最后退出并重新登录以刷新菜单。
-- 可重复执行；仅新增缺失菜单，不覆盖已有菜单，不修改业务数据，不向普通角色自动授予全局统计权限。
-- 已有同名或同路径菜单时，请核对下方查询结果；尤其确认组件路径与 campus:statistics:query 权限。
-- 超级管理员可读取全部正常菜单。其他获准查看全校统计的管理角色，需手动勾选目录及两个子菜单。
SET NAMES utf8mb4;
START TRANSACTION;

INSERT INTO sys_menu
    (menu_name, parent_id, order_num, path, component, route_name, is_frame, is_cache,
     menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT '统计分析', 0, 5, 'statistics', NULL, 'CampusStatistics', 1, 1,
       'M', '0', '0', '', 'chart', 'admin', NOW(), '全校预约与工单统计，仅向获准管理角色开放'
WHERE NOT EXISTS (SELECT 1 FROM sys_menu WHERE parent_id = 0 AND path = 'statistics');

SET @campus_statistics_parent = (
    SELECT menu_id FROM sys_menu
    WHERE parent_id = 0 AND path = 'statistics' AND menu_type = 'M'
    ORDER BY menu_id LIMIT 1
);

INSERT INTO sys_menu
    (menu_name, parent_id, order_num, path, component, route_name, is_frame, is_cache,
     menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT '工单统计', @campus_statistics_parent, 1, 'orders', 'campus/statistics/orders/index',
       'OrderStatistics', 1, 1, 'C', '0', '0', 'campus:statistics:query', 'chart', 'admin', NOW(),
       '按创建日期汇总工单数量及当前状态'
WHERE @campus_statistics_parent IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM sys_menu
      WHERE component = 'campus/statistics/orders/index' OR route_name = 'OrderStatistics'
         OR (parent_id = @campus_statistics_parent AND path = 'orders')
  );

INSERT INTO sys_menu
    (menu_name, parent_id, order_num, path, component, route_name, is_frame, is_cache,
     menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT '预约统计', @campus_statistics_parent, 2, 'bookings', 'campus/statistics/bookings/index',
       'BookingStatistics', 1, 1, 'C', '0', '0', 'campus:statistics:query', 'date-range', 'admin', NOW(),
       '按主单创建日期汇总预约单、所含时段及其当前状态'
WHERE @campus_statistics_parent IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM sys_menu
      WHERE component = 'campus/statistics/bookings/index' OR route_name = 'BookingStatistics'
         OR (parent_id = @campus_statistics_parent AND path = 'bookings')
  );

COMMIT;

SELECT menu_id, parent_id, menu_name, path, component, route_name, perms, status
FROM sys_menu
WHERE menu_id = @campus_statistics_parent
   OR component IN ('campus/statistics/orders/index', 'campus/statistics/bookings/index')
ORDER BY parent_id, order_num;
