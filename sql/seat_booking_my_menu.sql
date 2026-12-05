-- 将“我的预约”从学生预约按钮提升为独立页面，保留既有菜单 ID 和角色授权。
-- 可重复执行；只调整预约相关菜单，不修改预约业务数据。
SET NAMES utf8mb4;
START TRANSACTION;

SET @student_booking_menu = (
    SELECT menu_id FROM sys_menu
    WHERE component = 'campus/seatBooking/index' AND menu_type = 'C' LIMIT 1
);
SET @booking_parent = (SELECT parent_id FROM sys_menu WHERE menu_id = @student_booking_menu);
SET @my_booking_menu = (
    SELECT menu_id FROM sys_menu
    WHERE component = 'campus/myBooking/index' OR perms = 'campus:booking:my'
    ORDER BY menu_type = 'C' DESC, menu_id LIMIT 1
);

INSERT INTO sys_menu
    (menu_name, parent_id, order_num, path, component, route_name, is_frame, is_cache,
     menu_type, visible, status, perms, icon, create_by, create_time, remark)
SELECT '我的预约', @booking_parent, 4, 'myBooking', 'campus/myBooking/index', 'MyBooking',
       1, 1, 'C', '0', '0', 'campus:booking:my', 'date-range', 'admin', NOW(), '学生独立预约与签到页面'
WHERE @my_booking_menu IS NULL AND @student_booking_menu IS NOT NULL;

SET @my_booking_menu = (
    SELECT menu_id FROM sys_menu
    WHERE component = 'campus/myBooking/index' OR perms = 'campus:booking:my'
    ORDER BY menu_type = 'C' DESC, menu_id LIMIT 1
);

UPDATE sys_menu
SET menu_name = '我的预约', parent_id = @booking_parent, order_num = 4,
    path = 'myBooking', component = 'campus/myBooking/index', route_name = 'MyBooking',
    is_frame = 1, is_cache = 1, menu_type = 'C', visible = '0', status = '0',
    icon = 'date-range', update_by = 'admin', update_time = NOW()
WHERE menu_id = @my_booking_menu AND @student_booking_menu IS NOT NULL;

UPDATE sys_menu
SET parent_id = @my_booking_menu, update_by = 'admin', update_time = NOW()
WHERE parent_id = @student_booking_menu AND menu_type = 'F'
  AND perms IN ('campus:booking:cancel', 'campus:booking:checkIn', 'campus:booking:checkout')
  AND @my_booking_menu IS NOT NULL;

INSERT INTO sys_role_menu (role_id, menu_id)
SELECT DISTINCT source.role_id, @my_booking_menu
FROM sys_role_menu source
WHERE source.menu_id = @student_booking_menu AND @my_booking_menu IS NOT NULL
  AND NOT EXISTS (
      SELECT 1 FROM sys_role_menu existing
      WHERE existing.role_id = source.role_id AND existing.menu_id = @my_booking_menu
  );

COMMIT;
