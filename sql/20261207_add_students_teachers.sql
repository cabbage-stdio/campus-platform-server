-- 新增 900 个学生测试账号、100 个教师测试账号（MySQL 8.x）。
-- 在项目实际数据库中执行；不要使用数据库工具的“每条语句使用新连接”模式。
-- 角色来自用户提供的数据库查询截图：100 学生，103 老师。
-- 学生学号：2024034700101 ~ 2024034701000。
-- 教师账号：teacher001 ~ teacher100。
-- 登录密码沿用现有学生100（2024034700100）的密码，不修改原账号。
-- 老赵（wx）、老李（wy）及其他已有账号均不修改。
-- 最后手动选择 COMMIT 或 ROLLBACK；本文件不自动提交。

SET NAMES utf8mb4;

SELECT DATABASE() AS current_database;

-- 开始前核对角色及密码来源；不显示密码或哈希。
SELECT role_id, role_name, role_key, status, del_flag
FROM sys_role
WHERE role_id IN (100, 103);

SELECT user_id, user_name, nick_name, status, del_flag
FROM sys_user
WHERE user_name = '2024034700100';

DROP TEMPORARY TABLE IF EXISTS tmp_campus_new_accounts_20261207;
CREATE TEMPORARY TABLE tmp_campus_new_accounts_20261207 (
    user_name VARCHAR(30) NOT NULL PRIMARY KEY,
    nick_name VARCHAR(30) NOT NULL,
    role_id BIGINT NOT NULL
);

-- 先生成候选名单，此处尚未修改业务表。
INSERT INTO tmp_campus_new_accounts_20261207 (user_name, nick_name, role_id)
WITH RECURSIVE seq AS (
    SELECT 1 AS n
    UNION ALL
    SELECT n + 1 FROM seq WHERE n < 900
)
SELECT CONCAT('202403470', LPAD(n + 100, 4, '0')),
       CONCAT('学生', LPAD(n + 100, 4, '0')), 100
FROM seq
UNION ALL
SELECT CONCAT('teacher', LPAD(n, 3, '0')),
       CONCAT('教师', LPAD(n, 3, '0')), 103
FROM seq
WHERE n <= 100;

START TRANSACTION;

-- 连同已逻辑删除的同名账号一起跳过，避免复用旧身份。
DELETE t
FROM tmp_campus_new_accounts_20261207 t
JOIN sys_user u ON u.user_name = t.user_name;

SELECT role_id, COUNT(*) AS planned_new_accounts
FROM tmp_campus_new_accounts_20261207
GROUP BY role_id;

-- 两个角色和密码来源均有效才允许新增；不凭空创建或扩大角色权限。
SET @campus_accounts_ready = (
    (SELECT COUNT(*) FROM sys_role
     WHERE status = '0' AND del_flag = '0'
       AND ((role_id = 100 AND role_key = 'campus_student')
         OR (role_id = 103 AND role_key = 'campus_teacher'))) = 2
    AND
    (SELECT COUNT(*) FROM sys_user
     WHERE user_name = '2024034700100'
       AND status = '0' AND del_flag = '0'
       AND CHAR_LENGTH(password) = 60
       AND LEFT(password, 4) IN ('$2a$', '$2b$', '$2y$')) = 1
);

SELECT @campus_accounts_ready AS prerequisites_ok;

-- 主键由数据库自增；部门沿用现有学生100（截图中为 NULL）。
-- 手机、邮箱留空，不生成虚假的联系方式。
INSERT INTO sys_user (
    dept_id, user_name, nick_name, user_type,
    email, phonenumber, sex, avatar, password,
    status, del_flag, pwd_update_date, create_by, create_time, remark
)
SELECT source.dept_id, t.user_name, t.nick_name, '00',
       '', '', '2', '', source.password,
       '0', '0', NOW(), 'batch_20261207', NOW(),
       'campus-test-accounts-20261207'
FROM tmp_campus_new_accounts_20261207 t
JOIN sys_user source ON source.user_name = '2024034700100'
WHERE @campus_accounts_ready = 1
ORDER BY t.role_id, t.user_name;

SET @campus_inserted_users = ROW_COUNT();

-- 只给本轮名单中新建的账号分配角色，不给已有同名账号追加权限。
INSERT INTO sys_user_role (user_id, role_id)
SELECT u.user_id, t.role_id
FROM tmp_campus_new_accounts_20261207 t
JOIN sys_user u ON u.user_name = t.user_name
WHERE @campus_accounts_ready = 1
  AND u.create_by = 'batch_20261207'
  AND u.remark = 'campus-test-accounts-20261207'
  AND NOT EXISTS (
      SELECT 1 FROM sys_user_role ur
      WHERE ur.user_id = u.user_id AND ur.role_id = t.role_id
  );

SET @campus_inserted_roles = ROW_COUNT();

-- 首次执行且无账号冲突时：新增用户 1000，角色关联 1000。
SELECT @campus_accounts_ready AS prerequisites_ok,
       @campus_inserted_users AS inserted_users,
       @campus_inserted_roles AS inserted_role_links;

SELECT t.role_id, r.role_name, COUNT(*) AS new_accounts_with_role
FROM tmp_campus_new_accounts_20261207 t
JOIN sys_user u ON u.user_name = t.user_name
JOIN sys_user_role ur ON ur.user_id = u.user_id AND ur.role_id = t.role_id
JOIN sys_role r ON r.role_id = t.role_id
WHERE u.create_by = 'batch_20261207'
  AND u.remark = 'campus-test-accounts-20261207'
GROUP BY t.role_id, r.role_name;

-- 核对以上结果后，在同一个连接中单独执行其中一句：
-- COMMIT;
-- ROLLBACK;
-- 如果任一语句报错，执行 ROLLBACK，不要提交。
-- 确认提交或回滚后可关闭本连接，临时表自动释放。
