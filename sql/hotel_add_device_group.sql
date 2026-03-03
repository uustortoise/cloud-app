DROP TABLE IF EXISTS `h_device_group`;
CREATE TABLE `h_device_group`
(
    `id`          int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `name`        varchar(128) NOT NULL COMMENT '分组名称',
    `description` varchar(128) DEFAULT NULL COMMENT '分组描述',
    `create_date` datetime     DEFAULT current_timestamp() COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `unique_name` (`name`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=0 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='设备分组表';

DROP TABLE IF EXISTS `h_device`;
CREATE TABLE `h_device`
(
    `id`          int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `device_id`   varchar(32) NOT NULL COMMENT '设备ID',
    `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `unique_deviceId` (`device_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=0 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='设备表';

DROP TABLE IF EXISTS `h_device_group_device`;
CREATE TABLE `h_device_group_device`
(
    `id`          int(11) NOT NULL AUTO_INCREMENT COMMENT '主键',
    `group_id`    int(11) NOT NULL COMMENT '分组ID',
    `device_id`   int(11) NOT NULL COMMENT '设备ID',
    `create_date` datetime DEFAULT current_timestamp() COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE,
    UNIQUE KEY `unique_groupId_deviceId` (`group_id`,`device_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=0 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='设备分组设备表';