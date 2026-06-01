ALTER TABLE `attendance_config`
    ADD COLUMN `sign_mode` varchar(20) NULL DEFAULT 'TIME' COMMENT '签到模式：TIME/LOCATION' AFTER `work_end_time`,
    ADD COLUMN `location_name` varchar(100) NULL DEFAULT NULL COMMENT '签到点名称' AFTER `sign_mode`,
    ADD COLUMN `location_address` varchar(255) NULL DEFAULT NULL COMMENT '签到点地址' AFTER `location_name`,
    ADD COLUMN `longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到点经度' AFTER `location_address`,
    ADD COLUMN `latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到点纬度' AFTER `longitude`,
    ADD COLUMN `allowed_radius` int NULL DEFAULT 100 COMMENT '允许签到半径(米)' AFTER `latitude`,
    ADD COLUMN `map_provider` varchar(20) NULL DEFAULT 'AMAP' COMMENT '地图供应商' AFTER `allowed_radius`;

ALTER TABLE `attendance`
    ADD COLUMN `check_in_longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到经度' AFTER `check_in_time`,
    ADD COLUMN `check_in_latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到纬度' AFTER `check_in_longitude`,
    ADD COLUMN `check_in_address` varchar(255) NULL DEFAULT NULL COMMENT '签到地址' AFTER `check_in_latitude`,
    ADD COLUMN `check_in_distance` int NULL DEFAULT NULL COMMENT '签到距离(米)' AFTER `check_in_address`,
    ADD COLUMN `check_in_result` varchar(50) NULL DEFAULT NULL COMMENT '签到判定结果' AFTER `check_in_distance`,
    ADD COLUMN `check_out_longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签退经度' AFTER `check_out_time`,
    ADD COLUMN `check_out_latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签退纬度' AFTER `check_out_longitude`,
    ADD COLUMN `check_out_address` varchar(255) NULL DEFAULT NULL COMMENT '签退地址' AFTER `check_out_latitude`,
    ADD COLUMN `check_out_distance` int NULL DEFAULT NULL COMMENT '签退距离(米)' AFTER `check_out_address`,
    ADD COLUMN `check_out_result` varchar(50) NULL DEFAULT NULL COMMENT '签退判定结果' AFTER `check_out_distance`;

UPDATE `attendance_config`
SET `sign_mode` = 'TIME',
    `allowed_radius` = 100,
    `map_provider` = 'AMAP'
WHERE `sign_mode` IS NULL;
