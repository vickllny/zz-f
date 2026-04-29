/*
 Navicat Premium Dump SQL

 Source Server         : 10.211.55.3 mysql
 Source Server Type    : MySQL
 Source Server Version : 80407 (8.4.7)
 Source Host           : 10.211.55.3:53306
 Source Schema         : shop_license_assistant

 Target Server Type    : MySQL
 Target Server Version : 80407 (8.4.7)
 File Encoding         : 65001

 Date: 25/04/2026 11:13:57
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for app_user
-- ----------------------------
DROP TABLE IF EXISTS `app_user`;
CREATE TABLE `app_user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `nickname` varchar(64) DEFAULT NULL COMMENT '昵称',
  `avatar_url` varchar(500) DEFAULT NULL COMMENT '头像',
  `password_hash` varchar(255) DEFAULT NULL COMMENT '密码哈希，验证码登录可为空',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1正常 0禁用',
  `last_login_time` datetime DEFAULT NULL COMMENT '最后登录时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NOT NULL DEFAULT '0' COMMENT '逻辑删除：0否 1是',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_phone` (`phone`),
  KEY `idx_user_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户表';

-- ----------------------------
-- Records of app_user
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for license
-- ----------------------------
DROP TABLE IF EXISTS `license`;
CREATE TABLE `license` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '证照ID',
  `shop_id` bigint NOT NULL COMMENT '店铺ID',
  `user_id` bigint NOT NULL COMMENT '创建用户ID',
  `license_type_id` bigint DEFAULT NULL COMMENT '证照类型ID',
  `license_name` varchar(128) NOT NULL COMMENT '证照名称',
  `license_no` varchar(128) DEFAULT NULL COMMENT '证照编号',
  `holder_name` varchar(128) DEFAULT NULL COMMENT '持有人/公司名称',
  `issuing_authority` varchar(128) DEFAULT NULL COMMENT '发证机关',
  `issue_date` date DEFAULT NULL COMMENT '签发日期',
  `expire_date` date DEFAULT NULL COMMENT '到期日期',
  `status` varchar(32) NOT NULL DEFAULT 'normal' COMMENT '状态：normal正常/expiring即将到期/expired已过期',
  `risk_level` varchar(32) NOT NULL DEFAULT 'low' COMMENT '风险等级：low/medium/high',
  `remark` varchar(1000) DEFAULT NULL COMMENT '备注',
  `reminder_config` json DEFAULT NULL COMMENT '提醒天数配置快照',
  `confirmed` tinyint NOT NULL DEFAULT '0' COMMENT '是否已人工确认识别结果',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_license_shop` (`shop_id`),
  KEY `idx_license_user` (`user_id`),
  KEY `idx_license_type` (`license_type_id`),
  KEY `idx_license_expire_date` (`expire_date`),
  KEY `idx_license_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='证照主表';

-- ----------------------------
-- Records of license
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for license_file
-- ----------------------------
DROP TABLE IF EXISTS `license_file`;
CREATE TABLE `license_file` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `license_id` bigint NOT NULL COMMENT '证照ID',
  `file_resource_id` bigint NOT NULL COMMENT '文件资源ID',
  `file_type` varchar(32) NOT NULL DEFAULT 'image' COMMENT '文件类型：image/pdf/other',
  `file_key` varchar(500) NOT NULL COMMENT 'OSS文件Key',
  `file_hash` varchar(128) DEFAULT NULL COMMENT '文件SHA-256',
  `file_name` varchar(255) DEFAULT NULL COMMENT '原始文件名',
  `file_url` varchar(1000) DEFAULT NULL COMMENT '历史兼容字段，不再作为主读取来源',
  `storage_path` varchar(1000) DEFAULT NULL COMMENT '对象存储路径',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小，字节',
  `mime_type` varchar(128) DEFAULT NULL COMMENT 'MIME类型',
  `is_cover` tinyint NOT NULL DEFAULT '0' COMMENT '是否封面图',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_file_license` (`license_id`),
  KEY `idx_file_resource` (`file_resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='证照文件表';

-- ----------------------------
-- Records of license_file
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for license_ocr_record
-- ----------------------------
DROP TABLE IF EXISTS `license_ocr_record`;
CREATE TABLE `license_ocr_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '识别记录ID',
  `license_id` bigint DEFAULT NULL COMMENT '证照ID，未保存前可为空',
  `file_id` bigint DEFAULT NULL COMMENT '识别文件ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `ocr_provider` varchar(64) DEFAULT NULL COMMENT 'OCR服务商',
  `raw_result` json DEFAULT NULL COMMENT '原始识别结果',
  `parsed_result` json DEFAULT NULL COMMENT '解析后的结构化结果',
  `confidence` decimal(5,4) DEFAULT NULL COMMENT '整体识别置信度',
  `status` varchar(32) NOT NULL DEFAULT 'success' COMMENT '状态：success/failed',
  `error_message` varchar(1000) DEFAULT NULL COMMENT '错误信息',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_ocr_license` (`license_id`),
  KEY `idx_ocr_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='OCR识别记录表';

-- ----------------------------
-- Records of license_ocr_record
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for license_renewal_record
-- ----------------------------
DROP TABLE IF EXISTS `license_renewal_record`;
CREATE TABLE `license_renewal_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '续办记录ID',
  `license_id` bigint NOT NULL COMMENT '证照ID',
  `user_id` bigint NOT NULL COMMENT '操作用户ID',
  `old_expire_date` date DEFAULT NULL COMMENT '原到期日期',
  `new_expire_date` date DEFAULT NULL COMMENT '新到期日期',
  `status` varchar(32) NOT NULL DEFAULT 'processing' COMMENT '状态：processing/completed/cancelled',
  `remark` varchar(1000) DEFAULT NULL COMMENT '备注',
  `started_at` datetime DEFAULT NULL COMMENT '开始办理时间',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_renewal_license` (`license_id`),
  KEY `idx_renewal_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='证照续办记录表';

-- ----------------------------
-- Records of license_renewal_record
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for license_type
-- ----------------------------
DROP TABLE IF EXISTS `license_type`;
CREATE TABLE `license_type` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '证照类型ID',
  `type_code` varchar(64) NOT NULL COMMENT '类型编码',
  `type_name` varchar(128) NOT NULL COMMENT '类型名称',
  `category` varchar(64) DEFAULT NULL COMMENT '分类：营业资质/员工证件/合同/保险/设备',
  `description` varchar(500) DEFAULT NULL COMMENT '说明',
  `sort_no` int NOT NULL DEFAULT '0' COMMENT '排序',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_type_code` (`type_code`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='证照类型表';

-- ----------------------------
-- Records of license_type
-- ----------------------------
BEGIN;
INSERT INTO `license_type` (`id`, `type_code`, `type_name`, `category`, `description`, `sort_no`, `enabled`, `created_at`, `updated_at`) VALUES (1, 'BUSINESS_LICENSE', '营业执照', '营业资质', NULL, 1, 1, '2026-04-17 23:14:19', '2026-04-17 23:14:19');
INSERT INTO `license_type` (`id`, `type_code`, `type_name`, `category`, `description`, `sort_no`, `enabled`, `created_at`, `updated_at`) VALUES (2, 'FOOD_LICENSE', '食品经营许可证', '营业资质', NULL, 2, 1, '2026-04-17 23:14:19', '2026-04-17 23:14:19');
INSERT INTO `license_type` (`id`, `type_code`, `type_name`, `category`, `description`, `sort_no`, `enabled`, `created_at`, `updated_at`) VALUES (3, 'HEALTH_CERT', '员工健康证', '员工证件', NULL, 3, 1, '2026-04-17 23:14:19', '2026-04-17 23:14:19');
INSERT INTO `license_type` (`id`, `type_code`, `type_name`, `category`, `description`, `sort_no`, `enabled`, `created_at`, `updated_at`) VALUES (4, 'LEASE_CONTRACT', '门店租赁合同', '合同', NULL, 4, 1, '2026-04-17 23:14:19', '2026-04-17 23:14:19');
INSERT INTO `license_type` (`id`, `type_code`, `type_name`, `category`, `description`, `sort_no`, `enabled`, `created_at`, `updated_at`) VALUES (5, 'INSURANCE', '保险单', '保险', NULL, 5, 1, '2026-04-17 23:14:19', '2026-04-17 23:14:19');
INSERT INTO `license_type` (`id`, `type_code`, `type_name`, `category`, `description`, `sort_no`, `enabled`, `created_at`, `updated_at`) VALUES (6, 'EQUIPMENT_MAINTENANCE', '设备维保单', '设备', NULL, 6, 1, '2026-04-17 23:14:19', '2026-04-17 23:14:19');
INSERT INTO `license_type` (`id`, `type_code`, `type_name`, `category`, `description`, `sort_no`, `enabled`, `created_at`, `updated_at`) VALUES (7, 'OTHER', '其他', '其他', NULL, 99, 1, '2026-04-17 23:14:19', '2026-04-17 23:14:19');
COMMIT;

-- ----------------------------
-- Table structure for membership_plan
-- ----------------------------
DROP TABLE IF EXISTS `membership_plan`;
CREATE TABLE `membership_plan` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '套餐ID',
  `plan_code` varchar(64) NOT NULL COMMENT '套餐编码',
  `plan_name` varchar(64) NOT NULL COMMENT '套餐名称',
  `price` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '价格',
  `duration_days` int NOT NULL COMMENT '有效天数',
  `max_license_count` int DEFAULT NULL COMMENT '最大证照数量，NULL表示不限',
  `max_shop_count` int DEFAULT NULL COMMENT '最大店铺数量',
  `sms_quota` int NOT NULL DEFAULT '0' COMMENT '短信额度',
  `description` varchar(1000) DEFAULT NULL COMMENT '套餐说明',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_plan_code` (`plan_code`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会员套餐表';

-- ----------------------------
-- Records of membership_plan
-- ----------------------------
BEGIN;
INSERT INTO `membership_plan` (`id`, `plan_code`, `plan_name`, `price`, `duration_days`, `max_license_count`, `max_shop_count`, `sms_quota`, `description`, `enabled`, `created_at`, `updated_at`) VALUES (1, 'FREE', '免费版', 0.00, 36500, 5, 1, 0, '适合个人体验', 1, '2026-04-17 23:15:48', '2026-04-17 23:15:48');
INSERT INTO `membership_plan` (`id`, `plan_code`, `plan_name`, `price`, `duration_days`, `max_license_count`, `max_shop_count`, `sms_quota`, `description`, `enabled`, `created_at`, `updated_at`) VALUES (2, 'PRO_MONTH', '专业版月付', 19.90, 30, NULL, 3, 30, '适合小商户', 1, '2026-04-17 23:15:48', '2026-04-17 23:15:48');
INSERT INTO `membership_plan` (`id`, `plan_code`, `plan_name`, `price`, `duration_days`, `max_license_count`, `max_shop_count`, `sms_quota`, `description`, `enabled`, `created_at`, `updated_at`) VALUES (3, 'PRO_YEAR', '专业版年付', 199.00, 365, NULL, 3, 360, '适合长期使用', 1, '2026-04-17 23:15:48', '2026-04-17 23:15:48');
COMMIT;

-- ----------------------------
-- Table structure for operation_log
-- ----------------------------
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `shop_id` bigint DEFAULT NULL COMMENT '店铺ID',
  `operation_type` varchar(64) NOT NULL COMMENT '操作类型',
  `operation_desc` varchar(500) DEFAULT NULL COMMENT '操作说明',
  `target_type` varchar(64) DEFAULT NULL COMMENT '对象类型：license/shop/user等',
  `target_id` bigint DEFAULT NULL COMMENT '对象ID',
  `ip_address` varchar(64) DEFAULT NULL COMMENT 'IP地址',
  `user_agent` varchar(500) DEFAULT NULL COMMENT '客户端信息',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_log_user` (`user_id`),
  KEY `idx_log_shop` (`shop_id`),
  KEY `idx_log_target` (`target_type`,`target_id`),
  KEY `idx_log_created` (`created_at`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户操作日志表';

-- ----------------------------
-- Records of operation_log
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for payment_order
-- ----------------------------
DROP TABLE IF EXISTS `payment_order`;
CREATE TABLE `payment_order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  `order_no` varchar(64) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `plan_id` bigint DEFAULT NULL COMMENT '会员套餐ID',
  `amount` decimal(10,2) NOT NULL COMMENT '订单金额',
  `pay_channel` varchar(32) DEFAULT NULL COMMENT '支付渠道：wechat/alipay/apple',
  `pay_status` varchar(32) NOT NULL DEFAULT 'pending' COMMENT '支付状态：pending/paid/failed/refunded',
  `transaction_id` varchar(128) DEFAULT NULL COMMENT '第三方交易号',
  `paid_at` datetime DEFAULT NULL COMMENT '支付时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_order_user` (`user_id`),
  KEY `idx_order_status` (`pay_status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付订单表';

-- ----------------------------
-- Records of payment_order
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for reminder_rule
-- ----------------------------
DROP TABLE IF EXISTS `reminder_rule`;
CREATE TABLE `reminder_rule` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '提醒规则ID',
  `license_id` bigint NOT NULL COMMENT '证照ID',
  `remind_days_before` int NOT NULL COMMENT '提前多少天提醒',
  `remind_type` varchar(32) NOT NULL DEFAULT 'app' COMMENT '提醒方式：app/sms/email/wechat',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_license_days_type` (`license_id`,`remind_days_before`,`remind_type`),
  KEY `idx_rule_license` (`license_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='提醒规则表';

-- ----------------------------
-- Records of reminder_rule
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for reminder_task
-- ----------------------------
DROP TABLE IF EXISTS `reminder_task`;
CREATE TABLE `reminder_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '提醒任务ID',
  `license_id` bigint NOT NULL COMMENT '证照ID',
  `shop_id` bigint NOT NULL COMMENT '店铺ID',
  `user_id` bigint NOT NULL COMMENT '接收用户ID',
  `remind_time` datetime NOT NULL COMMENT '计划提醒时间',
  `remind_type` varchar(32) NOT NULL DEFAULT 'app' COMMENT '提醒方式',
  `title` varchar(128) NOT NULL COMMENT '提醒标题',
  `content` varchar(1000) NOT NULL COMMENT '提醒内容',
  `status` varchar(32) NOT NULL DEFAULT 'pending' COMMENT '状态：pending/sent/failed/cancelled',
  `sent_at` datetime DEFAULT NULL COMMENT '发送时间',
  `fail_reason` varchar(1000) DEFAULT NULL COMMENT '失败原因',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_task_user_status` (`user_id`,`status`),
  KEY `idx_task_remind_time` (`remind_time`),
  KEY `idx_task_license` (`license_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='提醒任务表';

-- ----------------------------
-- Records of reminder_task
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for renewal_material
-- ----------------------------
DROP TABLE IF EXISTS `renewal_material`;
CREATE TABLE `renewal_material` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '材料ID',
  `template_id` bigint NOT NULL COMMENT '模板ID',
  `material_name` varchar(128) NOT NULL COMMENT '材料名称',
  `required` tinyint NOT NULL DEFAULT '1' COMMENT '是否必需',
  `description` varchar(500) DEFAULT NULL COMMENT '说明',
  `sort_no` int NOT NULL DEFAULT '0' COMMENT '排序',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_material_template` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='续办材料清单表';

-- ----------------------------
-- Records of renewal_material
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for renewal_template
-- ----------------------------
DROP TABLE IF EXISTS `renewal_template`;
CREATE TABLE `renewal_template` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  `license_type_id` bigint NOT NULL COMMENT '证照类型ID',
  `title` varchar(128) NOT NULL COMMENT '模板标题',
  `description` varchar(1000) DEFAULT NULL COMMENT '说明',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_template_type` (`license_type_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='续办材料模板表';

-- ----------------------------
-- Records of renewal_template
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for shop
-- ----------------------------
DROP TABLE IF EXISTS `shop`;
CREATE TABLE `shop` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '店铺ID',
  `owner_user_id` bigint NOT NULL COMMENT '店铺创建人/拥有者ID',
  `shop_name` varchar(128) NOT NULL COMMENT '店铺名称',
  `business_type` varchar(64) DEFAULT NULL COMMENT '经营类型：餐饮/便利店/民宿等',
  `contact_name` varchar(64) DEFAULT NULL COMMENT '联系人',
  `contact_phone` varchar(20) DEFAULT NULL COMMENT '联系电话',
  `province` varchar(64) DEFAULT NULL COMMENT '省',
  `city` varchar(64) DEFAULT NULL COMMENT '市',
  `district` varchar(64) DEFAULT NULL COMMENT '区',
  `address` varchar(255) DEFAULT NULL COMMENT '详细地址',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1正常 0停用',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  KEY `idx_shop_owner` (`owner_user_id`),
  KEY `idx_shop_name` (`shop_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='店铺表';

-- ----------------------------
-- Records of shop
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for shop_member
-- ----------------------------
DROP TABLE IF EXISTS `shop_member`;
CREATE TABLE `shop_member` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '成员ID',
  `shop_id` bigint NOT NULL COMMENT '店铺ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `role` varchar(32) NOT NULL DEFAULT 'member' COMMENT '角色：owner/admin/member',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态：1正常 0禁用',
  `joined_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` tinyint NOT NULL DEFAULT '0',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_shop_user` (`shop_id`,`user_id`),
  KEY `idx_member_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='店铺成员表';

-- ----------------------------
-- Records of shop_member
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for sms_record
-- ----------------------------
DROP TABLE IF EXISTS `sms_record`;
CREATE TABLE `sms_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '短信记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `scene` varchar(64) NOT NULL COMMENT '场景：login/reminder',
  `content` varchar(1000) DEFAULT NULL COMMENT '短信内容',
  `provider` varchar(64) DEFAULT NULL COMMENT '短信服务商',
  `status` varchar(32) NOT NULL DEFAULT 'pending' COMMENT '状态：pending/sent/failed',
  `provider_msg_id` varchar(128) DEFAULT NULL COMMENT '服务商消息ID',
  `fail_reason` varchar(1000) DEFAULT NULL COMMENT '失败原因',
  `sent_at` datetime DEFAULT NULL COMMENT '发送时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_sms_user` (`user_id`),
  KEY `idx_sms_phone` (`phone`),
  KEY `idx_sms_scene` (`scene`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='短信发送记录表';

-- ----------------------------
-- Records of sms_record
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for system_config
-- ----------------------------
DROP TABLE IF EXISTS `system_config`;
CREATE TABLE `system_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(128) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `description` varchar(500) DEFAULT NULL COMMENT '说明',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='系统配置表';

-- ----------------------------
-- Records of system_config
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for user_device
-- ----------------------------
DROP TABLE IF EXISTS `user_device`;
CREATE TABLE `user_device` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '设备ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `device_id` varchar(128) DEFAULT NULL COMMENT '设备唯一标识',
  `platform` varchar(32) NOT NULL COMMENT '平台：ios/android',
  `push_token` varchar(500) DEFAULT NULL COMMENT '推送Token',
  `app_version` varchar(32) DEFAULT NULL COMMENT 'App版本',
  `system_version` varchar(64) DEFAULT NULL COMMENT '系统版本',
  `enabled` tinyint NOT NULL DEFAULT '1' COMMENT '是否启用推送',
  `last_active_time` datetime DEFAULT NULL COMMENT '最后活跃时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_device_user` (`user_id`),
  KEY `idx_push_token` (`push_token`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户设备表';

-- ----------------------------
-- Records of user_device
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for user_membership
-- ----------------------------
DROP TABLE IF EXISTS `user_membership`;
CREATE TABLE `user_membership` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户会员ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `plan_id` bigint NOT NULL COMMENT '套餐ID',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` varchar(32) NOT NULL DEFAULT 'active' COMMENT '状态：active/expired/cancelled',
  `auto_renew` tinyint NOT NULL DEFAULT '0' COMMENT '是否自动续费',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_membership_user` (`user_id`),
  KEY `idx_membership_status` (`status`),
  KEY `idx_membership_end_time` (`end_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='用户会员表';

DROP TABLE IF EXISTS `ocr_task`;
CREATE TABLE ocr_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  task_id VARCHAR(64) NOT NULL COMMENT '任务ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  shop_id BIGINT DEFAULT NULL COMMENT '店铺ID',
  license_id BIGINT DEFAULT NULL COMMENT '关联证照ID',
  file_resource_id BIGINT NOT NULL COMMENT '文件资源ID',

  file_hash VARCHAR(128) NOT NULL COMMENT '图片SHA-256',
  file_key VARCHAR(500) DEFAULT NULL COMMENT 'OSS文件Key',
  file_name VARCHAR(255) DEFAULT NULL COMMENT '文件名',
  file_size BIGINT DEFAULT NULL COMMENT '文件大小',
  mime_type VARCHAR(128) DEFAULT NULL COMMENT '文件类型',

  status INT NOT NULL COMMENT '任务状态，使用二进制位编码',
  from_cache TINYINT NOT NULL DEFAULT 0 COMMENT '是否命中缓存',

  ocr_provider VARCHAR(64) DEFAULT NULL COMMENT 'OCR服务商',
  llm_provider VARCHAR(64) DEFAULT NULL COMMENT '大模型服务商',
  ocr_raw_text MEDIUMTEXT DEFAULT NULL COMMENT 'OCR识别文本',
  ocr_raw_result JSON DEFAULT NULL COMMENT 'OCR原始返回',
  llm_raw_result JSON DEFAULT NULL COMMENT '大模型原始返回',
  parsed_result JSON DEFAULT NULL COMMENT '最终结构化结果',

  confidence DECIMAL(5,4) DEFAULT NULL COMMENT '整体置信度',
  fail_reason VARCHAR(1000) DEFAULT NULL COMMENT '失败原因',
  retry_count INT NOT NULL DEFAULT 0 COMMENT '重试次数',
  max_retry_count INT NOT NULL DEFAULT 3 COMMENT '最大重试次数',

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  uploaded_at DATETIME DEFAULT NULL,
  queued_at DATETIME DEFAULT NULL,
  started_at DATETIME DEFAULT NULL,
  finished_at DATETIME DEFAULT NULL,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  UNIQUE KEY uk_task_id (task_id),
  KEY idx_user_status (user_id, status),
  KEY idx_file_resource_id (file_resource_id),
  KEY idx_file_hash (file_hash),
  KEY idx_status_created (status, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='OCR异步识别任务表';

DROP TABLE IF EXISTS `ocr_result_cache`;
CREATE TABLE ocr_result_cache (
  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
  file_hash VARCHAR(128) NOT NULL COMMENT '图片SHA-256',

  ocr_provider VARCHAR(64) DEFAULT NULL COMMENT 'OCR服务商',
  llm_provider VARCHAR(64) DEFAULT NULL COMMENT '大模型服务商',

  ocr_raw_text MEDIUMTEXT DEFAULT NULL COMMENT 'OCR识别文本',
  ocr_raw_result JSON DEFAULT NULL COMMENT 'OCR原始结果',
  llm_raw_result JSON DEFAULT NULL COMMENT '大模型原始结果',
  parsed_result JSON NOT NULL COMMENT '最终结构化结果',

  confidence DECIMAL(5,4) DEFAULT NULL COMMENT '整体置信度',
  hit_count INT NOT NULL DEFAULT 0 COMMENT '缓存命中次数',

  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

  UNIQUE KEY uk_file_hash (file_hash)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='OCR识别结果缓存表';

DROP TABLE IF EXISTS `ai_usage_record`;
CREATE TABLE ai_usage_record (
     id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
     user_id BIGINT NOT NULL COMMENT '用户ID',
     task_id VARCHAR(64) DEFAULT NULL COMMENT '任务ID',
     usage_type VARCHAR(32) NOT NULL COMMENT '类型：OCR/LLM/OSS_UPLOAD',
     provider VARCHAR(64) DEFAULT NULL COMMENT '服务商',
     usage_date DATE NOT NULL COMMENT '使用日期',
     success TINYINT NOT NULL DEFAULT 1 COMMENT '是否成功',
     cost_amount DECIMAL(10,4) DEFAULT NULL COMMENT '成本金额，可选',
     created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

     KEY idx_user_date_type (user_id, usage_date, usage_type),
     KEY idx_task_id (task_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='AI资源调用记录表';
-- ----------------------------
-- Records of user_membership
-- ----------------------------

CREATE TABLE file_resource (
       id BIGINT PRIMARY KEY AUTO_INCREMENT,
       user_id BIGINT NOT NULL COMMENT '所属用户',
       file_key VARCHAR(500) NOT NULL COMMENT 'OSS key',
       file_hash VARCHAR(128) DEFAULT NULL COMMENT 'SHA-256',
       file_name VARCHAR(255) DEFAULT NULL,
       file_size BIGINT DEFAULT NULL,
       mime_type VARCHAR(128) DEFAULT NULL,
       bucket VARCHAR(128) NOT NULL COMMENT 'OSS bucket',
       biz_type VARCHAR(64) DEFAULT NULL COMMENT '业务类型：license/ocr/temp',
       status VARCHAR(32) NOT NULL DEFAULT 'TEMP' COMMENT 'TEMP/USED/DELETED',
       created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
       updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
       KEY idx_user_status (user_id, status),
       KEY idx_file_hash (file_hash),
       KEY idx_user_hash_status (user_id, file_hash, status)
);
BEGIN;
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
