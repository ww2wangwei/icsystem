-- 更新 sys_permission.menu_url：确保不为 NULL，并映射到前端实际资源路径（基于 vue-project/src/router/index.ts）
-- 执行前请备份数据库；本脚本适用于 MySQL 8.0+

START TRANSACTION;

-- 0) 规范化现有数据：将 NULL 统一替换为空字符串，避免 NOT NULL 变更失败
UPDATE `sys_permission`
SET `menu_url` = ''
WHERE `menu_url` IS NULL;

-- 1) 系统管理模块菜单路径映射（permission_type = 1 为菜单）
--    参考前端路由：/admin/system, /admin/users, /admin/roles, /admin/permissions, /admin/user-roles
UPDATE `sys_permission`
SET `menu_url` = '/admin/system'
WHERE `permission_code` = 'system' AND `permission_type` = 1;

UPDATE `sys_permission`
SET `menu_url` = '/admin/users'
WHERE `permission_code` = 'system:user' AND `permission_type` = 1;

UPDATE `sys_permission`
SET `menu_url` = '/admin/roles'
WHERE `permission_code` = 'system:role' AND `permission_type` = 1;

UPDATE `sys_permission`
SET `menu_url` = '/admin/permissions'
WHERE `permission_code` = 'system:permission' AND `permission_type` = 1;

UPDATE `sys_permission`
SET `menu_url` = '/admin/user-roles'
WHERE `permission_code` = 'system:user_role' AND `permission_type` = 1;

-- 2) 将字段改为 NOT NULL，默认值为空字符串，保持与原表字符集与排序规则一致
ALTER TABLE `sys_permission`
MODIFY COLUMN `menu_url` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '菜单URL';

COMMIT;