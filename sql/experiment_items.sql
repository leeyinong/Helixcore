/*
 Navicat MySQL Data Transfer

 Source Server         : localhost
 Source Server Type    : MySQL
 Source Server Version : 80027
 Source Host           : localhost:3306
 Source Schema         : ry

 Target Server Type    : MySQL
 Target Server Version : 80027
 File Encoding         : 65001

 Date: 24/07/2024 16:50:48
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for experiment_items
-- ----------------------------
DROP TABLE IF EXISTS `experiment_items`;
CREATE TABLE `experiment_items`  (
  `back` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备用',
  `experimentName` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '实验名称',
  `SOP` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'SOP',
  `experimentDate` datetime(0) NULL DEFAULT NULL COMMENT '实验时间',
  `experimentNo` bigint(0) NOT NULL AUTO_INCREMENT COMMENT '实验No',
  `projectNo` bigint(0) NULL DEFAULT NULL COMMENT '项目No',
  `summary` varchar(2000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '实验总结',
  `contributors` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '贡献者',
  `back1` varchar(1000) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备用1',
  PRIMARY KEY (`experimentNo`) USING BTREE,
  INDEX `projectNo`(`projectNo`) USING BTREE,
  CONSTRAINT `experiment_items_ibfk_1` FOREIGN KEY (`projectNo`) REFERENCES `project_items` (`projectNo`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 40 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
