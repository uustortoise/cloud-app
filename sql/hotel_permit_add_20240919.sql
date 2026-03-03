SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

BEGIN;
INSERT INTO `h_permit` (`id`, `parent_id`, `permit_name`, `keyword`, `description`, `create_date`) VALUES (14, NULL, '设备管理', 'device:manager', '设备管理页面', '2024-09-18 12:37:41');
INSERT INTO `h_permit` (`id`, `parent_id`, `permit_name`, `keyword`, `description`, `create_date`) VALUES (15, 14, '设备数据列表', 'nxtdata:list', '设备数据列表', '2024-09-18 20:40:07');
INSERT INTO `h_permit` (`id`, `parent_id`, `permit_name`, `keyword`, `description`, `create_date`) VALUES (16, 14, '设备列表', 'device:list', '设备列表', '2024-09-18 20:41:31');
INSERT INTO `h_permit` (`id`, `parent_id`, `permit_name`, `keyword`, `description`, `create_date`) VALUES (17, 14, '设备分组列表', 'device:groupList', '设备分组列表', '2024-09-18 20:42:10');
INSERT INTO `h_permit` (`id`, `parent_id`, `permit_name`, `keyword`, `description`, `create_date`) VALUES (18, 14, '设备分组添加', 'device:groupAdd', '设备分组添加', '2024-09-18 20:45:10');
INSERT INTO `h_permit` (`id`, `parent_id`, `permit_name`, `keyword`, `description`, `create_date`) VALUES (19, 14, '设备分组修改', 'device:groupUpdate', '设备分组修改', '2024-09-18 20:46:07');
INSERT INTO `h_permit` (`id`, `parent_id`, `permit_name`, `keyword`, `description`, `create_date`) VALUES (20, 14, '设备分组删除', 'device:groupDelete', '设备分组删除', '2024-09-18 20:46:41');
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
