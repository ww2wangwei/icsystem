/*
 Navicat Premium Data Transfer

 Source Server         : MyConn
 Source Server Type    : MySQL
 Source Server Version : 80043
 Source Host           : localhost:3306
 Source Schema         : industry_education

 Target Server Type    : MySQL
 Target Server Version : 80043
 File Encoding         : 65001

 Date: 04/09/2025 16:29:28
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for alliance_member
-- ----------------------------
DROP TABLE IF EXISTS `alliance_member`;
CREATE TABLE `alliance_member`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '成员ID',
  `alliance_id` bigint NOT NULL COMMENT '联盟ID',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '成员名称',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '成员类型',
  `join_date` date NULL DEFAULT NULL,
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '成员描述',
  `logo_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '成员Logo',
  `status` enum('active','inactive','pending') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建者',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新者',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alliance_id`(`alliance_id`) USING BTREE,
  INDEX `idx_member_type`(`type`) USING BTREE,
  INDEX `idx_member_status`(`status`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 17 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '联盟成员表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of alliance_member
-- ----------------------------
INSERT INTO `alliance_member` VALUES (41, 1, '清华大学', 'china_university', NULL, '中国顶尖综合性大学', 'https://example.com/tsinghua.jpg', 'active', '2025-09-04 16:18:07', '2025-09-04 16:18:07', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (42, 1, '北京大学', 'china_university', NULL, '中国著名综合性大学', 'https://example.com/pku.jpg', 'active', '2025-09-04 16:18:07', '2025-09-04 16:18:07', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (43, 1, '复旦大学', 'china_university', NULL, '中国知名综合性大学', 'https://example.com/fudan.jpg', 'active', '2025-09-04 16:18:07', '2025-09-04 16:18:07', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (44, 1, '上海交通大学', 'china_university', NULL, '中国著名理工科大学', 'https://example.com/sjtu.jpg', 'active', '2025-09-04 16:18:07', '2025-09-04 16:18:07', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (45, 1, '浙江大学', 'china_university', NULL, '中国综合性研究型大学', 'https://example.com/zju.jpg', 'active', '2025-09-04 16:18:07', '2025-09-04 16:18:07', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (46, 1, '中山大学', 'china_university', NULL, '中国华南地区知名大学', 'https://example.com/sysu.jpg', 'active', '2025-09-04 16:18:07', '2025-09-04 16:18:07', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (47, 1, '华中科技大学', 'china_university', NULL, '中国著名理工科大学', 'https://example.com/hust.jpg', 'active', '2025-09-04 16:18:07', '2025-09-04 16:18:07', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (48, 1, '印度尼西亚大学', 'indonesia_university', NULL, '印尼最著名的公立大学', 'https://example.com/ui.jpg', 'active', '2025-09-04 16:18:17', '2025-09-04 16:18:17', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (49, 1, '万隆理工学院', 'indonesia_university', NULL, '印尼顶尖理工科大学', 'https://example.com/itb.jpg', 'active', '2025-09-04 16:18:17', '2025-09-04 16:18:17', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (50, 1, '加札马达大学', 'indonesia_university', NULL, '印尼历史悠久的综合性大学', 'https://example.com/ugm.jpg', 'active', '2025-09-04 16:18:17', '2025-09-04 16:18:17', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (51, 1, '茂物农业大学', 'indonesia_university', NULL, '印尼著名农业大学', 'https://example.com/ipb.jpg', 'active', '2025-09-04 16:18:17', '2025-09-04 16:18:17', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (52, 1, '艾尔朗加大学', 'indonesia_university', NULL, '印尼东爪哇知名大学', 'https://example.com/unair.jpg', 'active', '2025-09-04 16:18:17', '2025-09-04 16:18:17', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (53, 1, '迪波内戈罗大学', 'indonesia_university', NULL, '印尼中爪哇著名大学', 'https://example.com/undip.jpg', 'active', '2025-09-04 16:18:17', '2025-09-04 16:18:17', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (54, 1, '哈萨努丁大学', 'indonesia_university', NULL, '印尼苏拉威西岛知名大学', 'https://example.com/unhas.jpg', 'active', '2025-09-04 16:18:17', '2025-09-04 16:18:17', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (55, 1, '华为技术有限公司', 'china_company', NULL, '全球领先的ICT解决方案提供商', 'https://example.com/huawei.jpg', 'active', '2025-09-04 16:18:29', '2025-09-04 16:18:29', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (56, 1, '腾讯控股有限公司', 'china_company', NULL, '中国领先的互联网科技公司', 'https://example.com/tencent.jpg', 'active', '2025-09-04 16:18:29', '2025-09-04 16:18:29', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (57, 1, '阿里巴巴集团', 'china_company', NULL, '全球知名电子商务公司', 'https://example.com/alibaba.jpg', 'active', '2025-09-04 16:18:29', '2025-09-04 16:18:29', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (58, 1, '百度公司', 'china_company', NULL, '中国领先的人工智能公司', 'https://example.com/baidu.jpg', 'active', '2025-09-04 16:18:29', '2025-09-04 16:18:29', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (59, 1, '京东集团', 'china_company', NULL, '中国领先的电商和零售基础设施服务商', 'https://example.com/jd.jpg', 'active', '2025-09-04 16:18:29', '2025-09-04 16:18:29', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (60, 1, '字节跳动', 'china_company', NULL, '全球化的移动互联网公司', 'https://example.com/bytedance.jpg', 'active', '2025-09-04 16:18:29', '2025-09-04 16:18:29', 1, 1, 0);
INSERT INTO `alliance_member` VALUES (61, 1, '小米集团', 'china_company', NULL, '以手机、智能硬件和IoT平台为核心的互联网公司', 'https://example.com/xiaomi.jpg', 'active', '2025-09-04 16:18:29', '2025-09-04 16:18:29', 1, 1, 0);

-- ----------------------------
-- Table structure for alliance_project
-- ----------------------------
DROP TABLE IF EXISTS `alliance_project`;
CREATE TABLE `alliance_project`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '项目ID',
  `alliance_id` bigint NOT NULL COMMENT '联盟ID',
  `project_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `project_code` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `project_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `project_status` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `priority` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '项目名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '项目描述',
  `objectives` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `lead_organization` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `participating_organizations` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `status` enum('planning','in_progress','completed','suspended') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'planning' COMMENT '项目状态',
  `budget` decimal(15, 2) NULL DEFAULT NULL COMMENT '项目预算',
  `actual_cost` decimal(15, 2) NULL DEFAULT NULL,
  `start_date` date NULL DEFAULT NULL COMMENT '开始日期',
  `end_date` date NULL DEFAULT NULL COMMENT '结束日期',
  `progress` int NULL DEFAULT 0,
  `participants` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '参与方',
  `achievements` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '项目成果',
  `attachment_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `contact_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `owner_user_id` bigint NULL DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_alliance_id`(`alliance_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_start_date`(`start_date`) USING BTREE,
  CONSTRAINT `alliance_project_ibfk_1` FOREIGN KEY (`alliance_id`) REFERENCES `industry_education_alliance` (`id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '联盟项目表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of alliance_project
-- ----------------------------
INSERT INTO `alliance_project` VALUES (1, 1, '智慧教育合作项目', 'PROJ001', '教育技术', '进行中', '高', '中印尼智能制造人才培养项目', '通过校企合作，培养适应智能制造发展需求的高技能人才，建设智能制造实训基地', '推进智慧教育发展', '教育部', '各大高校', 'in_progress', 5000000.00, 500000.00, '2024-03-01', '2026-02-28', 60, '清华大学、万隆理工学院、华为技术有限公司', '已建成2个智能制造实训室，培训学员200人', NULL, '张三', '13800138000', 'zhangsan@edu.cn', 1, '2025-08-28 09:39:59', '2025-08-28 16:05:13', 1, NULL, 0);
INSERT INTO `alliance_project` VALUES (2, 1, '产学研合作平台', 'PROJ002', '产学合作', '已完成', '中', '新能源汽车技术合作项目11', '开展新能源汽车技术研发合作，建立联合实验室，培养新能源汽车专业人才', NULL, NULL, NULL, 'planning', 8000000.00, NULL, '2024-06-01', '2027-05-31', 100, '上海交通大学、印度尼西亚大学、比亚迪股份有限公司', NULL, NULL, NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', '2025-08-29 13:46:51', 1, 1, 0);
INSERT INTO `alliance_project` VALUES (3, 1, '国际交流项目', 'PROJ003', '国际合作', '筹备中', '高', '数字化教育平台建设项目', '建设中印尼双语在线教育平台，提供职业技能培训和学历教育服务', NULL, NULL, NULL, 'in_progress', 3000000.00, NULL, '2024-01-15', '2025-12-31', 20, '北京大学、茂物农业大学、腾讯控股有限公司', '平台已上线，注册用户超过1万人', NULL, NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', '2025-08-28 16:05:24', 1, NULL, 0);
INSERT INTO `alliance_project` VALUES (4, 1, '创新创业孵化', 'PROJ004', '创业孵化', '进行中', '中', '海洋工程技术交流项目', '开展海洋工程技术交流与合作，培养海洋工程专业人才', NULL, NULL, NULL, 'completed', 2000000.00, NULL, '2023-09-01', '2024-08-31', 45, '大连海事大学、哈桑努丁大学、中国海洋石油总公司', '完成技术交流20次，培养专业人才150人', NULL, NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', '2025-08-28 16:05:24', 1, NULL, 0);

-- ----------------------------
-- Table structure for chat_messages
-- ----------------------------
DROP TABLE IF EXISTS `chat_messages`;
CREATE TABLE `chat_messages`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `message_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '娑堟伅ID锛圲UID锛',
  `session_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '浼氳瘽ID',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '娑堟伅鍐呭?',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'text' COMMENT '娑堟伅绫诲瀷锛歵ext-鏂囨湰, image-鍥剧墖, file-鏂囦欢',
  `sender` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鍙戦?鑰呯被鍨嬶細user-鐢ㄦ埛, service-瀹㈡湇',
  `sender_id` bigint NULL DEFAULT NULL COMMENT '鍙戦?鑰匢D',
  `sender_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鍙戦?鑰呭悕绉',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'sent' COMMENT '娑堟伅鐘舵?锛歴ent-宸插彂閫? delivered-宸查?杈? read-宸茶?',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鏂囦欢URL锛堝?鏋滄槸鏂囦欢娑堟伅锛',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鏂囦欢鍚嶏紙濡傛灉鏄?枃浠舵秷鎭?級',
  `file_size` bigint NULL DEFAULT NULL COMMENT '鏂囦欢澶у皬锛堝瓧鑺傦級',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `message_id`(`message_id`) USING BTREE,
  INDEX `idx_message_id`(`message_id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE,
  INDEX `idx_sender`(`sender`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE,
  CONSTRAINT `chat_messages_ibfk_1` FOREIGN KEY (`session_id`) REFERENCES `chat_sessions` (`session_id`) ON DELETE CASCADE ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '鑱婂ぉ娑堟伅琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_messages
-- ----------------------------

-- ----------------------------
-- Table structure for chat_sessions
-- ----------------------------
DROP TABLE IF EXISTS `chat_sessions`;
CREATE TABLE `chat_sessions`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `session_id` varchar(36) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '浼氳瘽ID锛圲UID锛',
  `user_id` bigint NULL DEFAULT NULL COMMENT '鐢ㄦ埛ID锛堝彲閫夛紝娓稿?涓虹┖锛',
  `user_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '鐢ㄦ埛鍚嶇О',
  `user_avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鐢ㄦ埛澶村儚',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'waiting' COMMENT '浼氳瘽鐘舵?锛歸aiting-绛夊緟涓? connected-宸茶繛鎺? ended-宸茬粨鏉',
  `service_id` bigint NULL DEFAULT NULL COMMENT '鍒嗛厤鐨勫?鏈岻D',
  `service_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '瀹㈡湇鍚嶇О',
  `last_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '鏈?悗涓?潯娑堟伅',
  `last_message_time` datetime NULL DEFAULT NULL COMMENT '鏈?悗娑堟伅鏃堕棿',
  `user_ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鐢ㄦ埛IP鍦板潃',
  `user_agent` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '鐢ㄦ埛娴忚?鍣ㄤ俊鎭',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `session_id`(`session_id`) USING BTREE,
  INDEX `idx_session_id`(`session_id`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_service_id`(`service_id`) USING BTREE,
  INDEX `idx_created_at`(`created_at`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 13 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '瀹㈡湇浼氳瘽琛' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_sessions
-- ----------------------------
INSERT INTO `chat_sessions` VALUES (1, 'cf84fd83-f6a7-4744-96f1-f5d295a037b7', NULL, '????', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT; Windows NT 10.0; zh-CN) WindowsPowerShell/5.1.26100.5770', '2025-09-03 10:45:24', '2025-09-03 10:45:24');
INSERT INTO `chat_sessions` VALUES (2, '145eb712-c852-466e-aeda-c8af9190fa7d', NULL, '访客9lrhqq', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 10:47:09', '2025-09-03 10:47:09');
INSERT INTO `chat_sessions` VALUES (3, 'a5cd6179-1536-4cf6-b39f-86346cd0b65e', NULL, '访客k7d6hw', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 10:50:36', '2025-09-03 10:50:36');
INSERT INTO `chat_sessions` VALUES (4, 'd98750d0-e919-495d-b838-9f34ce7e2a61', NULL, '访客7tolp7', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 10:56:05', '2025-09-03 10:56:05');
INSERT INTO `chat_sessions` VALUES (5, '6eaccf55-8ce1-4129-88e7-aaec6fdc2186', NULL, '访客emb7b0', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 11:01:45', '2025-09-03 11:01:45');
INSERT INTO `chat_sessions` VALUES (6, 'd4322974-2b81-4297-8eec-9bac57f21090', NULL, '访客e8bb1i', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 11:08:00', '2025-09-03 11:08:00');
INSERT INTO `chat_sessions` VALUES (7, 'b574b41e-4f7c-4ebe-ad52-f501498d9038', NULL, '访客4mjzdv', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 11:11:43', '2025-09-03 11:11:43');
INSERT INTO `chat_sessions` VALUES (8, '33bf8303-5af3-4ff2-804a-46a935915150', NULL, '访客ypjbje', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 11:14:42', '2025-09-03 11:14:42');
INSERT INTO `chat_sessions` VALUES (9, 'd291ea85-c380-4ef2-aee6-802acece6c82', NULL, '访客9r69hs', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Trae/1.100.3 Chrome/132.0.6834.210 Electron/34.5.1 Safari/537.36', '2025-09-03 11:22:28', '2025-09-03 11:22:28');
INSERT INTO `chat_sessions` VALUES (10, '0394969b-b748-40e6-908c-1facc6c4c398', NULL, '访客vqo2az', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-03 11:33:43', '2025-09-03 11:33:43');
INSERT INTO `chat_sessions` VALUES (11, 'd76217c5-e457-46fb-8620-b42feac4c97a', NULL, '访客oxsv9k', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-04 11:00:13', '2025-09-04 11:00:13');
INSERT INTO `chat_sessions` VALUES (12, '8c5f9c10-77c3-4b00-af5c-420d5baaad4b', NULL, '访客09rz5g', NULL, 'waiting', NULL, NULL, NULL, NULL, '0:0:0:0:0:0:0:1', 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/141.0.0.0 Safari/537.36 Edg/141.0.0.0', '2025-09-04 15:28:08', '2025-09-04 15:28:08');

-- ----------------------------
-- Table structure for china_school
-- ----------------------------
DROP TABLE IF EXISTS `china_school`;
CREATE TABLE `china_school`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '高校ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '高校名称',
  `english_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '英文名称',
  `level` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '办学层次',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '办学类型',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '高校简介',
  `logo_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Logo图片URL',
  `website` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '官网地址',
  `overseas_needs` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '出海需求',
  `cooperation_projects` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '合作项目',
  `joint_training_needs` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '联合培养学生需求',
  `province` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '所在省份',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '所在城市',
  `address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '详细地址',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `contact_position` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人职位',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `contact_address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '联系地址',
  `alliance_status` enum('joined','not_joined') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'not_joined' COMMENT '入盟状态',
  `owner_user_id` bigint NULL DEFAULT NULL COMMENT '所属用户ID（院校归属用户）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_level`(`level`) USING BTREE,
  INDEX `idx_province`(`province`) USING BTREE,
  INDEX `idx_city`(`city`) USING BTREE,
  INDEX `idx_alliance_status`(`alliance_status`) USING BTREE,
  INDEX `idx_owner_user_id`(`owner_user_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  INDEX `idx_create_by`(`create_by`) USING BTREE,
  CONSTRAINT `china_school_ibfk_1` FOREIGN KEY (`owner_user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '中国高校表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of china_school
-- ----------------------------
INSERT INTO `china_school` VALUES (1, '清华大学', 'Tsinghua University', '985工程', '综合类', '清华大学是中国著名的高等学府，位于北京西北郊风景秀丽的清华园，是中国高层次人才培养和科学技术研究的重要基地。', '/images/logos/tsinghua.svg', 'https://www.tsinghua.edu.cn', '国际化办学，海外分校建设，国际学生交流', '一带一路教育合作项目，国际工程教育认证', '北京市', '北京市', '北京市海淀区清华园1号', '张教授', '国际合作处处长', '010-62785001', 'zhang@tsinghua.edu.cn', NULL, 'joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);
INSERT INTO `china_school` VALUES (2, '北京大学', 'Peking University', '985工程', '综合类', '北京大学创办于1898年，初名京师大学堂，是中国第一所国立综合性大学，也是当时中国最高教育行政机关。', '/images/logos/pku.svg', 'https://www.pku.edu.cn', '国际学术交流，海外孔子学院建设', '中外合作办学项目，国际暑期学校', '北京市', '北京市', '北京市海淀区颐和园路5号', '李主任', '国际交流部主任', '010-62751234', 'li@pku.edu.cn', NULL, 'joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);
INSERT INTO `china_school` VALUES (3, '上海交通大学', 'Shanghai Jiao Tong University', '985工程', '理工类', '上海交通大学是我国历史最悠久、享誉海内外的高等学府之一，是教育部直属并与上海市共建的全国重点大学。', '/images/logos/sjtu.svg', 'https://www.sjtu.edu.cn', '工程技术国际合作，海外实习基地建设', '中外合作办学，国际联合实验室', '上海市', '上海市', '上海市闵行区东川路800号', '王院长', '国际合作学院院长', '021-34206045', 'wang@sjtu.edu.cn', NULL, 'joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);
INSERT INTO `china_school` VALUES (4, '浙江大学', 'Zhejiang University', '985工程', '综合类', '浙江大学是一所历史悠久、声誉卓著的高等学府，坐落于中国历史文化名城、风景旅游胜地杭州。', '/images/logos/zju.svg', 'https://www.zju.edu.cn', '国际化人才培养，海外校区建设', '国际合作研究项目，学生交换项目', '浙江省', '杭州市', '浙江省杭州市西湖区余杭塘路866号', '陈处长', '国际事务处处长', '0571-87951111', 'chen@zju.edu.cn', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);
INSERT INTO `china_school` VALUES (5, '复旦大学', 'Fudan University', '985工程', '综合类', '复旦大学校名取自《尚书大传》之\"日月光华，旦复旦兮\"，始创于1905年，原名复旦公学。', '/images/logos/fudan.svg', 'https://www.fudan.edu.cn', '国际学术声誉提升，海外合作办学', '国际MBA项目，海外实习项目', '上海市', '上海市', '上海市杨浦区邯郸路220号', '刘副校长', '副校长', '021-65642222', 'liu@fudan.edu.cn', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);
INSERT INTO `china_school` VALUES (6, '华中科技大学', 'Huazhong University of Science and Technology', '985工程', '理工类', '华中科技大学是国家教育部直属重点综合性大学，由原华中理工大学、同济医科大学、武汉城市建设学院于2000年5月26日合并成立。', '/images/logos/hust.svg', 'https://www.hust.edu.cn', '工程技术输出，国际产学研合作', '中外合作办学项目，国际科研合作', '湖北省', '武汉市', '湖北省武汉市洪山区珞喻路1037号', '赵主任', '国际教育学院主任', '027-87542228', 'zhao@hust.edu.cn', NULL, 'joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);
INSERT INTO `china_school` VALUES (7, '西安交通大学', 'Xi\'an Jiaotong University', '985工程', '理工类', '西安交通大学是国家教育部直属重点大学，为我国最早兴办的高等学府之一。', '/images/logos/xjtu.svg', 'https://www.xjtu.edu.cn', '丝绸之路教育合作，国际工程教育', '一带一路大学联盟，国际合作实验室', '陕西省', '西安市', '陕西省西安市碑林区咸宁西路28号', '孙教授', '国际合作与交流处处长', '029-82668329', 'sun@xjtu.edu.cn', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);
INSERT INTO `china_school` VALUES (8, '中南大学', 'Central South University', '985工程', '综合类', '中南大学坐落在中国历史文化名城──湖南省长沙市，占地面积317万平方米。', '/images/logos/csu.svg', 'https://www.csu.edu.cn', '有色金属技术输出，国际矿业合作', '国际采矿工程项目，海外实习基地', '湖南省', '长沙市', '湖南省长沙市岳麓区麓山南路932号', '周院长', '国际学院院长', '0731-88879123', 'zhou@csu.edu.cn', NULL, 'joined', NULL, '2025-08-28 09:39:59', '2025-08-28 11:51:05', 1, NULL, 0);

-- ----------------------------
-- Table structure for company
-- ----------------------------
DROP TABLE IF EXISTS `company`;
CREATE TABLE `company`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '企业ID',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '企业名称',
  `english_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '英文名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '企业简介',
  `logo_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Logo图片URL',
  `website` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '官网地址',
  `company_nature` enum('central-soe','state-owned','private-listed','other') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '企业性质',
  `industry_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '行业类型',
  `city` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '所在城市',
  `address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '详细地址',
  `business_scope` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '经营范围',
  `job_titles` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '职位名称（多行文本）',
  `job_salaries` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '薪资范围（多行文本）',
  `training_needs` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '培训需求',
  `other_needs` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '其他需求',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `contact_position` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人职位',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `contact_address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '联系地址',
  `alliance_status` enum('joined','not_joined') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'not_joined' COMMENT '入盟状态',
  `owner_user_id` bigint NULL DEFAULT NULL COMMENT '所属用户ID（企业归属用户）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_company_nature`(`company_nature`) USING BTREE,
  INDEX `idx_industry_type`(`industry_type`) USING BTREE,
  INDEX `idx_city`(`city`) USING BTREE,
  INDEX `idx_alliance_status`(`alliance_status`) USING BTREE,
  INDEX `idx_owner_user_id`(`owner_user_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  INDEX `idx_create_by`(`create_by`) USING BTREE,
  CONSTRAINT `company_ibfk_1` FOREIGN KEY (`owner_user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '中资企业表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of company
-- ----------------------------
INSERT INTO `company` VALUES (1, '中国石油天然气集团有限公司', 'China National Petroleum Corporation', '中国石油是国有重要骨干企业，是以油气业务、工程技术服务、石油工程建设、石油装备制造、金融服务、新能源开发等为主营业务的综合性国际能源公司。', NULL, 'https://www.cnpc.com.cn', 'central_enterprise', '石油化工', '北京市', '北京市东城区安德路16号', '石油天然气勘探开发、炼油化工、油气销售、国际贸易', '石油工程师\n地质勘探专家\n化工工艺工程师\n项目经理\n安全工程师', '15000-30000元/月\n20000-40000元/月\n12000-25000元/月\n18000-35000元/月\n10000-20000元/月', '石油工程技术培训、安全生产培训、国际项目管理培训', '需要熟悉印尼当地法律法规的法务人员，以及具备跨文化沟通能力的管理人才', '李经理', NULL, '人力资源部经理', '010-59986666', 'li.manager@cnpc.com.cn', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `company` VALUES (2, '中国建筑集团有限公司', 'China State Construction Engineering Corporation', '中国建筑是全球最大的投资建设集团，业务遍布全球100多个国家和地区。', NULL, 'https://www.cscec.com', 'central_enterprise', '建筑工程', '北京市', '北京市朝阳区安立路68号', '房屋建筑工程、基础设施建设、房地产开发、设计咨询', '土木工程师\n建筑设计师\n项目总监\n造价工程师\n质量检测员', '12000-28000元/月\n15000-32000元/月\n25000-50000元/月\n10000-22000元/月\n8000-15000元/月', '建筑工程技术培训、项目管理培训、质量安全培训', '需要了解印尼建筑标准和规范的技术人员，以及具备当地语言能力的现场管理人员', '张总监', NULL, '海外事业部总监', '010-88082888', 'zhang.director@cscec.com', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `company` VALUES (3, '华为技术有限公司', 'Huawei Technologies Co., Ltd.', '华为是全球领先的ICT（信息与通信）基础设施和智能终端提供商。', NULL, 'https://www.huawei.com', 'private_listed', '信息技术', '深圳市', '广东省深圳市龙岗区坂田华为基地', '通信设备研发制造、智能终端、云计算服务、企业业务', '软件工程师\n硬件工程师\n网络工程师\n产品经理\n技术支持工程师', '18000-35000元/月\n16000-32000元/月\n15000-30000元/月\n20000-40000元/月\n12000-25000元/月', 'ICT技术培训、产品技术培训、客户服务培训', '需要具备5G、云计算、人工智能等前沿技术能力的人才，以及熟悉东南亚市场的销售人员', '王主管', NULL, '人才发展部主管', '0755-28780808', 'wang.supervisor@huawei.com', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `company` VALUES (4, '比亚迪股份有限公司', 'BYD Company Limited', '比亚迪是一家致力于用技术创新，满足人们对美好生活向往的高新技术企业。', NULL, 'https://www.byd.com', 'private_listed', '新能源汽车', '深圳市', '广东省深圳市坪山区比亚迪路3009号', '新能源汽车、动力电池、轨道交通、半导体', '电池工程师\n汽车设计师\n自动化工程师\n质量工程师\n销售经理', '14000-28000元/月\n16000-35000元/月\n13000-26000元/月\n11000-22000元/月\n15000-30000元/月', '新能源技术培训、汽车制造工艺培训、质量管理培训', '需要熟悉电动汽车技术和充电基础设施建设的专业人才', '陈经理', NULL, '国际业务部经理', '0755-89888888', 'chen.manager@byd.com', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `company` VALUES (5, '阿里巴巴集团控股有限公司', 'Alibaba Group Holding Limited', '阿里巴巴集团是以电子商务为核心，拥有购物、娱乐、本地生活服务的综合性互联网公司。', NULL, 'https://www.alibaba.com', 'private_listed', '电子商务', '杭州市', '浙江省杭州市余杭区文一西路969号', '电子商务平台、云计算服务、数字媒体娱乐、金融科技', 'Java开发工程师\n数据分析师\n产品运营专员\n UI/UX设计师\n客户成功经理', '20000-40000元/月\n18000-35000元/月\n12000-25000元/月\n15000-30000元/月\n14000-28000元/月', '电商平台运营培训、大数据分析培训、云计算技术培训', '需要了解东南亚电商市场和消费习惯的运营人才，以及具备多语言能力的客服人员', '刘总监', NULL, '海外业务总监', '0571-85022088', 'liu.director@alibaba.com', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `company` VALUES (6, '腾讯控股有限公司', 'Tencent Holdings Limited', '腾讯是一家世界领先的互联网科技公司，用创新的产品和服务提升全球各地人们的生活品质。', NULL, 'https://www.tencent.com', 'private_listed', '互联网科技', '深圳市', '广东省深圳市南山区科技中一路腾讯大厦', '社交网络、数字内容、金融科技、企业服务、广告营销', 'Android开发工程师\n游戏策划师\n AI算法工程师\n市场营销专员\n商务拓展经理', '22000-45000元/月\n18000-38000元/月\n25000-50000元/月\n13000-26000元/月\n20000-40000元/月', '移动互联网技术培训、游戏开发培训、人工智能培训', '需要了解东南亚游戏市场和社交媒体使用习惯的产品和运营人才', '赵主任', NULL, '国际合作部主任', '0755-86013388', 'zhao.director@tencent.com', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `company` VALUES (7, '中国中车集团有限公司', 'China Railway Rolling Stock Corporation', '中国中车是全球规模最大、品种最全、技术领先的轨道交通装备供应商。', NULL, 'https://www.crrcgc.cc', 'central_enterprise', '轨道交通装备', '北京市', '北京市海淀区西四环中路16号', '轨道交通装备研发制造、工程服务、现代服务业', '机械设计工程师\n电气工程师\n轨道交通工程师\n焊接技师\n调试工程师', '13000-26000元/月\n15000-30000元/月\n16000-32000元/月\n9000-18000元/月\n12000-24000元/月', '轨道交通技术培训、机械制造工艺培训、电气控制培训', '需要熟悉国际轨道交通标准和印尼基础设施建设需求的专业人才', '孙工程师', NULL, '技术中心主任', '010-51862188', 'sun.engineer@crrcgc.cc', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `company` VALUES (8, '海康威视数字技术股份有限公司', 'Hangzhou Hikvision Digital Technology Co., Ltd.', '海康威视是以视频为核心的智能物联网解决方案和大数据服务提供商。', NULL, 'https://www.hikvision.com', 'private_listed', '安防监控', '杭州市', '浙江省杭州市滨江区阡陌路555号', '视频监控设备、智能安防系统、机器视觉、智慧物联', '嵌入式软件工程师\n图像算法工程师\n硬件工程师\n系统集成工程师\n技术销售工程师', '16000-32000元/月\n20000-40000元/月\n14000-28000元/月\n13000-26000元/月\n15000-30000元/月', '视频监控技术培训、人工智能算法培训、系统集成培训', '需要了解智慧城市建设和公共安全需求的技术和销售人才', '周经理', NULL, '海外市场部经理', '0571-88075998', 'zhou.manager@hikvision.com', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);

-- ----------------------------
-- Table structure for file_upload
-- ----------------------------
DROP TABLE IF EXISTS `file_upload`;
CREATE TABLE `file_upload`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '文件ID',
  `original_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '原始文件名',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '存储文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '文件路径',
  `file_size` bigint NULL DEFAULT NULL COMMENT '文件大小(字节)',
  `file_type` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '文件类型',
  `upload_user` bigint NULL DEFAULT NULL COMMENT '上传用户',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_upload_user`(`upload_user`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '文件上传表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of file_upload
-- ----------------------------

-- ----------------------------
-- Table structure for indonesia_school
-- ----------------------------
DROP TABLE IF EXISTS `indonesia_school`;
CREATE TABLE `indonesia_school`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '高校ID',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '高校名称',
  `english_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '英文名称',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '高校简介',
  `logo_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'Logo图片URL',
  `website` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '官网地址',
  `school_nature` enum('national_undergraduate','private_undergraduate','national_polytechnic','private_polytechnic') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '学校性质',
  `cooperation_needs` enum('overseas_training_room','talent_training','international_competition','faculty_exchange','student_skills','comprehensive_project','other') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '合作需求',
  `cooperation_needs_detail` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '合作需求详细内容',
  `location` enum('java','sumatra','kalimantan','sulawesi','papua','bali','other') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '地理位置',
  `address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '详细地址',
  `contact_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人姓名',
  `contact_position` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系人职位',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系邮箱',
  `contact_address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '联系地址',
  `alliance_status` enum('joined','not_joined') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'not_joined' COMMENT '入盟状态',
  `owner_user_id` bigint NULL DEFAULT NULL COMMENT '所属用户ID（院校归属用户）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_school_nature`(`school_nature`) USING BTREE,
  INDEX `idx_cooperation_needs`(`cooperation_needs`) USING BTREE,
  INDEX `idx_location`(`location`) USING BTREE,
  INDEX `idx_alliance_status`(`alliance_status`) USING BTREE,
  INDEX `idx_owner_user_id`(`owner_user_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  INDEX `idx_create_by`(`create_by`) USING BTREE,
  CONSTRAINT `indonesia_school_ibfk_1` FOREIGN KEY (`owner_user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '印尼高校表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of indonesia_school
-- ----------------------------
INSERT INTO `indonesia_school` VALUES (1, '印度尼西亚大学', 'University of Indonesia', '印度尼西亚最古老和最负盛名的大学之一，成立于1849年，是印尼的顶尖综合性大学。', NULL, 'https://www.ui.ac.id', 'national_undergraduate', 'talent_training', '希望与中国高校在工程技术、医学、社会科学等领域开展人才培养合作，建立双学位项目', 'java', '印度尼西亚西爪哇省德波市', 'Dr. Sari Wijaya', '国际事务副校长', '+62-21-7863333', 'sari.wijaya@ui.ac.id', NULL, 'joined', 2, '2025-08-28 09:39:59', '2025-09-02 16:26:47', 1, NULL, 0);
INSERT INTO `indonesia_school` VALUES (2, '万隆理工学院', 'Bandung Institute of Technology', '印度尼西亚最著名的理工科大学，在工程技术和自然科学领域享有盛誉。', NULL, 'https://www.itb.ac.id', 'national_undergraduate', 'overseas_training_room', '希望建立海外实训室，特别是在机械工程、电子工程和计算机科学领域', 'java', '印度尼西亚西爪哇省万隆市', 'Prof. Ahmad Rahman', '工程学院院长', '+62-22-2500935', 'ahmad.rahman@itb.ac.id', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `indonesia_school` VALUES (3, '加札马达大学', 'Gadjah Mada University', '印度尼西亚历史最悠久的大学之一，是一所综合性研究型大学。', NULL, 'https://www.ugm.ac.id', 'national_undergraduate', 'faculty_exchange', '希望与中国高校开展教师交流项目，特别是在农业科学、医学和社会科学领域', 'java', '印度尼西亚日惹特区', 'Dr. Indira Sari', '国际关系处处长', '+62-274-588688', 'indira.sari@ugm.ac.id', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `indonesia_school` VALUES (4, '茂物农业大学', 'IPB University', '印度尼西亚领先的农业大学，在农业科学、林业和环境科学方面具有优势。', NULL, 'https://www.ipb.ac.id', 'national_undergraduate', 'comprehensive_project', '希望开展农业技术合作项目，包括可持续农业、食品科学和环境保护', 'java', '印度尼西亚西爪哇省茂物市', 'Prof. Bambang Susilo', '农学院院长', '+62-251-8622642', 'bambang.susilo@ipb.ac.id', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `indonesia_school` VALUES (5, '苏腊巴亚理工学院', 'Institut Teknologi Sepuluh Nopember', '印度尼西亚东爪哇省的顶尖理工科大学，在海洋工程和造船业方面享有声誉。', NULL, 'https://www.its.ac.id', 'national_undergraduate', 'international_competition', '希望参与国际技能竞赛和学术竞赛，提升学生的国际竞争力', 'java', '印度尼西亚东爪哇省苏腊巴亚市', 'Dr. Eko Budi', '学生事务副校长', '+62-31-5947274', 'eko.budi@its.ac.id', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `indonesia_school` VALUES (6, '北苏门答腊大学', 'University of North Sumatra', '位于苏门答腊岛的综合性大学，在医学、法学和经济学方面具有优势。', NULL, 'https://www.usu.ac.id', 'national_undergraduate', 'student_skills', '希望提升学生的实践技能，特别是在医疗技术和商业管理方面', 'sumatra', '印度尼西亚北苏门答腊省棉兰市', 'Dr. Maya Sari', '医学院副院长', '+62-61-8213250', 'maya.sari@usu.ac.id', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `indonesia_school` VALUES (7, '哈桑努丁大学', 'Hasanuddin University', '位于苏拉威西岛的重要大学，在海洋科学和渔业方面具有特色。', NULL, 'https://www.unhas.ac.id', 'national_undergraduate', 'talent_training', '希望在海洋科学、渔业技术和海洋工程领域开展人才培养合作', 'sulawesi', '印度尼西亚南苏拉威西省望加锡市', 'Prof. Hasan Basri', '海洋科学学院院长', '+62-411-586200', 'hasan.basri@unhas.ac.id', NULL, 'not_joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `indonesia_school` VALUES (8, '巴厘岛乌达雅纳大学', 'Udayana University', '位于巴厘岛的综合性大学，在旅游管理和文化研究方面具有优势。', NULL, 'https://www.unud.ac.id', 'national_undergraduate', 'other', '希望在旅游管理、酒店管理和文化保护方面开展国际合作', 'bali', '印度尼西亚巴厘省登巴萨市', 'Dr. Ketut Suardana', '旅游学院院长', '+62-361-701954', 'ketut.suardana@unud.ac.id', NULL, 'joined', NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);

-- ----------------------------
-- Table structure for industry_education_alliance
-- ----------------------------
DROP TABLE IF EXISTS `industry_education_alliance`;
CREATE TABLE `industry_education_alliance`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '联盟ID',
  `name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联盟名称',
  `english_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '英文名称',
  `description` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '联盟介绍',
  `mission` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '联盟使命',
  `vision` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '联盟愿景',
  `logo_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联盟Logo',
  `website` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联盟官网',
  `contact_address` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '鑱旂郴鍦板潃',
  `contact_phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鑱旂郴鐢佃瘽',
  `contact_email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '鑱旂郴閭??',
  `established_date` date NULL DEFAULT NULL COMMENT '鎴愮珛鏃ユ湡',
  `status` enum('active','inactive') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'active',
  `owner_user_id` bigint NULL DEFAULT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '产教联盟表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of industry_education_alliance
-- ----------------------------
INSERT INTO `industry_education_alliance` VALUES (1, '中印尼职业教育产教联盟', 'China-Indonesia International Industry-Education Integration Alliance', '中印尼国际产教融合联盟是促进中国与印度尼西亚在教育和产业领域深度合作的重要平台，致力于推动两国高等教育机构与企业之间的交流与合作。', '搭建中印尼产教融合桥梁，促进教育资源共享，培养国际化人才', '成为亚洲领先的国际产教融合合作平台', NULL, NULL, 'Beijing Zhongguancun Street No.1', '010-12345678', 'contact@china-indonesia-alliance.org', '2020-01-01', 'active', NULL, '2025-08-28 09:39:59', '2025-09-04 15:53:05', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (2, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 09:43:54', '2025-08-29 09:43:54', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (3, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 09:45:28', '2025-08-29 09:45:28', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (4, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 09:51:27', '2025-08-29 09:51:27', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (5, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 09:53:49', '2025-08-29 09:53:49', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (6, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 09:56:03', '2025-08-29 09:56:03', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (7, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 09:56:46', '2025-08-29 09:56:46', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (8, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 10:05:41', '2025-08-29 10:05:41', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (9, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 10:10:50', '2025-08-29 10:10:50', 1, NULL, 0);
INSERT INTO `industry_education_alliance` VALUES (10, '测试联盟', NULL, '这是一个测试联盟', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 'active', NULL, '2025-08-29 10:50:07', '2025-08-29 10:50:07', 1, NULL, 0);

-- ----------------------------
-- Table structure for news
-- ----------------------------
DROP TABLE IF EXISTS `news`;
CREATE TABLE `news`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '新闻ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '新闻标题',
  `summary` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '新闻摘要',
  `content` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '新闻内容',
  `category` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '新闻分类',
  `cover_image` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '封面图片URL',
  `source` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '新闻来源',
  `author` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '作者',
  `publish_time` datetime NULL DEFAULT NULL COMMENT '发布时间',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态(0:草稿,1:已发布,2:已下线)',
  `is_highlight` tinyint(1) NULL DEFAULT 0 COMMENT '是否高亮(0:否,1:是)',
  `sort_order` int NULL DEFAULT 0 COMMENT '排序顺序',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category`(`category`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_publish_time`(`publish_time`) USING BTREE,
  INDEX `idx_is_highlight`(`is_highlight`) USING BTREE,
  INDEX `idx_sort_order`(`sort_order`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  FULLTEXT INDEX `ft_title_content`(`title`, `content`)
) ENGINE = InnoDB AUTO_INCREMENT = 16 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '新闻表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of news
-- ----------------------------
INSERT INTO `news` VALUES (1, 'China-Indonesia Industry-Education Alliance Officially Established', 'Bringing together quality educational resources from both countries', '<p><strong>2024年1月15日，中印尼国际产教融合联盟成立大会在印度尼西亚雅加达隆重举行。来自中国和印度尼西亚的50多所高校、30多家企业代表出席了成立仪式...</strong></p>', 'Alliance News', NULL, '中印尼产教融合信息平台', '新闻编辑部', '2024-01-15 00:00:00', 0, 1, 1, 1, '2025-08-28 09:39:59', '2025-08-30 18:47:45', 1, 1, 0);
INSERT INTO `news` VALUES (2, 'First Group of Chinese Students Exchange in Indonesian Universities', 'Deepening international education cooperation', '根据中印尼产教融合联盟的交流计划，首批20名来自清华大学、北京大学等知名高校的中国学生将于本月底前往印度尼西亚大学、万隆理工学院等印尼顶尖高校进行交流学习...', 'Education Exchange', NULL, '教育部国际司', '李记者', '2024-02-20 14:30:00', 0, 1, 1, 2, '2025-08-28 09:39:59', '2025-08-30 18:47:45', 1, 1, 0);
INSERT INTO `news` VALUES (3, 'Huawei Establishes R&D Center in Indonesia', 'Promoting technological innovation and talent development', '华为技术有限公司今日宣布，将在印度尼西亚雅加达设立东南亚地区研发中心，预计投资2亿美元，主要从事5G技术、人工智能和云计算相关研发工作...', 'Enterprise News', NULL, '华为官网', '企业新闻部', '2024-03-10 00:00:00', 0, 1, 1, 3, '2025-08-28 09:39:59', '2025-08-30 18:47:45', 1, 1, 0);
INSERT INTO `news` VALUES (4, 'China-Indonesia Vocational Education Cooperation Forum Held', 'Exploring new models of vocational education development', 'sdfsdfdf', 'Cooperation', NULL, '教育部官网', '官方发布', '2024-03-25 00:00:00', 0, 1, 1, 4, '2025-08-28 09:39:59', '2025-08-30 18:47:45', 1, 1, 0);
INSERT INTO `news` VALUES (5, '手动阀手动阀', '', '<p><strong><em><u>士大夫大师傅发</u></em></strong></p>', 'alliance', NULL, NULL, 'admin', '2025-08-29 00:00:00', 0, 1, 0, 0, '2025-08-29 22:04:55', '2025-08-29 22:25:09', 1, 1, 0);
INSERT INTO `news` VALUES (6, 'China-Indonesia Industry-Education Alliance First Anniversary Celebration Held Successfully', 'Review the fruitful achievements of the alliance in promoting educational cooperation between the two countries over the past year', 'The first anniversary celebration of the China-Indonesia Industry-Education Alliance was successfully held in Jakarta recently. This celebration reviewed the significant achievements of the alliance in promoting vocational education cooperation between China and Indonesia over the past year, including the establishment of 20 cooperation projects, training of 500 technical talents, and signing of 15 school-enterprise cooperation agreements. The chairman of the alliance stated in his speech that the alliance will continue to deepen educational cooperation between the two countries and contribute to building a closer China-Indonesia community with a shared future.', 'Alliance News', NULL, NULL, 'Alliance Secretariat', '2025-08-30 19:12:43', 0, 1, 1, 5, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (7, 'Indonesian Government Issues New Vocational Education Policy to Support International Cooperation', 'Ministry of Education releases new policy encouraging vocational institutions to cooperate with international partners', 'The Indonesian Ministry of Education recently issued the \"Guidelines on Strengthening International Cooperation in Vocational Education\", which aims to promote the internationalization of Indonesian vocational education, particularly encouraging educational cooperation with countries along the Belt and Road Initiative such as China. The new policy simplifies the approval process for international cooperation projects, provides tax incentives, and establishes special funds to support excellent cooperation projects. The introduction of this policy provides a more favorable policy environment for China-Indonesia educational cooperation.', 'Policy Interpretation', NULL, NULL, 'Policy Research Department', '2025-08-30 19:12:43', 0, 1, 0, 6, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (8, 'Chinese Vocational College Delegation Visits Multiple Renowned Universities in Indonesia', 'Deepen inter-school cooperation and promote joint programs and faculty exchange', 'An educational delegation composed of 15 renowned Chinese vocational colleges recently conducted a week-long visit to Indonesia. The delegation visited multiple prestigious universities including the University of Indonesia, Bandung Institute of Technology, and Bogor Agricultural University, engaging in in-depth discussions on joint programs, faculty exchange, and credit recognition. Both parties reached multiple cooperation intentions, including joint training programs, teacher exchanges, and curriculum sharing. This visit laid a solid foundation for further deepening China-Indonesia educational cooperation.', 'Cooperation Exchange', NULL, NULL, 'International Cooperation Department', '2025-08-30 19:12:43', 0, 1, 0, 7, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (9, '2024 China-Indonesia Vocational Skills Competition Successfully Concluded', '300 contestants from both countries competed fiercely in 5 categories', 'The 2024 China-Indonesia Vocational Skills Competition successfully concluded in Bali recently. A total of 300 outstanding contestants from China and Indonesia participated in the competition, covering 5 fields including mechanical manufacturing, electronic technology, information technology, tourism services, and culinary arts. After 3 days of intense competition, 10 gold medals, 20 silver medals, and 30 bronze medals were awarded. The competition not only showcased the high level of vocational education in both countries but also promoted the exchange and learning of skilled talents, injecting new vitality into vocational education cooperation between the two countries.', 'Event Notice', NULL, NULL, 'Skills Competition Committee', '2025-08-30 19:12:43', 0, 1, 1, 8, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (10, 'Research Report on Talent Demand of Chinese Enterprises in Indonesia Released', 'In-depth understanding of enterprise talent needs to guide talent cultivation', 'The China-Indonesia Industry-Education Alliance recently released the \"Research Report on Talent Demand of Chinese Enterprises in Indonesia\". The report is based on in-depth research of 100 Chinese enterprises in Indonesia, analyzing the current status of talent demand, skill requirements, and cultivation expectations of Chinese enterprises. The research found that Chinese enterprises most urgently need bilingual technical and management talents, especially in manufacturing, infrastructure construction, and digital economy fields. The report recommends that vocational colleges should strengthen language training and cross-cultural communication skills development.', 'Education Information', NULL, NULL, 'Research Center', '2025-08-30 19:12:43', 0, 1, 0, 9, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (11, 'Huawei Signs 5G Technology Training Agreements with Multiple Indonesian Universities', 'Promote 5G talent cultivation in Indonesia and assist digital transformation', 'Huawei Technologies Co., Ltd. recently signed 5G technology training cooperation agreements with 10 key universities in Indonesia. According to the agreements, Huawei will establish 5G technology laboratories in these universities, provide the most advanced equipment and technical support, and send technical experts to serve as visiting professors. The project is expected to train 1,000 5G technology professionals within 3 years, providing talent support for Indonesias digital transformation and smart city construction. This cooperation project is an important milestone in China-Indonesia cooperation in new technology fields.', 'Enterprise News', NULL, NULL, 'Huawei Indonesia', '2025-08-30 19:12:43', 0, 1, 0, 10, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (12, 'China-Indonesia Youth Innovation and Entrepreneurship Competition Opens for Registration', 'Encourage young people from both countries to cooperate in technological innovation', 'The 2024 China-Indonesia Youth Innovation and Entrepreneurship Competition has officially opened for registration. This competition is open to young entrepreneurs and students under 35 from both countries, encouraging innovative projects in frontier fields such as artificial intelligence, green energy, digital economy, and biotechnology. The competition offers generous prizes and incubation support, and winning projects will have opportunities to receive venture capital and government policy support. The competition aims to stimulate the innovation and entrepreneurship enthusiasm of young people from both countries, promote the transformation of scientific and technological achievements, and inject new momentum into the economic development of both countries.', 'Event Notice', NULL, NULL, 'Youth Development Committee', '2025-08-30 19:12:43', 0, 1, 1, 11, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (13, 'Indonesian Minister of National Education Visits Chinese Vocational Education Demonstration Base', 'In-depth understanding of Chinas advanced experience and successful models in vocational education', 'The Indonesian Minister of National Education recently led a delegation to visit the Chinese Vocational Education Demonstration Base located in Shenzhen. The delegation visited multiple training centers, observed the teaching model of industry-education integration, and had in-depth exchanges with Chinese vocational education experts. The minister praised Chinas achievements in vocational education reform and innovation, particularly the experience of industry-education integration and school-enterprise cooperation worth learning from Indonesia. Both parties exchanged views on further strengthening vocational education cooperation between the two countries and signed a new cooperation memorandum.', 'Cooperation Exchange', NULL, NULL, 'Ministry of Education International Department', '2025-08-30 19:12:43', 0, 1, 0, 12, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (14, 'China-Indonesia Joint Sustainable Development Education Forum Held', 'Explore the role of education in achieving UN Sustainable Development Goals', 'China and Indonesia recently jointly held a Sustainable Development Education Forum, attended by more than 100 education experts, policymakers, and practitioners from both countries. Participants engaged in in-depth discussions around the theme of \"Education for Sustainable Development\" on topics such as green education, environmental awareness cultivation, and sustainable development curriculum design. The forum issued the \"China-Indonesia Joint Initiative on Sustainable Development Education\", calling on educational institutions from both countries to actively participate in global sustainable development and cultivate talents with environmental awareness and global vision.', 'Education Information', NULL, NULL, 'Sustainable Development Institute', '2025-08-30 19:12:43', 0, 1, 0, 13, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);
INSERT INTO `news` VALUES (15, 'First Batch of China-Indonesia Joint PhD Students Graduate Successfully', 'Marks the entry of higher education cooperation between the two countries into a new stage', 'The first batch of 10 China-Indonesia joint PhD students recently held graduation ceremonies simultaneously in Beijing and Jakarta. These PhD students studied and researched at renowned universities in both China and Indonesia over the past 4 years, with research fields covering engineering technology, environmental science, economic management, cultural studies, and other disciplines. The joint training program not only improved the academic level and international vision of PhD students but also built bridges for scientific research cooperation between the two countries. The Ministry of Education stated that it will continue to expand the scale of such joint training programs.', 'Education Information', NULL, NULL, 'Graduate Education Department', '2025-08-30 19:12:43', 0, 1, 0, 14, '2025-08-30 19:12:43', '2025-08-30 19:12:43', NULL, NULL, 0);

-- ----------------------------
-- Table structure for student
-- ----------------------------
DROP TABLE IF EXISTS `student`;
CREATE TABLE `student`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '学生ID',
  `user_id` bigint NOT NULL COMMENT 'Associated user ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '学生姓名',
  `gender` enum('male','female') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '性别',
  `nationality` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '国籍',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '联系电话',
  `school` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '就读院校',
  `enrollment_year` int NULL DEFAULT NULL COMMENT '入学年份',
  `graduation_year` int NULL DEFAULT NULL COMMENT '毕业年份',
  `education_level` enum('bachelor','master','phd','other') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '学历层次',
  `major` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '专业',
  `chinese_level` enum('beginner','intermediate','advanced','native') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '中文水平',
  `career_goal` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '职业目标',
  `expected_salary` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '期望薪资',
  `skills` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '技能特长',
  `resume_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '简历文件URL',
  `status` enum('pending','approved','rejected') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'pending' COMMENT '简历状态',
  `review_notes` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '审核意见',
  `reviewed_by` bigint NULL DEFAULT NULL COMMENT '审核人',
  `reviewed_at` datetime NULL DEFAULT NULL COMMENT '审核时间',
  `owner_user_id` bigint NULL DEFAULT NULL COMMENT '所属用户ID（学生归属用户）',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_education_level`(`education_level`) USING BTREE,
  INDEX `idx_chinese_level`(`chinese_level`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_owner_user_id`(`owner_user_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE,
  INDEX `idx_create_by`(`create_by`) USING BTREE,
  CONSTRAINT `student_ibfk_1` FOREIGN KEY (`owner_user_id`) REFERENCES `sys_user` (`id`) ON DELETE SET NULL ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '留学生表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of student
-- ----------------------------
INSERT INTO `student` VALUES (1, 0, '阿迪·普拉塔马', 'male', '印度尼西亚', 'adi.pratama@email.com', '+62-812-3456-7890', '北京理工大学', 2020, 2024, 'bachelor', '机械工程', 'intermediate', '希望在中资企业从事机械设计工作，将中国先进的制造技术带回印尼', '8000-12000元/月', 'AutoCAD, SolidWorks, 机械设计, 中文交流', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (2, 0, '莎丽·维贾雅', 'female', '印度尼西亚', 'sari.wijaya@email.com', '+62-813-2345-6789', '上海交通大学', 2019, 2023, 'master', '计算机科学与技术', 'advanced', '希望在互联网公司从事软件开发工作，专注于移动应用开发', '12000-18000元/月', 'Java, Python, Android开发, 数据库设计, 流利中文', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (3, 0, '巴姆邦·苏西洛', 'male', '印度尼西亚', 'bambang.susilo@email.com', '+62-814-3456-7891', '华中科技大学', 2021, 2025, 'bachelor', '电气工程及其自动化', 'intermediate', '希望在电力行业工作，参与印尼的电力基础设施建设', '10000-15000元/月', '电路设计, PLC编程, 电力系统分析, 中文沟通', NULL, 'pending', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (4, 0, '英德拉·萨丽', 'female', '印度尼西亚', 'indira.sari@email.com', '+62-815-4567-8912', '清华大学', 2018, 2022, 'master', '国际经济与贸易', 'advanced', '希望在跨国公司从事国际贸易工作，促进中印尼经贸合作', '15000-20000元/月', '国际贸易实务, 商务谈判, 市场分析, 中英印尼三语流利', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (5, 0, '埃科·布迪', 'male', '印度尼西亚', 'eko.budi@email.com', '+62-816-5678-9123', '同济大学', 2020, 2024, 'bachelor', '土木工程', 'intermediate', '希望在建筑工程公司工作，参与基础设施建设项目', '9000-14000元/月', '结构设计, CAD绘图, 工程测量, 项目管理基础', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (6, 0, '玛雅·萨丽', 'female', '印度尼西亚', 'maya.sari@email.com', '+62-817-6789-1234', '北京中医药大学', 2019, 2024, 'master', '中医学', 'advanced', '希望将中医药知识带回印尼，在当地开设中医诊所', '8000-15000元/月', '中医诊断, 针灸推拿, 中药学, 医患沟通, 中文精通', NULL, 'pending', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (7, 0, '哈桑·巴斯里', 'male', '印度尼西亚', 'hasan.basri@email.com', '+62-818-7891-2345', '大连海事大学', 2021, 2025, 'bachelor', '海洋工程', 'intermediate', '希望在海洋工程领域工作，参与海上基础设施建设', '11000-16000元/月', '海洋工程设计, 海洋环境分析, 船舶结构, 海洋测量', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (8, 0, '克图特·苏阿达纳', 'male', '印度尼西亚', 'ketut.suardana@email.com', '+62-819-8912-3456', '北京第二外国语学院', 2020, 2024, 'bachelor', '旅游管理', 'advanced', '希望在旅游行业工作，促进中印尼旅游文化交流', '7000-12000元/月', '旅游规划, 酒店管理, 导游服务, 文化交流, 多语言能力', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (9, 0, '迪维·安格拉尼', 'female', '印度尼西亚', 'dewi.anggraeni@email.com', '+62-821-9123-4567', '中央财经大学', 2019, 2023, 'master', '金融学', 'advanced', '希望在银行或金融机构工作，专注于国际金融业务', '13000-20000元/月', '金融分析, 风险管理, 投资理财, 金融建模, 中英文流利', NULL, 'pending', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (10, 0, '阿古斯·普拉诺沃', 'male', '印度尼西亚', 'agus.pranowo@email.com', '+62-822-1234-5678', '华南理工大学', 2020, 2024, 'bachelor', '化学工程与工艺', 'intermediate', '希望在化工企业工作，参与石油化工项目建设', '10000-16000元/月', '化工工艺设计, 化学反应工程, 安全工程, 环境保护', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (11, 0, '丽娜·哈蒂', 'female', '印度尼西亚', 'lina.hati@email.com', '+62-823-2345-6789', '北京师范大学', 2021, 2025, 'bachelor', '汉语国际教育', 'native', '希望成为汉语教师，在印尼推广中文教育', '6000-10000元/月', '汉语教学, 跨文化交流, 教育心理学, 课程设计, 中文母语水平', NULL, 'approved', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (12, 0, '里奇·塞蒂亚万', 'male', '印度尼西亚', 'rizky.setiawan@email.com', '+62-824-3456-7890', '西安电子科技大学', 2019, 2023, 'master', '电子信息工程', 'intermediate', '希望在通信设备公司工作，参与5G网络建设', '14000-22000元/月', '通信原理, 信号处理, 嵌入式系统, 5G技术, 英文技术文档', NULL, 'pending', NULL, NULL, NULL, NULL, '2025-08-28 09:39:59', NULL, 1, NULL, 0);
INSERT INTO `student` VALUES (20, 7, '王伟1', 'male', '美国', '402612089@qq.com', '+11231312321', '对方是否', 2000, 2006, 'bachelor', '计算机', 'beginner', '啊实打实大苏打撒旦撒大都市', '8000', '阿达大撒大撒大撒大大', '', 'approved', NULL, 1, '2025-08-30 12:44:51', NULL, '2025-08-30 11:25:45', '2025-08-30 12:27:26', NULL, NULL, 0);

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '配置值',
  `config_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '??????',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '??????',
  `config_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT 'string' COMMENT '??????',
  `is_system` tinyint(1) NOT NULL DEFAULT 0 COMMENT '?????????(0:??1:??',
  `sort` int NULL DEFAULT 0 COMMENT '???',
  `status` int NOT NULL DEFAULT 1 COMMENT '????0:???,1:???)',
  `remark` varchar(1000) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '???',
  `config_desc` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` int NOT NULL DEFAULT 0 COMMENT '??????(0:??1:??',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_config_key`(`config_key`) USING BTREE,
  INDEX `idx_is_deleted`(`is_deleted`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统配置表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_config
-- ----------------------------
INSERT INTO `sys_config` VALUES (1, 'system_name', '中印尼产教融合信息平台', '??????', '??????', 'string', 0, 0, 1, NULL, '系统名称', '2025-08-28 09:39:59', '2025-08-30 19:45:57', 1, 1, 0);
INSERT INTO `sys_config` VALUES (2, 'system_logo', '/images/logo.png', '???Logo', '???Logo', 'string', 0, 0, 1, NULL, '系统Logo', '2025-08-28 09:39:59', '2025-08-30 19:45:57', 1, 1, 0);
INSERT INTO `sys_config` VALUES (3, 'system_copyright', '© 2024 中印尼国际产教融合信息平台 版权所有', '??????', '??????', 'string', 0, 0, 1, NULL, '版权信息', '2025-08-28 09:39:59', '2025-08-30 19:45:57', 1, 1, 0);
INSERT INTO `sys_config` VALUES (4, 'contact_email', 'contac1t@example.com', '??????', '??????', 'string', 0, 0, 1, NULL, '联系邮箱', '2025-08-28 09:39:59', '2025-08-30 19:45:57', 1, 1, 0);
INSERT INTO `sys_config` VALUES (5, 'contact_phone', '+86 10 12345678', '??????', '??????', 'string', 0, 0, 1, NULL, '联系电话', '2025-08-28 09:39:59', '2025-08-30 19:45:57', 1, 1, 0);
INSERT INTO `sys_config` VALUES (6, 'contact_address', '湖北省武汉市洪山区花山街道花城大道软件新城2期b13栋', '联系地址', '联系地址', 'string', 0, 0, 1, NULL, '联系地址', '2025-08-30 17:57:46', '2025-08-30 19:45:57', 1, 1, 0);
INSERT INTO `sys_config` VALUES (7, 'site_description', 'Bridge for China-Indonesia Education Cooperation', 'Site Description', 'Website description', 'string', 1, 2, 1, NULL, 'Website description', '2025-08-30 18:32:36', '2025-08-30 19:45:57', 1, 1, 0);

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` bigint NULL DEFAULT NULL COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '用户名',
  `operation` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '操作内容',
  `method` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '请求方法',
  `params` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '请求参数',
  `time` bigint NULL DEFAULT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '系统日志表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_log
-- ----------------------------

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户名',
  `password` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '密码(BCrypt加密)',
  `real_name` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '真实姓名',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '手机号',
  `user_type` enum('china_university','student','indonesia_university','china_company','super_admin','admin') CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '用户类型',
  `avatar_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像URL',
  `status` tinyint(1) NOT NULL DEFAULT 1 COMMENT '状态(0:禁用,1:启用)',
  `last_login_time` datetime NULL DEFAULT NULL COMMENT '最后登录时间',
  `last_login_ip` varchar(45) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '最后登录IP',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT NULL ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `create_by` bigint NULL DEFAULT NULL COMMENT '创建人',
  `update_by` bigint NULL DEFAULT NULL COMMENT '更新人',
  `is_deleted` tinyint(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否,1:是)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_username`(`username`) USING BTREE,
  UNIQUE INDEX `uk_email`(`email`) USING BTREE,
  UNIQUE INDEX `uk_phone`(`phone`) USING BTREE,
  INDEX `idx_user_type`(`user_type`) USING BTREE,
  INDEX `idx_status`(`status`) USING BTREE,
  INDEX `idx_create_time`(`create_time`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of sys_user
-- ----------------------------
INSERT INTO `sys_user` VALUES (1, 'admin', '$2a$10$pHriphHt5zwHjZ4sudFNw.wNicitaDRVqCpjx.Rx7D4P6nR7eWY8O', '系统管理员', 'admin@example.com', '13800138000', 'super_admin', '/default-avatar.png', 1, NULL, NULL, '2025-08-28 09:39:59', '2025-08-28 10:13:36', 1, NULL, 0);
INSERT INTO `sys_user` VALUES (2, 'lishi', '$2a$10$GuDDG3tT53XrX.0UY2PtfuSjyTqoMrUlkcmOe2/dKXD0aBiWPLRCq', '李氏', '402612089@qq.com', '13971425652', 'indonesia_university', '/default-avatar.png', 1, NULL, NULL, '2025-08-28 09:41:32', '2025-08-28 09:41:32', NULL, NULL, 0);
INSERT INTO `sys_user` VALUES (3, 'admin_demo', '$2a$10$0/cbvZflJrMV7X1rm5p0rujSo114MWbZ2WxAk9O9tw4lxFkVrPWYy', '平台管理员', 'admin@indochina.edu', '13900000002', 'admin', '/default-avatar.png', 1, NULL, NULL, '2025-08-29 23:47:33', '2025-08-30 00:11:16', 1, 1, 0);
INSERT INTO `sys_user` VALUES (4, 'china_university_demo', '$2a$10$0/cbvZflJrMV7X1rm5p0rujSo114MWbZ2WxAk9O9tw4lxFkVrPWYy', '北京大学管理员', 'admin@pku.edu.cn', '13800000001', 'china_university', '/default-avatar.png', 1, NULL, NULL, '2025-08-29 23:47:33', '2025-08-30 00:11:12', 1, 1, 0);
INSERT INTO `sys_user` VALUES (5, 'indonesia_university_demo', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iKXIGkqg8fm/fJjYJvDNDmndmi7W', 'Universitas Indonesia Admin', 'admin@ui.ac.id', '13700000001', 'indonesia_university', '/default-avatar.png', 1, NULL, NULL, '2025-08-29 23:47:33', '2025-08-29 23:47:33', 1, 1, 0);
INSERT INTO `sys_user` VALUES (6, 'china_company_demo', '$2a$10$0/cbvZflJrMV7X1rm5p0rujSo114MWbZ2WxAk9O9tw4lxFkVrPWYy', '华为技术有限公司HR', 'hr@huawei.com', '13600000001', 'china_company', '/default-avatar.png', 1, NULL, NULL, '2025-08-29 23:47:33', '2025-08-30 00:11:10', 1, 1, 0);
INSERT INTO `sys_user` VALUES (7, 'student_demo', '$2a$10$0/cbvZflJrMV7X1rm5p0rujSo114MWbZ2WxAk9O9tw4lxFkVrPWYy', '李明华', 'liminghua@student.edu', '13800138001', 'student', '/default-avatar.png', 1, NULL, NULL, '2025-08-29 23:47:33', '2025-08-30 00:06:36', 1, 1, 0);

SET FOREIGN_KEY_CHECKS = 1;
