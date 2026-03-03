/*
Navicat MariaDB Data Transfer

Source Server         : localhost_3306
Source Server Version : 100605
Source Host           : localhost:3306
Source Database       : hotel_u_manager

Target Server Type    : MariaDB
Target Server Version : 100605
File Encoding         : 65001

Date: 2023-08-18 11:26:08
*/

SET FOREIGN_KEY_CHECKS=0;

-- ----------------------------
-- Table structure for h_permit
-- ----------------------------
DROP TABLE IF EXISTS `h_permit`;
CREATE TABLE `h_permit` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `parent_id` int(11) DEFAULT NULL,
  `permit_name` varchar(32) DEFAULT NULL COMMENT '权限名',
  `keyword` varchar(64) NOT NULL COMMENT '角色关键字',
  `description` varchar(128) DEFAULT NULL COMMENT '角色描述',
  `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='角色表';

-- ----------------------------
-- Records of h_permit
-- ----------------------------
INSERT INTO `h_permit` VALUES ('1', null, '权限管理', 'permit:manager', '权限管理页面', '2023-10-01 10:00:00');
INSERT INTO `h_permit` VALUES ('2', '1', '页面权限', 'permit:page', '页面权限管理', '2023-10-01 10:00:00');
INSERT INTO `h_permit` VALUES ('3', '1', '角色权限', 'permit:role', '角色权限管理', '2023-10-01 10:00:00');
INSERT INTO `h_permit` VALUES ('4', '3', '角色添加', 'role:addInfo', '角色添加', '2023-07-25 06:58:29');
INSERT INTO `h_permit` VALUES ('5', '3', '角色修改', 'role:updateInfo', '角色编辑', '2023-07-25 06:58:55');
INSERT INTO `h_permit` VALUES ('6', '3', '角色删除', 'role:delete', '角色删除', '2023-07-25 07:00:00');
INSERT INTO `h_permit` VALUES ('7', '3', '角色列表', 'role:list', '角色列表', '2023-07-25 07:01:00');
INSERT INTO `h_permit` VALUES ('8', null, '用户管理', 'user:manager', '用户管理', '2023-07-28 02:37:21');
INSERT INTO `h_permit` VALUES ('9', '8', '用户列表', 'user:list', '用户列表', '2023-07-28 02:37:55');
INSERT INTO `h_permit` VALUES ('10', '8', '用户添加', 'user:add', '用户添加', '2023-07-28 02:38:19');
INSERT INTO `h_permit` VALUES ('11', '8', '用户修改', 'user:update', '用户修改', '2023-07-28 02:38:49');
INSERT INTO `h_permit` VALUES ('12', '8', '角色分配', 'user:updateRole', '用户角色分配', '2023-07-28 02:40:08');
INSERT INTO `h_permit` VALUES ('13', '8', '酒店分配', 'user:updateHotel', '用户酒店分配', '2023-08-09 07:07:11');

-- ----------------------------
-- Table structure for h_role
-- ----------------------------
DROP TABLE IF EXISTS `h_role`;
CREATE TABLE `h_role` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_name` varchar(32) DEFAULT NULL COMMENT '角色名',
  `keyword` varchar(64) DEFAULT NULL COMMENT '角色关键字',
  `description` varchar(128) DEFAULT NULL COMMENT '角色描述',
  `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='角色表';

-- ----------------------------
-- Records of h_role
-- ----------------------------
INSERT INTO `h_role` VALUES ('1', '系统管理员', 'sys', '拥有最高权限', '2023-07-19 10:00:00');
INSERT INTO `h_role` VALUES ('2', '管理员', 'admin', '需授予特定权限', '2023-07-19 10:00:00');
INSERT INTO `h_role` VALUES ('3', '普通用户', 'user', '需授予特定权限', '2023-07-19 10:00:00');

-- ----------------------------
-- Table structure for h_role_permit
-- ----------------------------
DROP TABLE IF EXISTS `h_role_permit`;
CREATE TABLE `h_role_permit` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `role_id` int(11) NOT NULL COMMENT 'role表主键',
  `permit_id` int(11) NOT NULL COMMENT 'permit表主键',
  `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `unique_takerId_roleId` (`permit_id`,`role_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=14 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='后台管理员角色关系表';

-- ----------------------------
-- Records of h_role_permit
-- ----------------------------
INSERT INTO `h_role_permit` VALUES ('1', '2', '1', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('2', '2', '2', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('3', '2', '3', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('4', '2', '4', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('5', '2', '5', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('6', '2', '6', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('7', '2', '7', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('8', '2', '8', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('9', '2', '9', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('10', '2', '10', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('11', '2', '11', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('12', '2', '12', '2023-08-18 03:21:31');
INSERT INTO `h_role_permit` VALUES ('13', '2', '13', '2023-08-18 03:21:31');

-- ----------------------------
-- Table structure for h_user
-- ----------------------------
DROP TABLE IF EXISTS `h_user`;
CREATE TABLE `h_user` (
  `id` int(11) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `username` varchar(60) DEFAULT NULL COMMENT '用户登录名(唯一)',
  `password` varchar(200) DEFAULT NULL COMMENT '密码',
  `nick_name` varchar(20) DEFAULT NULL COMMENT '昵称',
  `gender` varchar(2) DEFAULT NULL COMMENT '性别',
  `state` tinyint(1) DEFAULT 1 COMMENT '账号状态 1:正常 0:封停 -1:删除',
  `UHID` varchar(255) DEFAULT NULL COMMENT 'UHID',
  `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_date` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `username` (`username`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='用户表';

-- ----------------------------
-- Records of h_user
-- ----------------------------
INSERT INTO `h_user` VALUES ('1', 'admin_sys', '$2a$11$qDVyNQPHlrcVc4bNHGtPMuo68WOBSUsitoFUu6te7wEs69LCzPI8.', '系统管理员', null, '1', null, '2023-07-19 10:00:00', '2023-08-18 03:09:47');
INSERT INTO `h_user` VALUES ('2', 'admin', '$2a$11$gsye4vovO2RYgMjHz27OIOb0ddK0TNP7hFhmJR5U8qb6UFURhER6W', '管理员', null, '1', null, '2023-07-20 17:07:48', '2023-08-18 03:23:07');

-- ----------------------------
-- Table structure for h_user_hotel
-- ----------------------------
DROP TABLE IF EXISTS `h_user_hotel`;
CREATE TABLE `h_user_hotel` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int(11) NOT NULL,
  `hotel_id` varchar(128) NOT NULL,
  `hotel_name` varchar(128) DEFAULT NULL COMMENT '权限名',
  `hotel_info` mediumtext DEFAULT NULL COMMENT '描述',
  `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_date` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `unique_userId_hotelId` (`user_id`,`hotel_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='用户酒店表';

-- ----------------------------
-- Records of h_user_hotel
-- ----------------------------

-- ----------------------------
-- Table structure for h_user_info
-- ----------------------------
DROP TABLE IF EXISTS `h_user_info`;
CREATE TABLE `h_user_info` (
  `id` int(11) unsigned NOT NULL AUTO_INCREMENT COMMENT '主键id',
  `user_id` int(11) unsigned NOT NULL COMMENT '用户id',
  `device_type` tinyint(1) NOT NULL DEFAULT 0 COMMENT '登录设备类型 0:未知 1:安卓 2:IOS',
  `device_token` varchar(256) DEFAULT '' COMMENT '登录设备号',
  `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  `update_date` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp() COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `unique_userId_devicetype` (`user_id`,`device_type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='用户信息表';

-- ----------------------------
-- Records of h_user_info
-- ----------------------------

-- ----------------------------
-- Table structure for h_user_role
-- ----------------------------
DROP TABLE IF EXISTS `h_user_role`;
CREATE TABLE `h_user_role` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` int(11) NOT NULL COMMENT 'user表主键',
  `role_id` int(11) NOT NULL COMMENT 'role表主键',
  `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `unique_takerId_roleId` (`user_id`,`role_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='后台管理员角色关系表';

-- ----------------------------
-- Records of h_user_role
-- ----------------------------
INSERT INTO `h_user_role` VALUES ('1', '1', '1', '2023-07-19 14:41:37');
INSERT INTO `h_user_role` VALUES ('2', '2', '2', '2023-08-18 03:21:53');
SET FOREIGN_KEY_CHECKS=1;
