-- 只读排查：900 个学生、100 个教师账号执行后无变化。
-- IDEA：在执行旧脚本的原 Console 中，全选本文件并执行全部语句。
-- 不要先执行 COMMIT、ROLLBACK 或重跑新增脚本，以免丢失排查线索。
-- 本文件不会新增用户，也不会提交或回滚原连接的事务。

SELECT DATABASE() AS current_database,
       CONNECTION_ID() AS connection_id,
       VERSION() AS mysql_version,
       @@autocommit AS autocommit_setting,
       @campus_accounts_ready AS old_prerequisites_ok,
       @campus_inserted_users AS old_inserted_users,
       @campus_inserted_roles AS old_inserted_role_links;
-- old_* 为 NULL：本连接没有执行到变量赋值，或连接已经更换；
-- 不能单凭 NULL 判定新增失败。@@autocommit 也不能单独判断事务是否已提交。

SELECT role_id, role_name, role_key, status, del_flag,
       CASE
           WHEN role_id = 100 AND role_key = 'campus_student'
                AND status = '0' AND del_flag = '0' THEN 'PASS'
           WHEN role_id = 103 AND role_key = 'campus_teacher'
                AND status = '0' AND del_flag = '0' THEN 'PASS'
           ELSE 'FAIL: old script expects another role key or active status'
       END AS old_role_check
FROM sys_role
ORDER BY role_id;

-- 只展示格式检查结果，不展示密码及哈希。
SELECT user_id, user_name, nick_name, status, del_flag,
       CHAR_LENGTH(password) AS password_length,
       CASE WHEN status = '0' AND del_flag = '0'
                  AND CHAR_LENGTH(password) = 60
                  AND LEFT(password, 4) IN ('$2a$', '$2b$', '$2y$')
            THEN 'PASS' ELSE 'FAIL' END AS old_source_check
FROM sys_user
WHERE user_name = '2024034700100';
-- 无行返回表示旧脚本指定的密码来源账号不存在。

SELECT
    (SELECT COUNT(*) FROM sys_role
     WHERE status = '0' AND del_flag = '0'
       AND ((role_id = 100 AND role_key = 'campus_student')
         OR (role_id = 103 AND role_key = 'campus_teacher')))
        AS matching_roles_expected_2,
    (SELECT COUNT(*) FROM sys_user
     WHERE user_name = '2024034700100'
       AND status = '0' AND del_flag = '0'
       AND CHAR_LENGTH(password) = 60
       AND LEFT(password, 4) IN ('$2a$', '$2b$', '$2y$'))
        AS matching_source_expected_1;

SELECT COUNT(*) AS batch_users_visible_in_this_connection,
       COALESCE(SUM(user_name REGEXP '^202403470[0-9]{4}$'
                    AND user_name BETWEEN '2024034700101' AND '2024034701000'), 0)
           AS batch_students,
       COALESCE(SUM(user_name REGEXP '^teacher[0-9]{3}$'
                    AND user_name BETWEEN 'teacher001' AND 'teacher100'), 0)
           AS batch_teachers
FROM sys_user
WHERE create_by = 'batch_20261207'
  AND remark = 'campus-test-accounts-20261207';

SELECT r.role_id, r.role_name, COUNT(*) AS batch_role_links
FROM sys_user u
JOIN sys_user_role ur ON ur.user_id = u.user_id
JOIN sys_role r ON r.role_id = ur.role_id
WHERE u.create_by = 'batch_20261207'
  AND u.remark = 'campus-test-accounts-20261207'
GROUP BY r.role_id, r.role_name;

-- 旧脚本会跳过以下范围内所有已存在的账号，包括逻辑删除账号。
SELECT
    SUM(user_name REGEXP '^202403470[0-9]{4}$'
        AND user_name BETWEEN '2024034700101' AND '2024034701000')
        AS existing_student_candidates,
    SUM(user_name REGEXP '^teacher[0-9]{3}$'
        AND user_name BETWEEN 'teacher001' AND 'teacher100')
        AS existing_teacher_candidates
FROM sys_user;

-- 提交核实：在另一个新建 Console 连接里，仅重复 batch_users 查询。
-- 原连接可见、新连接不可见，且连接的是同一服务器和库：通常为尚未提交。
-- 请将诊断结果发回，确认后再执行新增或提交操作。
