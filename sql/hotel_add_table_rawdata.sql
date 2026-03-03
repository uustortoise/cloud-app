DROP TABLE IF EXISTS `h_nxt_rawdata`;
CREATE TABLE `h_nxt_rawdata`
(
    `device_id` varchar(32)    NOT NULL COMMENT '设备ID',
    `value`     decimal(32, 5) NOT NULL COMMENT '数值',
    `type`      int(11) NOT NULL COMMENT '类型',
    `time`      datetime DEFAULT current_timestamp() COMMENT '创建时间',
    KEY         `column_all_deviceId` (`device_id`,`time`,`type`,`value`),
    KEY         `column_all_time` (`time`,`type`,`value`,`device_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb3 COLLATE=utf8mb3_general_ci ROW_FORMAT=COMPACT COMMENT='NXT原始数据表';

DROP TABLE IF EXISTS `h_nxt_rawdata_message`;
CREATE TABLE `h_nxt_rawdata_message`
(
    `id`   BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    `data` BLOB     DEFAULT NULL COMMENT '内容',
    `time` datetime DEFAULT current_timestamp() COMMENT '创建时间',
    PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb3 ROW_FORMAT=COMPACT COMMENT='NXT原始数据消息表';