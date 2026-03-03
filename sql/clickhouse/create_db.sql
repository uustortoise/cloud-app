-- 创建数据库
CREATE DATABASE IF NOT EXISTS h_rawdata;

SET allow_experimental_projection_optimization = 1;

DROP TABLE IF EXISTS h_rawdata.h_nxt_rawdata;

CREATE TABLE h_rawdata.h_nxt_rawdata
(
    `device_id` String,
    `value` Float32(5),
    `type` Int32,
    `time` DateTime,
    PROJECTION prj_time_type_deviceId
    (
        SELECT *
        ORDER BY (`time`,`type`,`device_id`)
    ),
    PROJECTION prj_deviceId_time_type
    (
        SELECT *
        ORDER BY (`device_id`,`time`,`type`)
    )
)
ENGINE = MergeTree()
PARTITION BY toYYYYMM(`time`)
ORDER BY (`device_id`, `type`, `time`);

-- 修改表的 TTL，event_date超过一定时间的数据自动删除
ALTER table `system`.query_log MODIFY TTL event_date + toIntervalDay(7);
ALTER table `system`.metric_log MODIFY TTL event_date + toIntervalDay(7);
ALTER table `system`.part_log MODIFY TTL event_date + toIntervalDay(7);
ALTER table `system`.trace_log MODIFY TTL event_date + toIntervalDay(7);
ALTER table `system`.error_log MODIFY TTL event_date + toIntervalDay(7);
ALTER table `system`.asynchronous_metric_log MODIFY TTL event_date + toIntervalDay(7);
ALTER table `system`.text_log MODIFY TTL event_date + toIntervalDay(7);
ALTER table `system`.processors_profile_log MODIFY TTL event_date + toIntervalDay(7);
