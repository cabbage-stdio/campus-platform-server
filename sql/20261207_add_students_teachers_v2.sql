-- MySQL 8.x：新增 900 个学生、100 个教师测试账号，校验通过后自动提交。
-- 在 campus_platform 库中完整执行本文件，所有语句使用同一个连接。
-- 学生账号：2024034700101 至 2024034701000；教师账号：teacher001 至 teacher100。
-- 密码、部门沿用学生 2024034700100；不修改已有账号，不包含明文密码。
-- 角色沿用 100/campus_student、103/campus_teacher；重复执行会报错并回滚，避免重复新增。

SET NAMES utf8mb4;

DELIMITER $$
DROP PROCEDURE IF EXISTS import_campus_accounts_20261207_v2$$
CREATE PROCEDURE import_campus_accounts_20261207_v2()
BEGIN
    DECLARE source_dept_id BIGINT;
    DECLARE source_password VARCHAR(100);
    DECLARE inserted_users INT DEFAULT 0;
    DECLARE inserted_roles INT DEFAULT 0;
    DECLARE student_accounts INT DEFAULT 0;
    DECLARE teacher_accounts INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        DROP TEMPORARY TABLE IF EXISTS tmp_campus_accounts_20261207_v2;
        RESIGNAL;
    END;

    IF DATABASE() <> 'campus_platform' OR DATABASE() IS NULL THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Wrong database: select campus_platform first';
    END IF;

    SET TRANSACTION ISOLATION LEVEL READ COMMITTED;
    START TRANSACTION;

    IF (SELECT COUNT(*) FROM sys_role
        WHERE status = '0' AND del_flag = '0'
          AND ((role_id = 100 AND role_key = 'campus_student')
            OR (role_id = 103 AND role_key = 'campus_teacher'))) <> 2 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Student or teacher role is missing or inactive';
    END IF;

    IF (SELECT COUNT(*) FROM sys_user
        WHERE user_name = '2024034700100'
          AND status = '0' AND del_flag = '0'
          AND CHAR_LENGTH(password) = 60
          AND LEFT(password, 4) IN ('$2a$', '$2b$', '$2y$')) <> 1 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Source account is missing, inactive, or has an invalid password format';
    END IF;

    SELECT dept_id, password INTO source_dept_id, source_password
    FROM sys_user
    WHERE user_name = '2024034700100' AND status = '0' AND del_flag = '0'
    FOR SHARE;

    CREATE TEMPORARY TABLE tmp_campus_accounts_20261207_v2 (
        user_name VARCHAR(30) NOT NULL PRIMARY KEY,
        nick_name VARCHAR(30) NOT NULL,
        role_id BIGINT NOT NULL
    ) ENGINE = InnoDB;

    INSERT INTO tmp_campus_accounts_20261207_v2 (user_name, nick_name, role_id)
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
    FROM seq WHERE n <= 100;

    IF EXISTS (SELECT 1 FROM tmp_campus_accounts_20261207_v2 t
               JOIN sys_user u ON u.user_name = t.user_name) THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Candidate accounts already exist; no existing accounts were changed';
    END IF;

    INSERT INTO sys_user (
        dept_id, user_name, nick_name, user_type,
        email, phonenumber, sex, avatar, password,
        status, del_flag, pwd_update_date, create_by, create_time, remark
    )
    SELECT source_dept_id, user_name, nick_name, '00',
           '', '', '2', '', source_password,
           '0', '0', NOW(), 'batch_20261207', NOW(), 'campus-test-accounts-20261207'
    FROM tmp_campus_accounts_20261207_v2
    ORDER BY role_id, user_name;
    SET inserted_users = ROW_COUNT();

    IF inserted_users <> 1000 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'User insert count is not 1000; transaction rolled back';
    END IF;

    INSERT INTO sys_user_role (user_id, role_id)
    SELECT u.user_id, t.role_id
    FROM tmp_campus_accounts_20261207_v2 t
    JOIN sys_user u ON u.user_name = t.user_name
    WHERE u.create_by = 'batch_20261207'
      AND u.remark = 'campus-test-accounts-20261207';
    SET inserted_roles = ROW_COUNT();

    SELECT COALESCE(SUM(t.role_id = 100), 0), COALESCE(SUM(t.role_id = 103), 0)
    INTO student_accounts, teacher_accounts
    FROM tmp_campus_accounts_20261207_v2 t
    JOIN sys_user u ON u.user_name = t.user_name
    JOIN sys_user_role ur ON ur.user_id = u.user_id AND ur.role_id = t.role_id
    WHERE u.status = '0' AND u.del_flag = '0'
      AND u.create_by = 'batch_20261207'
      AND u.remark = 'campus-test-accounts-20261207';

    IF inserted_roles <> 1000 OR student_accounts <> 900 OR teacher_accounts <> 100 THEN
        SIGNAL SQLSTATE '45000' SET MESSAGE_TEXT = 'Expected 900 students, 100 teachers and 1000 role links; transaction rolled back';
    END IF;

    COMMIT;
    DROP TEMPORARY TABLE tmp_campus_accounts_20261207_v2;

    SELECT 'COMMITTED' AS result, DATABASE() AS db_name,
           inserted_users AS inserted_users, inserted_roles AS inserted_role_links,
           student_accounts AS students, teacher_accounts AS teachers;
END$$
CALL import_campus_accounts_20261207_v2()$$
DROP PROCEDURE import_campus_accounts_20261207_v2$$
DELIMITER ;
