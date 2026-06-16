-- 初始化数据
-- 说明：密码字段先以明文写入，应用启动时 PasswordInitializer 会自动用 BCrypt 加密（仅加密一次）。

-- 佣金配置
INSERT INTO commission_config (id, business_type, base_amount, president_ratio, captain_ratio, member_ratio, create_time, update_time)
SELECT * FROM (SELECT 1 AS id, 'MOBILE' AS business_type, 100.00 AS base_amount, 0.1000 AS president_ratio, 0.0500 AS captain_ratio, 0.8500 AS member_ratio, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM commission_config WHERE business_type='MOBILE');
INSERT INTO commission_config (id, business_type, base_amount, president_ratio, captain_ratio, member_ratio, create_time, update_time)
SELECT * FROM (SELECT 2 AS id, 'BROADBAND' AS business_type, 150.00 AS base_amount, 0.1000 AS president_ratio, 0.0500 AS captain_ratio, 0.8500 AS member_ratio, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM commission_config WHERE business_type='BROADBAND');
INSERT INTO commission_config (id, business_type, base_amount, president_ratio, captain_ratio, member_ratio, create_time, update_time)
SELECT * FROM (SELECT 3 AS id, 'SECONDARY' AS business_type, 50.00 AS base_amount, 0.1000 AS president_ratio, 0.0500 AS captain_ratio, 0.8500 AS member_ratio, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM commission_config WHERE business_type='SECONDARY');

-- 校园
INSERT INTO campus (id, name, city, address, manager_id, create_time)
SELECT * FROM (SELECT 1 AS id, '南昌大学青创社' AS name, '南昌' AS city, '江西省南昌市红谷滩区学府大道999号' AS address, 3 AS manager_id, NOW() AS create_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM campus WHERE id=1);

-- 用户（明文密码，启动时自动加密）
-- 省分管理员 admin / Admin123456
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 1 AS id, 'admin' AS username, 'Admin123456' AS password, '省分管理员' AS real_name, '13000000001' AS phone, 'PROVINCE_ADMIN' AS role, NULL AS parent_id, NULL AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='admin');
-- 地市管理员 city / 123456
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 2 AS id, 'city' AS username, '123456' AS password, '南昌地市管理员' AS real_name, '13000000002' AS phone, 'CITY_ADMIN' AS role, 1 AS parent_id, NULL AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='city');
-- 校园经理 manager / 123456
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 3 AS id, 'manager' AS username, '123456' AS password, '南昌大学校园经理' AS real_name, '13000000003' AS phone, 'CAMPUS_MANAGER' AS role, 2 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='manager');
-- 社长 president / 123456
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 4 AS id, 'president' AS username, '123456' AS password, '张社长' AS real_name, '13000000004' AS phone, 'PRESIDENT' AS role, 3 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='president');
-- 队长 captain1 / 123456
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 5 AS id, 'captain1' AS username, '123456' AS password, '李队长' AS real_name, '13000000005' AS phone, 'CAPTAIN' AS role, 4 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='captain1');
-- 队长 captain2 / 123456
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 6 AS id, 'captain2' AS username, '123456' AS password, '王队长' AS real_name, '13000000006' AS phone, 'CAPTAIN' AS role, 4 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='captain2');
-- 队员 member1 / 123456 （队长1下）
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 7 AS id, 'member1' AS username, '123456' AS password, '赵队员' AS real_name, '13000000007' AS phone, 'MEMBER' AS role, 5 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='member1');
-- 队员 member2 / 123456 （队长1下）
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 8 AS id, 'member2' AS username, '123456' AS password, '钱队员' AS real_name, '13000000008' AS phone, 'MEMBER' AS role, 5 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='member2');
-- 队员 member3 / 123456 （队长2下）
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 9 AS id, 'member3' AS username, '123456' AS password, '孙队员' AS real_name, '13000000009' AS phone, 'MEMBER' AS role, 6 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='member3');
-- 队员 member4 / 123456 （队长2下）
INSERT INTO sys_user (id, username, password, real_name, phone, role, parent_id, campus_id, status, create_time, update_time)
SELECT * FROM (SELECT 10 AS id, 'member4' AS username, '123456' AS password, '周队员' AS real_name, '13000000010' AS phone, 'MEMBER' AS role, 6 AS parent_id, 1 AS campus_id, 1 AS status, NOW() AS create_time, NOW() AS update_time) AS tmp
WHERE NOT EXISTS (SELECT 1 FROM sys_user WHERE username='member4');
