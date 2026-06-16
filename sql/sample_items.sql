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

 Date: 24/07/2024 16:57:17
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for sample_items
-- ----------------------------
DROP TABLE IF EXISTS `sample_items`;
CREATE TABLE `sample_items`  (
  `sampleNo` bigint(0) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `projectNo` bigint(0) NULL DEFAULT NULL COMMENT '项目No',
  `experimentNo` bigint(0) NULL DEFAULT NULL COMMENT '实验No',
  `old_sample_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '原始样本名称',
  `order_num` int(0) NULL DEFAULT NULL COMMENT '序号',
  `sample_name` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '样本简称',
  `sample_fullname` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '样本全称',
  `sample_group` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '样本分组',
  `sample_genus` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '样本种属',
  `sample_type` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '样本类型',
  `sample_num` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '样本量',
  `filename` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '对应文件',
  `remark` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '备注',
  `fileLocation` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '文件存放位置',
  `MD5_code` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '原MD5码',
  `V_MD5_code` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '校验MD5码',
  `sequencingNo` bigint(0) NULL DEFAULT NULL COMMENT '测序No',
  `i7INDEXNO` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'i7 INDEX NO',
  `i7INDEXSequences` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'i7 INDEX Sequences',
  `i5INDEXNO` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'i5 INDEX NO',
  `i5INDEXSequences` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT 'i5 INDEX Sequences',
  `experimentType` varchar(255) CHARACTER SET utf8 COLLATE utf8_general_ci NULL DEFAULT NULL COMMENT '实验类型',
  PRIMARY KEY (`sampleNo`) USING BTREE,
  INDEX `dete_info_id`(`experimentNo`) USING BTREE,
  INDEX `projectNo`(`projectNo`) USING BTREE,
  INDEX `sequencingNo`(`sequencingNo`) USING BTREE,
  CONSTRAINT `sample_items_ibfk_1` FOREIGN KEY (`projectNo`) REFERENCES `project_items` (`projectNo`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `sample_items_ibfk_2` FOREIGN KEY (`experimentNo`) REFERENCES `experiment_items` (`experimentNo`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `sample_items_ibfk_3` FOREIGN KEY (`sequencingNo`) REFERENCES `sequencing_items` (`sequencingNo`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 411 CHARACTER SET = utf8 COLLATE = utf8_general_ci ROW_FORMAT = Dynamic;

SET FOREIGN_KEY_CHECKS = 1;
