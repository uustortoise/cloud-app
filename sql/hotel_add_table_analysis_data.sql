SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS `h_group_analysis_data`;
CREATE TABLE `h_group_analysis_data` (
                                         `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '分析数据ID',
                                         `group_id` int(11) NOT NULL COMMENT '分组ID',
                                         `last_location_id` varchar(32) DEFAULT NULL COMMENT '最后位置信息的ID',
                                         `last_location_name` varchar(128) DEFAULT NULL COMMENT '最后位置的名称',
                                         `final_event` varchar(128) DEFAULT NULL COMMENT '事件名称',
                                         `data` text DEFAULT NULL COMMENT '计算中间数据',
                                         `time` datetime NOT NULL COMMENT 'timeKey',
                                         `update_time` datetime DEFAULT current_timestamp() ON UPDATE current_timestamp(),
                                         PRIMARY KEY (`id` DESC),
                                         KEY `column_groupId_time` (`group_id`,`time`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=637737 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

SET FOREIGN_KEY_CHECKS = 1;
