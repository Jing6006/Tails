/*
 Navicat Premium Dump SQL

 Source Server         : 本机
 Source Server Type    : MySQL
 Source Server Version : 80042 (8.0.42)
 Source Host           : localhost:3306
 Source Schema         : tails

 Target Server Type    : MySQL
 Target Server Version : 80042 (8.0.42)
 File Encoding         : 65001

 Date: 09/05/2026 15:52:30
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for attendance
-- ----------------------------
DROP TABLE IF EXISTS `attendance`;
CREATE TABLE `attendance`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `student_id` int UNSIGNED NOT NULL COMMENT '学生 ID',
  `student_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学生姓名',
  `clazz_name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '班级名称',
  `attendance_date` date NOT NULL COMMENT '考勤日期',
  `check_in_time` datetime NULL DEFAULT NULL COMMENT '签到时间',
  `check_in_longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到经度',
  `check_in_latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到纬度',
  `check_in_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '签到地址',
  `check_in_distance` int NULL DEFAULT NULL COMMENT '签到距离(米)',
  `check_in_result` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '签到判定结果',
  `check_out_time` datetime NULL DEFAULT NULL COMMENT '签退时间',
  `check_out_longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签退经度',
  `check_out_latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签退纬度',
  `check_out_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '签退地址',
  `check_out_distance` int NULL DEFAULT NULL COMMENT '签退距离(米)',
  `check_out_result` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '签退判定结果',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_student_date`(`student_id` ASC, `attendance_date` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '考勤记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of attendance
-- ----------------------------
INSERT INTO `attendance` VALUES (1, 28, 'student', NULL, '2026-03-14', '2026-03-14 19:47:30', NULL, NULL, NULL, NULL, NULL, '2026-03-14 20:26:25', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (2, 28, 'student', NULL, '2026-03-16', '2026-03-16 20:54:47', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (3, 28, 'student', NULL, '2026-03-17', '2026-03-17 19:18:14', NULL, NULL, NULL, NULL, NULL, '2026-03-17 20:22:44', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (4, 28, 'student', NULL, '2026-03-18', '2026-03-18 10:23:57', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (5, 28, '测试', NULL, '2026-03-20', '2026-03-20 15:45:57', NULL, NULL, NULL, NULL, NULL, '2026-03-20 19:24:32', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (6, 28, '测试', NULL, '2026-03-23', '2026-03-23 08:56:07', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (7, 28, '测试', NULL, '2026-03-25', '2026-03-25 17:47:30', NULL, NULL, NULL, NULL, NULL, '2026-03-25 19:29:36', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (8, 1, '段誉', NULL, '2026-03-25', '2026-03-25 19:35:19', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (9, 28, '测试', NULL, '2026-03-26', '2026-03-26 10:17:43', NULL, NULL, NULL, NULL, NULL, '2026-03-26 21:07:31', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (10, 28, '测试', NULL, '2026-04-05', '2026-04-05 02:16:04', NULL, NULL, NULL, NULL, NULL, '2026-04-05 12:02:37', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (11, 3, '未知学员', NULL, '2026-04-05', '2026-04-05 15:47:56', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (12, 28, '测试', NULL, '2026-04-08', '2026-04-08 17:09:38', NULL, NULL, NULL, NULL, NULL, '2026-04-08 18:41:22', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (13, 28, '测试', NULL, '2026-04-09', '2026-04-09 20:59:21', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (14, 28, '测试', NULL, '2026-04-10', '2026-04-10 21:03:21', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (15, 28, '测试', NULL, '2026-04-11', '2026-04-11 09:33:29', NULL, NULL, NULL, NULL, NULL, '2026-04-11 10:18:30', NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (16, 28, '测试', NULL, '2026-05-01', '2026-05-01 20:08:48', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL);
INSERT INTO `attendance` VALUES (17, 28, '测试', NULL, '2026-05-09', '2026-05-09 15:15:44', NULL, NULL, NULL, NULL, NULL, '2026-05-09 15:40:32', NULL, NULL, NULL, NULL, NULL);

-- ----------------------------
-- Table structure for attendance_config
-- ----------------------------
DROP TABLE IF EXISTS `attendance_config`;
CREATE TABLE `attendance_config`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `work_start_time` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '上班时间，如 09:00',
  `work_end_time` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '下班时间，如 18:00',
  `sign_mode` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'TIME' COMMENT '签到模式：TIME/LOCATION',
  `location_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '签到点名称',
  `location_address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '签到点地址',
  `longitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到点经度',
  `latitude` decimal(10, 6) NULL DEFAULT NULL COMMENT '签到点纬度',
  `allowed_radius` int NULL DEFAULT 100 COMMENT '允许签到半径(米)',
  `map_provider` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'AMAP' COMMENT '地图供应商',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '考勤配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of attendance_config
-- ----------------------------
INSERT INTO `attendance_config` VALUES (1, '09:00', '18:00', 'TIME', NULL, NULL, NULL, NULL, 100, 'AMAP');

-- ----------------------------
-- Table structure for clazz
-- ----------------------------
DROP TABLE IF EXISTS `clazz`;
CREATE TABLE `clazz`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `room` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `begin_date` date NULL DEFAULT NULL,
  `end_date` date NULL DEFAULT NULL,
  `master_id` int UNSIGNED NULL DEFAULT NULL,
  `subject` tinyint UNSIGNED NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  UNIQUE INDEX `clazz_pk`(`id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 18 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of clazz
-- ----------------------------
INSERT INTO `clazz` VALUES (2, '大数据3班', '210', '2024-07-10', '2024-01-26', 87, 3, '2024-06-01 17:45:12', '2025-12-29 18:10:28');
INSERT INTO `clazz` VALUES (3, '软件工程2423', '108', '2024-06-15', '2024-12-25', 6, 1, '2024-06-01 17:45:40', '2025-12-28 17:30:12');
INSERT INTO `clazz` VALUES (5, '软件工程2422', '209', '2024-08-01', '2024-02-15', 94, 3, '2024-06-01 17:51:21', '2026-04-08 18:57:03');
INSERT INTO `clazz` VALUES (6, '软件工程2421', '325', '2024-11-20', '2031-05-02', 94, 1, '2024-11-15 11:35:46', '2026-04-08 18:57:06');
INSERT INTO `clazz` VALUES (15, '大数据1班', '301', '2025-12-04', '2028-12-01', 82, 6, NULL, '2025-12-29 19:16:00');
INSERT INTO `clazz` VALUES (16, '测试11', '111', '2026-03-18', '2033-03-19', 90, 1, NULL, '2026-03-18 10:43:42');
INSERT INTO `clazz` VALUES (17, '测试一班', '2000', '2026-04-01', '2028-04-15', 92, 1, NULL, '2026-04-06 17:44:26');

-- ----------------------------
-- Table structure for dept
-- ----------------------------
DROP TABLE IF EXISTS `dept`;
CREATE TABLE `dept`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 48 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of dept
-- ----------------------------
INSERT INTO `dept` VALUES (1, '学工部', '2023-09-25 09:47:40', '2024-07-25 09:47:40');
INSERT INTO `dept` VALUES (2, '教育部', '2023-09-25 09:47:40', '2024-07-25 09:47:40');
INSERT INTO `dept` VALUES (3, '咨询部', '2023-09-25 09:47:40', '2024-07-30 21:26:24');
INSERT INTO `dept` VALUES (6, '行政部', '2023-11-30 20:56:37', '2024-07-30 20:56:37');
INSERT INTO `dept` VALUES (9, '教研部', '2025-10-09 09:41:02', '2025-10-09 09:41:02');
INSERT INTO `dept` VALUES (11, '教研部', '2025-07-18 20:54:18', '2025-07-26 09:35:43');
INSERT INTO `dept` VALUES (46, '学生部', '2025-10-09 10:02:35', '2025-10-09 13:36:37');

-- ----------------------------
-- Table structure for emp
-- ----------------------------
DROP TABLE IF EXISTS `emp`;
CREATE TABLE `emp`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `gender` tinyint UNSIGNED NULL DEFAULT NULL,
  `phone` char(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `job` tinyint UNSIGNED NULL DEFAULT NULL,
  `salary` int UNSIGNED NULL DEFAULT NULL,
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `entry_date` date NULL DEFAULT NULL,
  `dept_id` int UNSIGNED NULL DEFAULT NULL,
  `clazz_id` int UNSIGNED NULL DEFAULT NULL COMMENT '负责班级ID',
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `role_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT '普通员工' COMMENT '角色类型：超级管理员、普通员工',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `emp_dept_id_fk`(`dept_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 96 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of emp
-- ----------------------------
INSERT INTO `emp` VALUES (3, 'lujunyi1', '123456', '卢俊义', 1, '13309090003', 2, 8900, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/59a471b2-f3a9-46b4-9833-2781cac55c27.jpg', '2008-05-01', 2, NULL, '2023-10-20 16:35:33', '2026-03-26 17:03:16', '超级管理员');
INSERT INTO `emp` VALUES (4, 'wuyong', '123456', '吴用', 1, '13309090004', 2, 9200, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2007-01-01', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:41', '普通员工');
INSERT INTO `emp` VALUES (5, 'gongsunsheng', '123456', '公孙胜', 1, '13309090005', 2, 9500, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2012-12-05', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:43', '普通员工');
INSERT INTO `emp` VALUES (6, 'huosanniang', '123456', '扈三娘', 2, '13309090006', 3, 6500, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2013-09-05', 1, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:45', '普通员工');
INSERT INTO `emp` VALUES (7, 'chaijin', '123456', '柴进', 1, '13309090007', 1, 4700, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2005-08-01', 1, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:47', '普通员工');
INSERT INTO `emp` VALUES (8, 'likui', '123456', '李逵', 1, '13309090008', 1, 4800, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2014-11-09', 1, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:49', '普通员工');
INSERT INTO `emp` VALUES (9, 'wusong', '123456', '武松', 1, '13309090009', 1, 4900, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2011-03-11', 1, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:51', '普通员工');
INSERT INTO `emp` VALUES (10, 'linchong', '123456', '林冲', 1, '13309090010', 1, 5000, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2013-09-05', 1, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:53', '普通员工');
INSERT INTO `emp` VALUES (11, 'huyanzhuo', '123456', '呼延灼', 1, '13309090011', 2, 9700, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2007-02-01', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:55', '普通员工');
INSERT INTO `emp` VALUES (12, 'xiaoliguang', '123456', '小李广', 1, '13309090012', 2, 10000, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2008-08-18', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:57', '普通员工');
INSERT INTO `emp` VALUES (13, 'yangzhi', '123456', '杨志', 1, '13309090013', 1, 5300, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2012-11-01', 1, NULL, '2023-10-20 16:35:33', '2023-10-20 16:35:59', '普通员工');
INSERT INTO `emp` VALUES (14, 'shijin', '123456', '史进', 1, '13309090014', 2, 10600, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2002-08-01', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:36:01', '普通员工');
INSERT INTO `emp` VALUES (15, 'sunerniang', '123456', '孙二娘', 2, '13309090015', 2, 10900, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2011-05-01', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:36:03', '普通员工');
INSERT INTO `emp` VALUES (16, 'luzhishen', '123456', '鲁智深', 1, '13309090016', 2, 9600, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2010-01-01', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:36:05', '普通员工');
INSERT INTO `emp` VALUES (17, 'liying', '12345678', '李应', 1, '13309090017', 1, 5800, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2015-03-21', 1, NULL, '2023-10-20 16:35:33', '2023-10-20 16:36:07', '普通员工');
INSERT INTO `emp` VALUES (18, 'shiqian', '123456', '时迁', 1, '13309090018', 2, 10200, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2015-01-01', 2, NULL, '2023-10-20 16:35:33', '2023-10-20 16:36:09', '普通员工');
INSERT INTO `emp` VALUES (23, 'ruanji', '123456', '阮籍', 1, '13309090023', 5, 5800, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2012-01-01', 3, NULL, '2023-10-20 16:35:33', '2023-10-20 16:36:19', '普通员工');
INSERT INTO `emp` VALUES (24, 'tongwei', '123456', '童威', 1, '13309090024', 5, 5000, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2006-01-01', 3, NULL, '2023-10-20 16:35:33', '2023-10-20 16:36:21', '普通员工');
INSERT INTO `emp` VALUES (26, 'yanshun', '123456', '燕顺', 1, '13309090026', 5, 5400, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2011-01-01', 3, NULL, '2023-10-20 16:35:33', '2023-11-08 22:12:46', '普通员工');
INSERT INTO `emp` VALUES (27, 'lijun', '123456', '李俊', 1, '13309090027', 2, 6600, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2025/12/23ca482a-1243-457c-9753-9866b0aaba8c.jpg', '2004-01-01', 2, NULL, '2023-10-20 16:35:33', '2025-12-28 17:20:12', '普通员工');
INSERT INTO `emp` VALUES (28, 'lizhong', '123456', '李忠', 1, '17656666770', 1, 5000, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2025/12/28be2f16-ed93-4f64-9ce0-340797f10b0f.jpg', '2007-01-10', 3, NULL, '2023-10-20 16:35:33', '2025-12-29 20:48:58', '普通员工');
INSERT INTO `emp` VALUES (36, 'linghuchong', '123456', '令狐冲', 1, '18809091212', 2, 6800, 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2023-10-19', 2, NULL, '2023-10-20 20:44:54', '2023-11-09 09:41:04', '普通员工');
INSERT INTO `emp` VALUES (51, 'zhangsan', '123456', '张三', 2, '17656666771', 1, NULL, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2025/07/230923be-2086-4bb7-8466-b960456c5a33.jpg', '2025-07-07', 11, NULL, '2025-07-27 13:16:29', '2025-07-27 21:04:01', '普通员工');
INSERT INTO `emp` VALUES (81, 'ikun', NULL, '蔡徐坤', 1, '11111111117', 1, 111, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2025/10/5749fa61-49de-411c-9406-ffd6c60a5f07.jpg', '2025-10-07', 46, NULL, '2025-10-12 17:08:57', '2025-10-12 17:08:57', '普通员工');
INSERT INTO `emp` VALUES (82, 'wangbian', NULL, '王扁', 1, '12345666666', 2, 12222, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2025/10/152b6cf9-ce31-40b1-b6fb-9674089e3bae.jpg', '2025-10-24', 9, NULL, '2025-10-12 17:13:26', '2025-10-13 09:30:02', '普通员工');
INSERT INTO `emp` VALUES (83, 'mashunfa', NULL, '鸡哥', 1, '12345666666', 1, 1111, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2025/10/1021ae6b-d7aa-4486-98ec-52c535bbc9c8.jpg', '2025-10-07', 6, NULL, '2025-10-12 17:17:15', '2025-10-12 17:17:15', '普通员工');
INSERT INTO `emp` VALUES (85, '撒颖', NULL, '苗鑫', 87, '13722222222', 1, 14, 'https://loremflickr.com/400/400?lock=617594681136540', '2025-08-25', 9, NULL, '2025-10-16 16:36:47', '2025-12-28 16:21:23', '普通员工');
INSERT INTO `emp` VALUES (87, '小猫2', NULL, '万俟茗泽', 1, '12222222222', 2, NULL, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2025/12/d6c6a6cc-9850-4dc2-bac1-a87892437aa8.png', '2026-03-02', 46, NULL, '2025-10-16 19:44:35', '2025-12-28 17:20:02', '普通员工');
INSERT INTO `emp` VALUES (92, 'lijing', '123456', '李璟', 1, '17656666771', 6, NULL, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/04/21a10d31-9357-4abf-bc49-478db1c3f0fc.jpg', '2026-04-04', 6, NULL, '2026-03-25 20:40:26', '2026-04-05 20:17:37', '普通员工');
INSERT INTO `emp` VALUES (94, 'yuangong', '123456', '员工', 1, '18888888111', 1, 11111, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/d34ab2ce-8fd3-464e-8c8e-ee991aebed0e.jpg', '2026-03-26', 46, NULL, '2026-03-26 08:31:32', '2026-04-08 18:56:54', NULL);
INSERT INTO `emp` VALUES (95, 'teacher', '123456', '教师测试号', 2, '17655555551', 1, 11, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/05/b4c6863c-f281-4793-8f86-6f78ff5686a6.png', '2026-05-01', 9, NULL, '2026-05-09 15:14:20', '2026-05-09 15:14:20', NULL);

-- ----------------------------
-- Table structure for emp_expr
-- ----------------------------
DROP TABLE IF EXISTS `emp_expr`;
CREATE TABLE `emp_expr`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `emp_id` int UNSIGNED NULL DEFAULT NULL,
  `begin` date NULL DEFAULT NULL,
  `end` date NULL DEFAULT NULL,
  `company` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `job` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 14 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of emp_expr
-- ----------------------------
INSERT INTO `emp_expr` VALUES (1, 81, '2025-10-02', '2025-11-05', '偶像练习生', '练习生');
INSERT INTO `emp_expr` VALUES (3, 83, '2025-10-02', '2025-10-29', '河南工程学院', '学生');
INSERT INTO `emp_expr` VALUES (7, 82, '2025-10-02', '2025-11-07', 'tf', '练习生');
INSERT INTO `emp_expr` VALUES (8, NULL, NULL, NULL, '', '');
INSERT INTO `emp_expr` VALUES (9, 82, '2025-10-02', '2025-11-07', 'tf', '练习生');
INSERT INTO `emp_expr` VALUES (10, 82, NULL, NULL, '', '');
INSERT INTO `emp_expr` VALUES (11, 85, '2014-04-11', '1980-09-01', 'qui', 'nisi commodo amet');
INSERT INTO `emp_expr` VALUES (12, 85, '1948-06-30', '1982-07-17', 'ea velit', 'enim ullamco u');
INSERT INTO `emp_expr` VALUES (13, 85, '1952-07-01', '1991-12-28', 'dolore quis', 'laboris Lorem ull');

-- ----------------------------
-- Table structure for forum_category
-- ----------------------------
DROP TABLE IF EXISTS `forum_category`;
CREATE TABLE `forum_category`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `display_order` int UNSIGNED NULL DEFAULT 0 COMMENT '显示顺序',
  `create_time` datetime NULL DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '论坛分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_category
-- ----------------------------
INSERT INTO `forum_category` VALUES (1, '学习交流', 1, '2026-03-14 19:44:06');
INSERT INTO `forum_category` VALUES (2, '生活娱乐', 2, '2026-03-14 19:44:06');
INSERT INTO `forum_category` VALUES (3, '失物招领', 3, '2026-03-14 19:44:06');
INSERT INTO `forum_category` VALUES (4, '其他', 4, '2026-03-14 19:44:06');

-- ----------------------------
-- Table structure for forum_comment
-- ----------------------------
DROP TABLE IF EXISTS `forum_comment`;
CREATE TABLE `forum_comment`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `post_id` int UNSIGNED NOT NULL COMMENT '帖子 ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论内容',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '评论图片',
  `student_id` int UNSIGNED NOT NULL COMMENT '评论学生 ID',
  `student_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '评论学生姓名',
  `create_time` datetime NOT NULL COMMENT '评论时间',
  `status` int NULL DEFAULT 1 COMMENT '1-正常，0-删除',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post`(`post_id` ASC) USING BTREE,
  INDEX `idx_student`(`student_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '论坛评论表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_comment
-- ----------------------------
INSERT INTO `forum_comment` VALUES (7, 5, '测试评论发图片', 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/b53b7869-149f-46b4-ba70-e977357aba95.jpg', 28, '测试', '2026-03-26 16:54:30', 1, '2026-03-26 16:54:30');
INSERT INTO `forum_comment` VALUES (9, 6, '顶', 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/c548bcf3-7fd4-48ee-aca6-14eea1a07d90.jpg', 28, '测试', '2026-03-26 17:01:30', 1, '2026-03-26 17:01:30');
INSERT INTO `forum_comment` VALUES (11, 6, '你好', '', 28, '测试', '2026-04-05 12:24:03', 1, '2026-04-05 12:24:03');
INSERT INTO `forum_comment` VALUES (12, 5, '试试', 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/04/1a02a326-5a3e-4e95-9379-796cf6393521.png', 28, '测试', '2026-04-08 18:37:34', 1, '2026-04-08 18:37:34');
INSERT INTO `forum_comment` VALUES (13, 8, '111', '', 28, '测试', '2026-04-11 10:35:55', 1, '2026-04-11 10:35:55');
INSERT INTO `forum_comment` VALUES (15, 6, '666666666', '', 28, '测试', '2026-04-11 14:45:08', 1, '2026-04-11 14:45:08');

-- ----------------------------
-- Table structure for forum_like
-- ----------------------------
DROP TABLE IF EXISTS `forum_like`;
CREATE TABLE `forum_like`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `student_id` int UNSIGNED NOT NULL COMMENT '学生 ID',
  `post_id` int UNSIGNED NOT NULL COMMENT '帖子 ID',
  `create_time` datetime NOT NULL COMMENT '点赞时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_student_post`(`student_id` ASC, `post_id` ASC) USING BTREE,
  INDEX `idx_post`(`post_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '论坛点赞记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_like
-- ----------------------------
INSERT INTO `forum_like` VALUES (1, 28, 1, '2026-03-16 20:54:57');
INSERT INTO `forum_like` VALUES (8, 28, 5, '2026-04-05 03:25:05');
INSERT INTO `forum_like` VALUES (13, 28, 4, '2026-04-08 17:48:52');
INSERT INTO `forum_like` VALUES (19, 28, 8, '2026-04-11 10:35:52');
INSERT INTO `forum_like` VALUES (20, 3, 6, '2026-04-11 14:42:22');

-- ----------------------------
-- Table structure for forum_post
-- ----------------------------
DROP TABLE IF EXISTS `forum_post`;
CREATE TABLE `forum_post`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `student_id` int NOT NULL,
  `student_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `category_id` int NULL DEFAULT NULL,
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `view_count` int NULL DEFAULT 0,
  `comment_count` int NULL DEFAULT 0,
  `like_count` int NULL DEFAULT 0,
  `status` int NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `is_top` tinyint NULL DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
  `is_essence` tinyint NULL DEFAULT 0 COMMENT '是否精华 0否 1是',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_post
-- ----------------------------
INSERT INTO `forum_post` VALUES (1, '11', '11', 28, '测试', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/c42b9ff3-e2af-464c-a5ec-0b7d636ec901.jpeg', 21, 0, 0, 1, '2026-03-25 18:10:26', '2026-04-11 14:45:47', 0, 0);
INSERT INTO `forum_post` VALUES (2, '11', '11', 28, '测试', 1, '', 6, 0, 0, 1, '2026-03-25 18:22:45', '2026-04-11 14:45:33', 0, 1);
INSERT INTO `forum_post` VALUES (4, '发帖测试', '测试一下', 28, '测试', 2, '', 7, 0, 1, 1, '2026-03-26 16:52:59', '2026-04-11 14:45:50', 0, 0);
INSERT INTO `forum_post` VALUES (5, '测试图片发送', '1111111111111111111111111', 28, '测试', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/fba51b2a-235a-4c75-b97b-500f919ece85.jpg', 11, 2, 1, 1, '2026-03-26 16:53:55', '2026-04-08 18:37:37', 0, 0);
INSERT INTO `forum_post` VALUES (6, '论坛版规，所有同学务必遵守', '论坛的发展离不开大家的支持，论坛的成功需要大家的努力。如今为了论坛更好的发展，管理团队决定这次大修改版规，使得论坛更好的发展！\n违规贴的标准:\n\n    1、明令禁止类：\n\n    黃色、宗教、种族、歧视、反动，颠覆国家以及其它任何违背法律法规的帖子。\n\n    一切政治话题。\n\n    社会敏感度较高的话题。\n\n    禁止发布无效的软件，禁止发布带有病毒的软件。', 28, '测试', 4, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/26f140a6-c108-4ab7-9a05-58f2dcf3ef82.webp', 43, 3, 1, 1, '2026-03-26 16:59:08', '2026-05-09 15:38:51', 1, 1);
INSERT INTO `forum_post` VALUES (8, '测试发帖', '测试111', 28, '测试', 2, 'https://java-kay.oss-cn-beijing.aliyuncs.com/2026/04/7528a27a-a4ba-4717-b94f-b9be191c0ef8.png', 11, 1, 1, 1, '2026-04-05 20:27:20', '2026-04-11 14:31:43', 0, 0);
INSERT INTO `forum_post` VALUES (9, '1', '111', 28, '测试', 2, '', 1, 0, 0, 1, '2026-04-11 14:45:17', '2026-05-09 15:16:31', 0, 0);

-- ----------------------------
-- Table structure for forum_student_permission
-- ----------------------------
DROP TABLE IF EXISTS `forum_student_permission`;
CREATE TABLE `forum_student_permission`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` bigint NOT NULL COMMENT '学生ID',
  `is_banned` tinyint NULL DEFAULT 0 COMMENT '是否封号 0正常 1封号',
  `can_post` tinyint NULL DEFAULT 1 COMMENT '是否允许发帖',
  `can_comment` tinyint NULL DEFAULT 1 COMMENT '是否允许评论',
  `can_view` tinyint NULL DEFAULT 1 COMMENT '是否允许查看',
  `ban_reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '封号原因',
  `ban_end_time` datetime NULL DEFAULT NULL COMMENT '封号结束时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_student`(`student_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_student_permission
-- ----------------------------

-- ----------------------------
-- Table structure for forum_user_permission
-- ----------------------------
DROP TABLE IF EXISTS `forum_user_permission`;
CREATE TABLE `forum_user_permission`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `user_id` int NOT NULL,
  `user_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `can_post` tinyint NULL DEFAULT 1,
  `can_comment` tinyint NULL DEFAULT 1,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `user_id`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of forum_user_permission
-- ----------------------------
INSERT INTO `forum_user_permission` VALUES (1, 28, 'student', 1, 1, '2026-03-25 19:29:45', '2026-03-25 19:29:53');
INSERT INTO `forum_user_permission` VALUES (2, 1, 'student', 0, 0, '2026-03-25 19:32:38', '2026-03-25 19:45:02');
INSERT INTO `forum_user_permission` VALUES (3, 22, 'student', 0, 0, '2026-03-26 17:04:26', '2026-03-26 17:04:26');

-- ----------------------------
-- Table structure for leave_apply
-- ----------------------------
DROP TABLE IF EXISTS `leave_apply`;
CREATE TABLE `leave_apply`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `student_id` int UNSIGNED NOT NULL COMMENT '学生 ID',
  `student_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '学生姓名',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '请假事由',
  `status` tinyint UNSIGNED NULL DEFAULT 0 COMMENT '审核状态 (0:待审核 1:已通过 2:已拒绝)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_student`(`student_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '请假申请表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of leave_apply
-- ----------------------------
INSERT INTO `leave_apply` VALUES (1, 28, 'student', '2026-03-03 00:00:00', '2026-03-14 00:00:00', '11', 0, '2026-03-14 19:49:26');
INSERT INTO `leave_apply` VALUES (2, 28, 'student', '2026-03-18 00:00:00', '2026-03-13 00:00:00', '111', 2, '2026-03-18 08:50:59');
INSERT INTO `leave_apply` VALUES (3, 28, 'student', '2026-03-18 00:00:00', '2026-03-19 00:00:00', '111', 1, '2026-03-18 08:51:30');
INSERT INTO `leave_apply` VALUES (4, 28, 'student', '2026-03-18 00:00:00', '2026-03-19 00:00:00', '1', 1, '2026-03-18 09:11:52');
INSERT INTO `leave_apply` VALUES (5, 28, 'student', '2026-03-18 00:00:00', '2026-03-20 00:00:00', '测试', 1, '2026-03-18 10:24:10');
INSERT INTO `leave_apply` VALUES (6, 28, 'student', '2026-03-19 00:00:00', '2026-03-28 00:00:00', '测试一下', 1, '2026-03-18 10:24:41');
INSERT INTO `leave_apply` VALUES (7, 28, 'student', '2026-03-01 00:00:00', '2026-03-28 00:00:00', '测试', 2, '2026-03-18 10:33:23');
INSERT INTO `leave_apply` VALUES (8, 28, 'student', '2026-03-04 00:00:00', '2026-03-21 00:00:00', '999', 1, '2026-03-20 15:47:04');
INSERT INTO `leave_apply` VALUES (9, 28, '测试', '2026-04-05 09:00:00', '2026-04-05 18:00:00', '1', 0, '2026-04-05 01:56:48');
INSERT INTO `leave_apply` VALUES (10, 3, '李璟', '2026-04-05 09:00:00', '2026-04-05 18:00:00', '1', 2, '2026-04-05 15:48:06');
INSERT INTO `leave_apply` VALUES (11, 28, '测试', '2026-04-08 09:00:00', '2026-04-08 18:00:00', '有事', 0, '2026-04-08 18:43:10');
INSERT INTO `leave_apply` VALUES (12, 28, '测试', '2026-05-09 09:00:00', '2026-05-09 18:00:00', '家中有事', 0, '2026-05-09 15:38:23');

-- ----------------------------
-- Table structure for missing_tables
-- ----------------------------
DROP TABLE IF EXISTS `missing_tables`;
CREATE TABLE `missing_tables`  (
  `C1` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of missing_tables
-- ----------------------------
INSERT INTO `missing_tables` VALUES ('-- 创建考勤记录表');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS attendance (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_id INT UNSIGNED NOT NULL COMMENT \'学生 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_name VARCHAR(10) COMMENT \'学生姓名\',');
INSERT INTO `missing_tables` VALUES ('    clazz_name VARCHAR(30) COMMENT \'班级名称\',');
INSERT INTO `missing_tables` VALUES ('    attendance_date DATE NOT NULL COMMENT \'考勤日期\',');
INSERT INTO `missing_tables` VALUES ('    check_in_time DATETIME COMMENT \'签到时间\',');
INSERT INTO `missing_tables` VALUES ('    check_out_time DATETIME COMMENT \'签退时间\',');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_student_date (student_id, attendance_date)');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'考勤记录表\';');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 创建考勤配置表');
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS attendance_config (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    work_start_time VARCHAR(10) COMMENT \'上班时间，如 09:00\',');
INSERT INTO `missing_tables` VALUES ('    work_end_time VARCHAR(10) COMMENT \'下班时间，如 18:00\'');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'考勤配置表\';');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 初始化考勤配置默认值');
INSERT INTO `missing_tables` VALUES ('INSERT INTO attendance_config (work_start_time, work_end_time) VALUES (\'09:00\', \'18:00\');');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 创建论坛分类表');
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS forum_category (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    name VARCHAR(50) NOT NULL COMMENT \'分类名称\',');
INSERT INTO `missing_tables` VALUES ('    display_order INT UNSIGNED DEFAULT 0 COMMENT \'显示顺序\',');
INSERT INTO `missing_tables` VALUES ('    create_time DATETIME COMMENT \'创建时间\'');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'论坛分类表\';');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 初始化论坛分类数据');
INSERT INTO `missing_tables` VALUES ('INSERT INTO forum_category (name, display_order, create_time) VALUES ');
INSERT INTO `missing_tables` VALUES ('(\'学习交流\', 1, NOW()),');
INSERT INTO `missing_tables` VALUES ('(\'生活娱乐\', 2, NOW()),');
INSERT INTO `missing_tables` VALUES ('(\'失物招领\', 3, NOW()),');
INSERT INTO `missing_tables` VALUES ('(\'其他\', 4, NOW());');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 创建论坛帖子表');
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS forum_post (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    title VARCHAR(100) NOT NULL COMMENT \'标题\',');
INSERT INTO `missing_tables` VALUES ('    content TEXT NOT NULL COMMENT \'内容\',');
INSERT INTO `missing_tables` VALUES ('    images VARCHAR(1000) COMMENT \'图片列表（多张图片逗号分隔）\',');
INSERT INTO `missing_tables` VALUES ('    category_id INT UNSIGNED COMMENT \'分类 ID\',');
INSERT INTO `missing_tables` VALUES ('    category_name VARCHAR(50) COMMENT \'分类名称\',');
INSERT INTO `missing_tables` VALUES ('    student_id INT UNSIGNED NOT NULL COMMENT \'发帖学生 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_name VARCHAR(10) NOT NULL COMMENT \'发帖学生姓名\',');
INSERT INTO `missing_tables` VALUES ('    view_count INT UNSIGNED DEFAULT 0 COMMENT \'浏览量\',');
INSERT INTO `missing_tables` VALUES ('    like_count INT UNSIGNED DEFAULT 0 COMMENT \'点赞数\',');
INSERT INTO `missing_tables` VALUES ('    comment_count INT UNSIGNED DEFAULT 0 COMMENT \'评论数\',');
INSERT INTO `missing_tables` VALUES ('    is_top TINYINT UNSIGNED DEFAULT 0 COMMENT \'是否置顶 (0:否 1:是)\',');
INSERT INTO `missing_tables` VALUES ('    status TINYINT UNSIGNED DEFAULT 1 COMMENT \'状态 (0:下架 1:已发布)\',');
INSERT INTO `missing_tables` VALUES ('    create_time DATETIME NOT NULL COMMENT \'发布时间\',');
INSERT INTO `missing_tables` VALUES ('    update_time DATETIME COMMENT \'更新时间\',');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_category (category_id),');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_student (student_id),');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_status (status)');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'论坛帖子表\';');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 创建论坛评论表');
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS forum_comment (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    post_id INT UNSIGNED NOT NULL COMMENT \'帖子 ID\',');
INSERT INTO `missing_tables` VALUES ('    content TEXT NOT NULL COMMENT \'评论内容\',');
INSERT INTO `missing_tables` VALUES ('    image VARCHAR(255) COMMENT \'评论图片\',');
INSERT INTO `missing_tables` VALUES ('    student_id INT UNSIGNED NOT NULL COMMENT \'评论学生 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_name VARCHAR(10) NOT NULL COMMENT \'评论学生姓名\',');
INSERT INTO `missing_tables` VALUES ('    create_time DATETIME NOT NULL COMMENT \'评论时间\',');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_post (post_id),');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_student (student_id)');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'论坛评论表\';');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 创建论坛点赞记录表');
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS forum_like (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_id INT UNSIGNED NOT NULL COMMENT \'学生 ID\',');
INSERT INTO `missing_tables` VALUES ('    post_id INT UNSIGNED NOT NULL COMMENT \'帖子 ID\',');
INSERT INTO `missing_tables` VALUES ('    create_time DATETIME NOT NULL COMMENT \'点赞时间\',');
INSERT INTO `missing_tables` VALUES ('    UNIQUE KEY uk_student_post (student_id, post_id),');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_post (post_id)');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'论坛点赞记录表\';');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 创建绩效扣分记录表');
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS student_performance_log (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_id INT UNSIGNED NOT NULL COMMENT \'学生 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_name VARCHAR(10) NOT NULL COMMENT \'学生姓名\',');
INSERT INTO `missing_tables` VALUES ('    score INT NOT NULL COMMENT \'扣分值\',');
INSERT INTO `missing_tables` VALUES ('    reason VARCHAR(500) NOT NULL COMMENT \'扣分原因\',');
INSERT INTO `missing_tables` VALUES ('    create_time DATETIME NOT NULL COMMENT \'创建时间\',');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_student (student_id)');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'学生绩效扣分记录表\';');
INSERT INTO `missing_tables` VALUES (NULL);
INSERT INTO `missing_tables` VALUES ('-- 创建请假申请表');
INSERT INTO `missing_tables` VALUES ('CREATE TABLE IF NOT EXISTS leave_apply (');
INSERT INTO `missing_tables` VALUES ('    id INT UNSIGNED AUTO_INCREMENT PRIMARY KEY COMMENT \'主键 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_id INT UNSIGNED NOT NULL COMMENT \'学生 ID\',');
INSERT INTO `missing_tables` VALUES ('    student_name VARCHAR(10) NOT NULL COMMENT \'学生姓名\',');
INSERT INTO `missing_tables` VALUES ('    start_time DATETIME NOT NULL COMMENT \'开始时间\',');
INSERT INTO `missing_tables` VALUES ('    end_time DATETIME NOT NULL COMMENT \'结束时间\',');
INSERT INTO `missing_tables` VALUES ('    reason VARCHAR(500) NOT NULL COMMENT \'请假事由\',');
INSERT INTO `missing_tables` VALUES ('    status TINYINT UNSIGNED DEFAULT 0 COMMENT \'审核状态 (0:待审核 1:已通过 2:已拒绝)\',');
INSERT INTO `missing_tables` VALUES ('    create_time DATETIME NOT NULL COMMENT \'申请时间\',');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_student (student_id),');
INSERT INTO `missing_tables` VALUES ('    INDEX idx_status (status)');
INSERT INTO `missing_tables` VALUES (') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT=\'请假申请表\';');

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `title` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '内容',
  `create_user_id` int NULL DEFAULT NULL COMMENT '发布人ID',
  `create_user_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '发布人姓名',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态 (0:草稿, 1:已发布)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '系统公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, '系统维护通知', '系统将于今晚24:00进行维护升级，请提前保存数据。', 1, '管理员', '2026-01-03 16:43:32', 1);
INSERT INTO `notice` VALUES (2, '欢迎新同学', '热烈欢迎2026届新同学加入！', 1, '管理员', '2026-01-03 16:43:32', 1);
INSERT INTO `notice` VALUES (3, '放假通知', '劳动节放假安排如下...', 1, '管理员', '2026-01-03 16:43:32', 1);
INSERT INTO `notice` VALUES (6, '清明节放假通知', '1', 90, 'lijing', '2026-03-20 17:19:15', 1);

-- ----------------------------
-- Table structure for operate_log
-- ----------------------------
DROP TABLE IF EXISTS `operate_log`;
CREATE TABLE `operate_log`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `operate_emp_id` int UNSIGNED NOT NULL COMMENT '操作人ID',
  `operate_time` datetime NOT NULL COMMENT '操作时间',
  `class_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作的类名',
  `method_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '操作的方法名',
  `method_params` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '方法参数',
  `return_value` varchar(2000) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '返回值',
  `cost_time` bigint UNSIGNED NOT NULL COMMENT '方法执行耗时，单位：ms',
  `operate_emp_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '操作人姓名',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 175 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '操作日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of operate_log
-- ----------------------------
INSERT INTO `operate_log` VALUES (139, 89, '2025-12-29 20:48:58', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=28, username=lizhong, password=123456, name=李忠, gender=1, phone=17656666770, job=1, salary=5000, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2025/12/28be2f16-ed93-4f64-9ce0-340797f10b0f.jpg, entryDate=2007-01-10, deptId=3, createTime=2023-10-20T16:35:33, updateTime=2025-07-27T22:02:11, deptName=null, exprList=[])]', '{\"code\":1,\"msg\":\"success\"}', 17, 'lijing');
INSERT INTO `operate_log` VALUES (140, 10, '2025-12-30 16:40:07', 'org.lj.tails.controller.EmpController', 'save', '[Emp(id=null, username=lijing, password=null, name=李璟, gender=1, phone=18888888888, job=4, salary=100000000, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2025/12/3342c73c-08a4-4b65-9789-f675450ebbd4.jpg, entryDate=2026-12-01, deptId=6, createTime=null, updateTime=null, deptName=null, exprList=[])]', '{\"code\":1,\"msg\":\"success\"}', 24, 'linchong');
INSERT INTO `operate_log` VALUES (141, 90, '2026-03-16 20:44:41', 'org.lj.tails.controller.NoticeController', 'add', '[Notice(id=null, title=测试, content=1111, createUserId=null, createUserName=null, createTime=null, status=1)]', '{\"code\":1,\"msg\":\"success\"}', 17, 'lijing');
INSERT INTO `operate_log` VALUES (142, 90, '2026-03-17 20:16:12', 'org.lj.tails.controller.NoticeController', 'add', '[Notice(id=null, title=111, content=111, createUserId=null, createUserName=null, createTime=null, status=1)]', '{\"code\":1,\"msg\":\"success\"}', 20, 'lijing');
INSERT INTO `operate_log` VALUES (143, 90, '2026-03-17 20:46:14', 'org.lj.tails.controller.StudentController', 'delete', '[[25]]', '{\"code\":1,\"msg\":\"success\"}', 10, 'lijing');
INSERT INTO `operate_log` VALUES (144, 90, '2026-03-18 10:43:42', 'org.lj.tails.controller.ClassController', 'classInson', '[Clazz(id=null, name=测试11, room=111, beginDate=2026-03-18, endDate=2033-03-19, masterId=90, subject=1, createTime=null, updateTime=null, masterName=null, status=null)]', '{\"code\":1,\"msg\":\"success\"}', 17, 'lijing');
INSERT INTO `operate_log` VALUES (145, 90, '2026-03-20 17:13:49', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=22, name=测试11, no=1836711111, gender=1, phone=13111111110, idCard=411111111111111111, isCollege=1, address=111, degree=1, graduationDate=2025-12-03, clazzId=5, violationCount=2, violationScore=0, createTime=2025-12-27T18:20:27, updateTime=2025-12-28T16:54:42, page=1, pageSize=10, clazzName=软件工程2422, username=lijing, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 76, 'lijing');
INSERT INTO `operate_log` VALUES (146, 90, '2026-03-20 17:14:04', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=student, no=202452213503, gender=null, phone=null, idCard=null, isCollege=null, address=null, degree=null, graduationDate=null, clazzId=null, violationCount=null, violationScore=null, createTime=null, updateTime=null, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":0,\"msg\":\"\r\n### Error updating database.  Cause: com.mysql.cj.jdbc.exceptions.MysqlDataTruncation: Data truncation: Data too long for column \'no\' at row 1\r\n### The error may exist in org/lj/tails/mapper/StudentMapper.xml\r\n### The error may involve defaultParameterMap\r\n### The error occurred while setting parameters\r\n### SQL: UPDATE student          SET name = ?,             no = ?,                                                                                                             ...', 121, 'lijing');
INSERT INTO `operate_log` VALUES (147, 90, '2026-03-20 17:14:10', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=student, no=202452213503, gender=null, phone=null, idCard=null, isCollege=null, address=null, degree=null, graduationDate=null, clazzId=null, violationCount=null, violationScore=null, createTime=null, updateTime=null, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":0,\"msg\":\"\r\n### Error updating database.  Cause: com.mysql.cj.jdbc.exceptions.MysqlDataTruncation: Data truncation: Data too long for column \'no\' at row 1\r\n### The error may exist in org/lj/tails/mapper/StudentMapper.xml\r\n### The error may involve defaultParameterMap\r\n### The error occurred while setting parameters\r\n### SQL: UPDATE student          SET name = ?,             no = ?,                                                                                                             ...', 10, 'lijing');
INSERT INTO `operate_log` VALUES (148, 90, '2026-03-20 17:15:01', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=student, no=202452213503, gender=1, phone=null, idCard=111111111111111111, isCollege=1, address=null, degree=2, graduationDate=2026-03-20, clazzId=null, violationCount=null, violationScore=null, createTime=null, updateTime=null, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":0,\"msg\":\"\r\n### Error updating database.  Cause: com.mysql.cj.jdbc.exceptions.MysqlDataTruncation: Data truncation: Data too long for column \'no\' at row 1\r\n### The error may exist in org/lj/tails/mapper/StudentMapper.xml\r\n### The error may involve defaultParameterMap\r\n### The error occurred while setting parameters\r\n### SQL: UPDATE student          SET name = ?,             no = ?,             gender = ?,                          degree = ?,                                                ...', 10, 'lijing');
INSERT INTO `operate_log` VALUES (149, 90, '2026-03-20 17:15:32', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=18, name=郑成, no=2024001101, gender=1, phone=13309092345, idCard=110110110110110110, isCollege=0, address=北京市昌平区回龙观街道88号, degree=5, graduationDate=2021-07-01, clazzId=3, violationCount=2, violationScore=12, createTime=2024-11-15T16:26:18, updateTime=2025-12-27T18:19:41, page=1, pageSize=10, clazzName=软件工程2423, username=lijing, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 9, 'lijing');
INSERT INTO `operate_log` VALUES (150, 90, '2026-03-20 17:15:45', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=student, no=0, gender=null, phone=null, idCard=null, isCollege=null, address=null, degree=null, graduationDate=null, clazzId=null, violationCount=null, violationScore=null, createTime=null, updateTime=null, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 8, 'lijing');
INSERT INTO `operate_log` VALUES (151, 90, '2026-03-20 17:15:53', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=student, no=0, gender=1, phone=null, idCard=null, isCollege=null, address=null, degree=null, graduationDate=null, clazzId=null, violationCount=null, violationScore=null, createTime=null, updateTime=2026-03-20T17:15:45, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 9, 'lijing');
INSERT INTO `operate_log` VALUES (152, 90, '2026-03-20 17:19:16', 'org.lj.tails.controller.NoticeController', 'add', '[Notice(id=null, title=清明节放假通知, content=1, createUserId=null, createUserName=null, createTime=null, status=1)]', '{\"code\":1,\"msg\":\"success\"}', 18, 'lijing');
INSERT INTO `operate_log` VALUES (153, 90, '2026-03-23 08:54:45', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=student, no=0, gender=1, phone=null, idCard=null, isCollege=null, address=null, degree=null, graduationDate=null, clazzId=null, violationCount=null, violationScore=null, createTime=null, updateTime=2026-03-20T17:15:53, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 17, 'lijing');
INSERT INTO `operate_log` VALUES (154, 90, '2026-03-23 08:55:30', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=测试, no=342432, gender=1, phone=null, idCard=null, isCollege=null, address=null, degree=null, graduationDate=null, clazzId=null, violationCount=null, violationScore=null, createTime=null, updateTime=2026-03-23T08:54:45, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 13, 'lijing');
INSERT INTO `operate_log` VALUES (155, 90, '2026-03-25 19:35:12', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=1, name=段誉, no=2022000001, gender=1, phone=18800000001, idCard=110120000300200001, isCollege=1, address=北京市昌平区建材城西路1号, degree=1, graduationDate=2021-07-01, clazzId=2, violationCount=0, violationScore=0, createTime=2024-11-14T21:22:19, updateTime=2024-11-15T16:20:59, page=1, pageSize=10, clazzName=大数据3班, username=duanyu, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 15, 'lijing');
INSERT INTO `operate_log` VALUES (156, 3, '2026-03-25 20:38:59', 'org.lj.tails.controller.EmpController', 'delete', '[[90]]', '{\"code\":1,\"msg\":\"success\"}', 10, 'lujunyi');
INSERT INTO `operate_log` VALUES (157, 3, '2026-03-25 20:40:16', 'org.lj.tails.controller.EmpController', 'delete', '[[91]]', '{\"code\":1,\"msg\":\"success\"}', 10, 'lujunyi');
INSERT INTO `operate_log` VALUES (158, 3, '2026-03-26 08:31:32', 'org.lj.tails.controller.EmpController', 'save', '[Emp(id=null, username=yuangong, password=null, name=员工, gender=1, phone=18888888111, job=1, salary=11111, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/d34ab2ce-8fd3-464e-8c8e-ee991aebed0e.jpg, entryDate=2026-03-26, deptId=46, createTime=null, updateTime=null, deptName=null, exprList=[], roleType=null)]', '{\"code\":1,\"msg\":\"success\"}', 12, 'lijing');
INSERT INTO `operate_log` VALUES (159, 3, '2026-03-26 08:38:46', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=94, username=yuangong, password=123456, name=员工, gender=1, phone=18888888111, job=1, salary=11111, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/d34ab2ce-8fd3-464e-8c8e-ee991aebed0e.jpg, entryDate=2026-03-26, deptId=46, createTime=2026-03-26T08:31:32, updateTime=2026-03-26T08:31:32, deptName=null, exprList=[], roleType=null)]', '{\"code\":1,\"msg\":\"success\"}', 13, 'lijing');
INSERT INTO `operate_log` VALUES (160, 3, '2026-03-26 14:09:55', 'org.lj.tails.controller.ClassController', 'updateClass', '[Clazz(id=6, name=软件工程2421, room=325, beginDate=2024-11-20, endDate=2024-05-10, masterId=94, subject=1, createTime=2024-11-15T11:35:46, updateTime=2025-12-29T18:45, masterName=万俟茗泽, status=已结课)]', '{\"code\":1,\"msg\":\"success\"}', 15, 'lijing');
INSERT INTO `operate_log` VALUES (161, 3, '2026-03-26 14:10:03', 'org.lj.tails.controller.ClassController', 'updateClass', '[Clazz(id=6, name=软件工程2421, room=325, beginDate=2024-11-20, endDate=2031-05-02, masterId=94, subject=1, createTime=2024-11-15T11:35:46, updateTime=2026-03-26T14:09:55, masterName=员工, status=已结课)]', '{\"code\":1,\"msg\":\"success\"}', 8, 'lijing');
INSERT INTO `operate_log` VALUES (162, 3, '2026-03-26 17:03:16', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=3, username=lujunyi1, password=123456, name=卢俊义, gender=1, phone=13309090003, job=2, salary=8900, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/59a471b2-f3a9-46b4-9833-2781cac55c27.jpg, entryDate=2008-05-01, deptId=2, clazzId=null, createTime=2023-10-20T16:35:33, updateTime=2026-03-25T20:49:09, deptName=null, clazzName=null, exprList=[], roleType=超级管理员)]', '{\"code\":1,\"msg\":\"success\"}', 9, 'lijing');
INSERT INTO `operate_log` VALUES (163, 3, '2026-03-26 17:03:30', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=92, username=lijing, password=123456, name=李璟, gender=1, phone=17656666771, job=null, salary=null, image=null, entryDate=null, deptId=null, clazzId=null, createTime=2026-03-25T20:40:26, updateTime=2026-03-25T20:40:26, deptName=null, clazzName=null, exprList=[], roleType=普通员工)]', '{\"code\":1,\"msg\":\"success\"}', 7, 'lijing');
INSERT INTO `operate_log` VALUES (164, 3, '2026-04-05 20:17:13', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=92, username=lijing, password=123456, name=李璟, gender=1, phone=17656666771, job=null, salary=null, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/04/21a10d31-9357-4abf-bc49-478db1c3f0fc.jpg, entryDate=null, deptId=null, clazzId=null, createTime=2026-03-25T20:40:26, updateTime=2026-03-26T17:03:30, deptName=null, clazzName=null, exprList=[], roleType=普通员工)]', '{\"code\":1,\"msg\":\"success\"}', 18, 'lijing');
INSERT INTO `operate_log` VALUES (165, 3, '2026-04-05 20:17:23', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=92, username=lijing, password=123456, name=李璟, gender=1, phone=17656666771, job=6, salary=null, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/04/21a10d31-9357-4abf-bc49-478db1c3f0fc.jpg, entryDate=null, deptId=null, clazzId=null, createTime=2026-03-25T20:40:26, updateTime=2026-04-05T20:17:13, deptName=null, clazzName=null, exprList=[], roleType=普通员工)]', '{\"code\":1,\"msg\":\"success\"}', 15, 'lijing');
INSERT INTO `operate_log` VALUES (166, 3, '2026-04-05 20:17:31', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=92, username=lijing, password=123456, name=李璟, gender=1, phone=17656666771, job=6, salary=null, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/04/21a10d31-9357-4abf-bc49-478db1c3f0fc.jpg, entryDate=null, deptId=6, clazzId=null, createTime=2026-03-25T20:40:26, updateTime=2026-04-05T20:17:23, deptName=null, clazzName=null, exprList=[], roleType=普通员工)]', '{\"code\":1,\"msg\":\"success\"}', 8, 'lijing');
INSERT INTO `operate_log` VALUES (167, 3, '2026-04-05 20:17:37', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=92, username=lijing, password=123456, name=李璟, gender=1, phone=17656666771, job=6, salary=null, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/04/21a10d31-9357-4abf-bc49-478db1c3f0fc.jpg, entryDate=2026-04-04, deptId=6, clazzId=null, createTime=2026-03-25T20:40:26, updateTime=2026-04-05T20:17:31, deptName=null, clazzName=null, exprList=[], roleType=普通员工)]', '{\"code\":1,\"msg\":\"success\"}', 8, 'lijing');
INSERT INTO `operate_log` VALUES (168, 3, '2026-04-06 17:44:26', 'org.lj.tails.controller.ClassController', 'classInson', '[Clazz(id=null, name=测试一班, room=2000, beginDate=2026-04-01, endDate=2028-04-15, masterId=92, subject=1, createTime=null, updateTime=null, masterName=null, status=null)]', '{\"code\":1,\"msg\":\"success\"}', 18, 'lijing');
INSERT INTO `operate_log` VALUES (169, 3, '2026-04-06 17:44:46', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=测试, no=342432, gender=1, phone=null, idCard=null, isCollege=null, address=null, degree=1, graduationDate=2029-04-06, clazzId=17, violationCount=null, violationScore=null, createTime=null, updateTime=2026-03-23T08:55:30, page=1, pageSize=10, clazzName=null, username=student, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 16, 'lijing');
INSERT INTO `operate_log` VALUES (170, 3, '2026-04-06 17:44:54', 'org.lj.tails.controller.StudentController', 'update', '[Student(id=28, name=测试, no=342432, gender=1, phone=18888886666, idCard=null, isCollege=null, address=null, degree=1, graduationDate=2029-04-06, clazzId=17, violationCount=null, violationScore=null, createTime=null, updateTime=2026-04-06T17:44:46, page=1, pageSize=10, clazzName=测试一班, username=student, password=123456)]', '{\"code\":1,\"msg\":\"success\"}', 9, 'lijing');
INSERT INTO `operate_log` VALUES (171, 3, '2026-04-08 18:56:54', 'org.lj.tails.controller.EmpController', 'update', '[Emp(id=94, username=yuangong, password=123456, name=员工, gender=1, phone=18888888111, job=1, salary=11111, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/03/d34ab2ce-8fd3-464e-8c8e-ee991aebed0e.jpg, entryDate=2026-03-26, deptId=46, clazzId=null, createTime=2026-03-26T08:31:32, updateTime=2026-03-26T08:38:46, deptName=null, clazzName=null, exprList=[], roleType=null)]', '{\"code\":1,\"msg\":\"success\"}', 17, 'lijing');
INSERT INTO `operate_log` VALUES (172, 3, '2026-04-08 18:57:03', 'org.lj.tails.controller.ClassController', 'updateClass', '[Clazz(id=5, name=软件工程2422, room=209, beginDate=2024-08-01, endDate=2024-02-15, masterId=94, subject=3, createTime=2024-06-01T17:51:21, updateTime=2025-12-28T17:30:07, masterName=柴进, status=已结课)]', '{\"code\":1,\"msg\":\"success\"}', 13, 'lijing');
INSERT INTO `operate_log` VALUES (173, 3, '2026-04-08 18:57:06', 'org.lj.tails.controller.ClassController', 'updateClass', '[Clazz(id=6, name=软件工程2421, room=325, beginDate=2024-11-20, endDate=2031-05-02, masterId=94, subject=1, createTime=2024-11-15T11:35:46, updateTime=2026-03-26T14:10:03, masterName=员工, status=在读中)]', '{\"code\":1,\"msg\":\"success\"}', 16, 'lijing');
INSERT INTO `operate_log` VALUES (174, 3, '2026-05-09 15:14:20', 'org.lj.tails.controller.EmpController', 'save', '[Emp(id=null, username=teacher, password=123456, name=教师测试号, gender=2, phone=17655555551, job=1, salary=11, image=https://java-kay.oss-cn-beijing.aliyuncs.com/2026/05/b4c6863c-f281-4793-8f86-6f78ff5686a6.png, entryDate=2026-05-01, deptId=9, clazzId=null, createTime=null, updateTime=null, deptName=null, clazzName=null, exprList=[], roleType=null)]', '{\"code\":1,\"msg\":\"success\"}', 21, 'lijing');

-- ----------------------------
-- Table structure for performance_log
-- ----------------------------
DROP TABLE IF EXISTS `performance_log`;
CREATE TABLE `performance_log`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `student_id` int NOT NULL COMMENT '学员ID',
  `student_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '学员姓名',
  `score` int NULL DEFAULT NULL COMMENT '分数',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '原因',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_student_id`(`student_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '绩效日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of performance_log
-- ----------------------------
INSERT INTO `performance_log` VALUES (1, 18, '郑成功', 7, '', '2026-03-20 16:11:01');
INSERT INTO `performance_log` VALUES (2, 22, '测试11', 11, '迟到', '2026-03-25 17:59:57');

-- ----------------------------
-- Table structure for permission
-- ----------------------------
DROP TABLE IF EXISTS `permission`;
CREATE TABLE `permission`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限代码',
  `permission_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限名称',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `permission_code`(`permission_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of permission
-- ----------------------------
INSERT INTO `permission` VALUES (1, 'clazz_manage', '班级管理', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (2, 'stu_manage', '学员管理', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (3, 'ai_chat', 'AI助手', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (4, 'notice_view', '查看公告', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (5, 'dept_manage', '部门管理', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (6, 'emp_manage', '员工管理', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (7, 'attendance_manage', '考勤管理', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (8, 'forum_manage', '论坛管理', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (9, 'study_manage', '学习站', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (10, 'log_view', '日志统计', '2026-03-25 20:24:03');
INSERT INTO `permission` VALUES (11, 'report_view', '报表查看', '2026-03-25 20:24:03');

-- ----------------------------
-- Table structure for role_permission
-- ----------------------------
DROP TABLE IF EXISTS `role_permission`;
CREATE TABLE `role_permission`  (
  `id` int NOT NULL AUTO_INCREMENT,
  `role_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '角色类型',
  `permission_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '权限代码',
  `created_at` timestamp NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `unique_role_permission`(`role_type` ASC, `permission_code` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 22 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of role_permission
-- ----------------------------
INSERT INTO `role_permission` VALUES (1, '普通员工', 'clazz_manage', '2026-03-25 20:24:09');
INSERT INTO `role_permission` VALUES (2, '普通员工', 'stu_manage', '2026-03-25 20:24:09');
INSERT INTO `role_permission` VALUES (3, '普通员工', 'ai_chat', '2026-03-25 20:24:09');
INSERT INTO `role_permission` VALUES (4, '普通员工', 'notice_view', '2026-03-25 20:24:09');
INSERT INTO `role_permission` VALUES (5, '超级管理员', 'clazz_manage', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (6, '超级管理员', 'stu_manage', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (7, '超级管理员', 'ai_chat', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (8, '超级管理员', 'notice_view', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (9, '超级管理员', 'dept_manage', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (10, '超级管理员', 'emp_manage', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (11, '超级管理员', 'attendance_manage', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (12, '超级管理员', 'forum_manage', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (13, '超级管理员', 'study_manage', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (14, '超级管理员', 'log_view', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (15, '超级管理员', 'report_view', '2026-03-25 20:24:15');
INSERT INTO `role_permission` VALUES (16, '普通员工', 'attendance_manage', '2026-03-26 08:49:56');
INSERT INTO `role_permission` VALUES (20, '普通员工', 'forum_manage', '2026-03-26 08:50:49');
INSERT INTO `role_permission` VALUES (21, '普通员工', 'study_manage', '2026-03-26 08:50:49');

-- ----------------------------
-- Table structure for student
-- ----------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT,
  `name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `no` char(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `gender` tinyint UNSIGNED NULL DEFAULT NULL,
  `phone` varchar(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `id_card` char(18) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `is_college` tinyint UNSIGNED NULL DEFAULT NULL,
  `address` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `degree` tinyint UNSIGNED NULL DEFAULT NULL,
  `graduation_date` date NULL DEFAULT NULL,
  `clazz_id` int UNSIGNED NULL DEFAULT NULL,
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '用户名',
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '密码',
  `violation_count` tinyint UNSIGNED NULL DEFAULT NULL,
  `violation_score` tinyint UNSIGNED NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 29 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student
-- ----------------------------
INSERT INTO `student` VALUES (1, '段誉', '2022000001', 1, '18800000001', '110120000300200001', 1, '北京市昌平区建材城西路1号', 1, '2021-07-01', 2, 'duanyu', '123456', 0, 0, '2024-11-14 21:22:19', '2026-03-25 19:35:12');
INSERT INTO `student` VALUES (6, '阿紫', '2022000006', 2, '18800000034', '110120000300200006', 1, '北京市昌平区建材城西路6号', 4, '2021-07-01', 2, NULL, NULL, 0, 0, '2024-11-14 21:22:19', '2024-11-14 21:22:19');
INSERT INTO `student` VALUES (7, '游坦之', '2022000007', 1, '18800000067', '110120000300200007', 1, '北京市昌平区建材城西路7号', 4, '2022-07-01', 2, NULL, NULL, 0, 0, '2024-11-14 21:22:19', '2024-11-14 21:22:19');
INSERT INTO `student` VALUES (8, '康敏', '2022000008', 2, '18800000077', '110120000300200008', 1, '北京市昌平区建材城西路8号', 5, '2024-07-01', 2, NULL, NULL, 0, 0, '2024-11-14 21:22:19', '2024-11-14 21:22:19');
INSERT INTO `student` VALUES (9, '徐长老', '2022000009', 1, '18800000341', '110120000300200009', 1, '北京市昌平区建材城西路9号', 3, '2024-07-01', 2, NULL, NULL, 0, 0, '2024-11-14 21:22:19', '2024-11-14 21:22:19');
INSERT INTO `student` VALUES (10, '云中鹤', '2022000010', 1, '18800006571', '110120000300200010', 1, '北京市昌平区建材城西路10号', 2, '2020-07-01', 2, NULL, NULL, 0, 0, '2024-11-14 21:22:19', '2024-11-14 21:22:19');
INSERT INTO `student` VALUES (12, '崔百泉', '2022000012', 1, '18800000781', '110120000300200018', 1, '北京市昌平区建材城西路12号', 4, '2022-07-05', 3, NULL, NULL, 6, 4, '2024-11-14 21:22:19', '2024-12-13 14:33:58');
INSERT INTO `student` VALUES (13, '耶律洪基', '2022000013', 1, '18800008901', '110120000300200013', 1, '北京市昌平区建材城西路13号', 4, '2024-07-01', 2, NULL, NULL, 0, 0, '2024-11-14 21:22:19', '2024-11-15 16:21:21');
INSERT INTO `student` VALUES (18, '郑成', '2024001101', 1, '13309092345', '110110110110110110', 0, '北京市昌平区回龙观街道88号', 5, '2021-07-01', 3, 'lijing', '123456', 2, 12, '2024-11-15 16:26:18', '2026-03-20 17:15:32');
INSERT INTO `student` VALUES (22, '测试11', '1836711111', 1, '13111111110', '411111111111111111', 1, '111', 1, '2025-12-03', 5, 'lijing', '123456', 2, 11, '2025-12-27 18:20:27', '2026-03-20 17:13:49');
INSERT INTO `student` VALUES (28, '测试', '342432', 1, '18888886666', NULL, NULL, NULL, 1, '2029-04-06', 17, 'student', '123456', NULL, NULL, NULL, '2026-04-06 17:44:54');

-- ----------------------------
-- Table structure for student_performance_log
-- ----------------------------
DROP TABLE IF EXISTS `student_performance_log`;
CREATE TABLE `student_performance_log`  (
  `id` int UNSIGNED NOT NULL AUTO_INCREMENT COMMENT '主键 ID',
  `student_id` int UNSIGNED NOT NULL COMMENT '学生 ID',
  `student_name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '学生姓名',
  `score` int NOT NULL COMMENT '扣分值',
  `reason` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '扣分原因',
  `create_time` datetime NOT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_student`(`student_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学生绩效扣分记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_performance_log
-- ----------------------------

-- ----------------------------
-- Table structure for student_warning_record
-- ----------------------------
DROP TABLE IF EXISTS `student_warning_record`;
CREATE TABLE `student_warning_record`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `student_id` int NOT NULL,
  `warning_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `warning_month` char(7) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `risk_level` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `warning_title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `warning_reason` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `metric_snapshot` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `handler_id` int NULL DEFAULT NULL,
  `handled_time` datetime NULL DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_student_warning_month`(`student_id` ASC, `warning_type` ASC, `warning_month` ASC) USING BTREE,
  INDEX `idx_warning_student`(`student_id` ASC) USING BTREE,
  INDEX `idx_warning_month`(`warning_month` ASC) USING BTREE,
  INDEX `idx_warning_status`(`status` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 74 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student_warning_record
-- ----------------------------
INSERT INTO `student_warning_record` VALUES (1, 1, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '已处理', 3, '2026-04-03 17:38:17', '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (2, 6, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (3, 7, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (4, 8, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (5, 9, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (6, 10, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (7, 12, '出勤预警', '2026-04', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=4, 活跃分=0', '已处理', 3, '2026-04-02 23:29:03', '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (8, 13, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (9, 18, '出勤预警', '2026-04', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=12, 活跃分=0', '已处理', 3, '2026-04-02 23:28:59', '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (10, 22, '出勤预警', '2026-04', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=11, 活跃分=0', '已处理', 3, '2026-04-02 23:29:11', '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (11, 28, '出勤预警', '2026-04', '中风险', '学员出勤率偏低', '本月出勤率仅25.0%', '出勤率=25.0%, 请假=2, 扣分=0, 活跃分=31', '已处理', 3, '2026-04-02 23:29:12', '2026-04-02 23:28:50', '2026-04-08 19:29:50');
INSERT INTO `student_warning_record` VALUES (35, 1, '出勤预警', '2026-03', '中风险', '学员出勤率偏低', '本月出勤率仅4.5%', '出勤率=4.5%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (36, 6, '出勤预警', '2026-03', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (37, 7, '出勤预警', '2026-03', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (38, 8, '出勤预警', '2026-03', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (39, 9, '出勤预警', '2026-03', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (40, 10, '出勤预警', '2026-03', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (41, 12, '出勤预警', '2026-03', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=4, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (42, 13, '出勤预警', '2026-03', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (43, 18, '出勤预警', '2026-03', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=7, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (44, 22, '出勤预警', '2026-03', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=11, 活跃分=0', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (45, 28, '出勤预警', '2026-03', '高风险', '学员出勤率偏低', '本月出勤率仅36.4%', '出勤率=36.4%, 请假=8, 扣分=0, 活跃分=53', '未处理', NULL, NULL, '2026-04-06 17:41:11', '2026-04-06 17:41:11');
INSERT INTO `student_warning_record` VALUES (56, 1, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (57, 6, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (58, 7, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (59, 8, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (60, 9, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (61, 10, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (62, 12, '出勤预警', '2026-05', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=4, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (63, 13, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (64, 18, '出勤预警', '2026-05', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=12, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (65, 22, '出勤预警', '2026-05', '高风险', '学员出勤率偏低', '本月出勤率仅0.0%', '出勤率=0.0%, 请假=0, 扣分=11, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');
INSERT INTO `student_warning_record` VALUES (66, 28, '出勤预警', '2026-05', '中风险', '学员出勤率偏低', '本月出勤率仅22.2%', '出勤率=22.2%, 请假=1, 扣分=0, 活跃分=0', '未处理', NULL, NULL, '2026-05-09 15:12:31', '2026-05-09 15:42:05');

-- ----------------------------
-- Table structure for super_admin
-- ----------------------------
DROP TABLE IF EXISTS `super_admin`;
CREATE TABLE `super_admin`  (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '主键',
  `username` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `name` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '姓名',
  `phone` char(11) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `image` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '超级管理员表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of super_admin
-- ----------------------------
INSERT INTO `super_admin` VALUES (3, 'lijing', '123456', '李璟', '17656666771', 'https://web-framework.oss-cn-hangzhou.aliyuncs.com/2023/1.jpg', '2023-10-20 16:35:33', '2026-03-25 20:55:53');

-- ----------------------------
-- Table structure for sys_video_category
-- ----------------------------
DROP TABLE IF EXISTS `sys_video_category`;
CREATE TABLE `sys_video_category`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `sort` int NOT NULL DEFAULT 0,
  `status` tinyint NOT NULL DEFAULT 1,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_video_category
-- ----------------------------
INSERT INTO `sys_video_category` VALUES (1, 'Java', 1, 1, '2026-03-20 18:08:04', '2026-03-20 18:08:04');
INSERT INTO `sys_video_category` VALUES (2, 'Python', 2, 1, '2026-03-20 18:08:04', '2026-03-20 18:08:04');
INSERT INTO `sys_video_category` VALUES (3, 'C', 3, 1, '2026-03-20 18:08:04', '2026-03-20 18:08:04');
INSERT INTO `sys_video_category` VALUES (4, '嵌入式', 4, 1, '2026-03-20 18:08:04', '2026-03-20 18:08:04');
INSERT INTO `sys_video_category` VALUES (5, '云计算', 5, 1, '2026-03-20 18:08:04', '2026-03-20 18:08:04');

-- ----------------------------
-- Table structure for sys_video_info
-- ----------------------------
DROP TABLE IF EXISTS `sys_video_info`;
CREATE TABLE `sys_video_info`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `video_title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `category_id` bigint NOT NULL,
  `video_oss_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `cover_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `video_duration` bigint NOT NULL DEFAULT 0,
  `file_size` bigint NOT NULL,
  `upload_user_id` bigint NOT NULL,
  `upload_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `status` tinyint NOT NULL DEFAULT 1,
  `del_flag` tinyint NOT NULL DEFAULT 0,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_video_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_video_upload_user_id`(`upload_user_id` ASC) USING BTREE,
  INDEX `idx_video_status`(`status` ASC) USING BTREE,
  INDEX `idx_video_del_flag`(`del_flag` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_video_info
-- ----------------------------
INSERT INTO `sys_video_info` VALUES (1, '3dd02a016b79d09fbc6de888f7645519', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/20/02c85f08-c90d-4a36-bc9e-1423dc4e30e5.mp4', '', 15, 1511682, 90, '2026-03-20 19:14:43', 1, 1, '2026-03-23 08:50:30');
INSERT INTO `sys_video_info` VALUES (2, 'java入门到进阶', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/20/cd558dc3-9262-4fee-850a-7d6fffe871a6.mp4', '', 15, 1511682, 90, '2026-03-20 19:19:38', 1, 1, '2026-03-25 18:16:09');
INSERT INTO `sys_video_info` VALUES (3, 'pyhton测试', 2, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/25/5197d129-1330-426d-b4c4-8f9a69d63cb7.mp4', 'https://nos.netease.com/ysf/21d04fb9fa2ca46c2e1976c9de68fa78.avif', 12, 2676464, 90, '2026-03-25 18:15:50', 1, 0, '2026-03-25 18:15:50');
INSERT INTO `sys_video_info` VALUES (4, 'Java入门到起飞', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/25/d1d65724-3444-48bd-b79b-c4862738533d.mp4', 'https://nos.netease.com/ysf/c8fe69f21bce08a699229593571e13da.avif', 5, 1191290, 90, '2026-03-25 18:18:05', 1, 0, '2026-03-25 18:18:05');
INSERT INTO `sys_video_info` VALUES (5, 'Java入门到大神', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/26/0848c53c-6a44-4e3c-9901-569873a03f98.mp4', 'https://nos.netease.com/ysf/89e2e01e94fe21b04fb0cc3e76ba7d94.avif', 594, 68936214, 3, '2026-03-26 16:49:45', 1, 0, '2026-03-26 16:49:45');
INSERT INTO `sys_video_info` VALUES (6, 'Java+Ai', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/26/ce5deff4-0ab7-481f-8eba-f72c8415eeba.mp4', 'https://nos.netease.com/ysf/7cfcb5a87a9c6e4bfa6f47622ba6a5bb.avif', 12, 732798, 3, '2026-03-26 16:50:37', 1, 0, '2026-03-26 16:50:36');
INSERT INTO `sys_video_info` VALUES (7, 'Java速成篇', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/26/47a9784e-83ee-40d6-9cc3-5bc31a3dac09.mp4', 'https://nos.netease.com/ysf/3eb8e17a0d0773ae0c6c55db6ea48fdc.avif', 12, 3769436, 3, '2026-03-26 16:51:07', 1, 0, '2026-03-26 16:51:07');
INSERT INTO `sys_video_info` VALUES (8, 'JavaWeb核心精讲', 1, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/26/a46e3012-4b4b-46fc-92a8-86a27bd741bd.mp4', 'https://nos.netease.com/ysf/731ab44c9322d91e3341d30473684a7f.avif', 12, 3769436, 3, '2026-03-26 16:51:37', 1, 0, '2026-03-26 16:51:37');
INSERT INTO `sys_video_info` VALUES (9, 'Python从入门到退坑', 2, 'https://java-kay.oss-cn-beijing.aliyuncs.com/video-station/2026/03/26/a6210f22-83a4-46ed-84b9-a7aa757b9ac3.mp4', 'https://nos.netease.com/ysf/529755c672427294be350d11b0d258ef.avif', 523, 4319336, 3, '2026-03-26 17:06:07', 1, 0, '2026-03-26 17:06:07');

-- ----------------------------
-- Table structure for sys_video_study_progress
-- ----------------------------
DROP TABLE IF EXISTS `sys_video_study_progress`;
CREATE TABLE `sys_video_study_progress`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `video_id` bigint NOT NULL,
  `student_user_id` bigint NOT NULL,
  `last_position_seconds` bigint NOT NULL DEFAULT 0,
  `max_position_seconds` bigint NOT NULL DEFAULT 0,
  `duration_seconds` bigint NOT NULL DEFAULT 0,
  `completed` tinyint NOT NULL DEFAULT 0,
  `completed_at` datetime NULL DEFAULT NULL,
  `last_study_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_video_student`(`video_id` ASC, `student_user_id` ASC) USING BTREE,
  INDEX `idx_progress_student`(`student_user_id` ASC) USING BTREE,
  INDEX `idx_progress_video`(`video_id` ASC) USING BTREE,
  INDEX `idx_progress_last_study_at`(`last_study_at` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 38 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_video_study_progress
-- ----------------------------
INSERT INTO `sys_video_study_progress` VALUES (1, 8, 28, 9, 9, 12, 0, NULL, '2026-05-09 15:16:04', '2026-04-05 12:18:38', '2026-05-09 15:16:03');
INSERT INTO `sys_video_study_progress` VALUES (8, 6, 28, 10, 10, 12, 0, NULL, '2026-04-11 14:48:30', '2026-04-05 20:31:21', '2026-04-11 14:48:29');
INSERT INTO `sys_video_study_progress` VALUES (19, 7, 28, 2, 2, 12, 0, NULL, '2026-04-11 14:47:56', '2026-04-08 18:42:13', '2026-04-11 14:47:55');
INSERT INTO `sys_video_study_progress` VALUES (21, 5, 28, 0, 0, 594, 0, NULL, '2026-04-11 14:07:46', '2026-04-11 14:07:46', '2026-04-11 14:07:46');
INSERT INTO `sys_video_study_progress` VALUES (25, 9, 28, 10, 10, 523, 0, NULL, '2026-04-11 14:31:37', '2026-04-11 14:18:48', '2026-04-11 14:31:37');

SET FOREIGN_KEY_CHECKS = 1;
