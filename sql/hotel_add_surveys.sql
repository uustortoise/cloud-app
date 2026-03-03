SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for h_surveys
-- ----------------------------
DROP TABLE IF EXISTS `h_surveys`;
CREATE TABLE `h_surveys` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '问卷ID',
  `survey_name` varchar(255) NOT NULL COMMENT '问卷名称',
  `description` text DEFAULT NULL COMMENT '问卷描述',
  `created_at` datetime DEFAULT current_timestamp() COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ----------------------------
-- Records of h_surveys
-- ----------------------------
BEGIN;
INSERT INTO `h_surveys` (`id`, `survey_name`, `description`, `created_at`) VALUES (1, '个人资料', '用户基本信息', '2024-08-22 14:20:45');
INSERT INTO `h_surveys` (`id`, `survey_name`, `description`, `created_at`) VALUES (2, '问卷1', NULL, '2024-08-22 14:20:45');
INSERT INTO `h_surveys` (`id`, `survey_name`, `description`, `created_at`) VALUES (3, '问卷2', '视力相关', '2024-08-22 14:20:45');
INSERT INTO `h_surveys` (`id`, `survey_name`, `description`, `created_at`) VALUES (4, '问卷3', 'AD8', '2024-08-22 14:20:45');
INSERT INTO `h_surveys` (`id`, `survey_name`, `description`, `created_at`) VALUES (5, '问卷4', 'SPPB', '2024-08-22 14:20:45');
INSERT INTO `h_surveys` (`id`, `survey_name`, `description`, `created_at`) VALUES (6, '问卷5', 'MNA-SF', '2024-08-22 14:20:45');
INSERT INTO `h_surveys` (`id`, `survey_name`, `description`, `created_at`) VALUES (7, '问卷6', 'GDS-15', '2024-08-22 14:20:45');
COMMIT;

-- ----------------------------
-- Table structure for h_surveys_answer
-- ----------------------------
DROP TABLE IF EXISTS `h_surveys_answer`;
CREATE TABLE `h_surveys_answer` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '问卷答案ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `survey_id` int(11) NOT NULL COMMENT '问卷ID',
  `question_id` int(11) NOT NULL COMMENT '问卷问题ID',
  `key` int(11) DEFAULT NULL COMMENT '问卷选项key',
  `value` varchar(255) DEFAULT NULL COMMENT '问卷输入内容',
  `created_at` datetime DEFAULT current_timestamp() COMMENT '答案创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ----------------------------
-- Records of h_surveys_answer
-- ----------------------------
BEGIN;
COMMIT;

-- ----------------------------
-- Table structure for h_surveys_question
-- ----------------------------
DROP TABLE IF EXISTS `h_surveys_question`;
CREATE TABLE `h_surveys_question` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '问卷问题ID',
  `survey_id` int(11) NOT NULL COMMENT '问卷ID',
  `description` text NOT NULL COMMENT '问卷问题描述',
  `created_at` datetime DEFAULT current_timestamp() COMMENT '问卷问题创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=67 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

-- ----------------------------
-- Records of h_surveys_question
-- ----------------------------
BEGIN;
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (1, 1, '中文姓名', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (2, 1, '英文姓名', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (3, 1, '性别', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (4, 1, '出生年月日', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (5, 1, '身份證號碼', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (6, 1, '個案編號', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (7, 1, '居住情況', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (8, 1, '病人聯絡電話', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (9, 1, '地址', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (10, 1, '經濟來源', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (11, 1, '與案主關係', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (12, 1, '照顧者/監護人姓名', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (13, 1, '照顧者/監護人聯絡電話', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (14, 1, '共同付款級別', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (15, 1, '活動能力', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (16, 1, '需輔助器具', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (17, 1, '健康狀況', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (18, 2, '請給長者重複並記住，在第3题後，讓長者輸入/讀。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (19, 2, '請輸入或說出 今天的日期 (含年、月、日)', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (20, 2, '請輸入或說出 家的地址', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (21, 2, '請輸入或說出一開始的3項物品', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (22, 2, '椅子起身測試: 雙手抱胸，建續起立坐下5次', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (23, 2, '過去三個月，您的體重是否在無意中減輕了3公斤以上?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (24, 2, '過去三個月，您是否曾經食慾不振 ?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (25, 2, '過去兩週，您是否常感到厭煩、心煩，或沒有希望?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (26, 2, '過去兩週，您是否減少很多的活動和興趣的事 ?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (27, 3, '眼睛保持30厘米的距離，蓋住一隻眼，用另一隻眼看圖片中心黑色的點。{#0!}', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (28, 3, '找一下這張圖裡的數字，你看到了什麼數字？{#0!}', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (29, 3, '不要配帶眼鏡, 看這張條紋圖{#0!}', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (30, 4, '判斷力上的困難:例如落入圈套或騙局等財務上不好的決定，或買了對受禮者不合宜的禮物。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (31, 4, '對活動和嗜好的興趣降低。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (32, 4, '重複相同問題、故事和陳述。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (33, 4, '在學習如何使用工具、設備和小器具上有困難。例如:電視、音響、冷氣、洗衣機、熱水爐、微波爐、遙控器。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (34, 4, '忘記正確的月份和年份。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (35, 4, '處理複雜的財物上有困難。例如:個人或家庭的收支平衡、所得税、繳費單。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (36, 4, '記住約會的時間有困難。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (37, 4, '有持續的思考和記憶方面的問題。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (38, 5, '並排站立10秒。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (39, 5, '半並排站立10秒。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (40, 5, '直線站立10秒', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (41, 5, '測量走三公尺的時間。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (42, 5, '連續起立坐下五次的時間。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (43, 6, '過去三個月内有沒有因為食悠不振、消化問题、咀或吞困難而减少食量?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (44, 6, '過去三個月内體重下降的情况', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (45, 6, '活動能力', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (46, 6, '過去三個月内有沒有受到心理創傷或患上急性疾病?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (47, 6, '精神心理問題。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (48, 6, '请输入身高(单位m)', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (49, 6, '请输入体重(单位kg)', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (50, 7, '請回想在過去一星期內，曾否有以下感受，若有請選是，沒有則選否。', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (51, 7, '你基本上對自己的生活感到滿意嗎?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (52, 7, '你是否已放棄了很多以往的活動和嗜好?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (53, 7, '你是否覺得生活空虛?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (54, 7, '你是否常常感到煩悶?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (55, 7, '你是否常常感到心情愉快呢?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (56, 7, '你是否害怕將會有不好的事情發生在你身上呢?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (57, 7, '你是否大部分時間感到快樂呢?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (58, 7, '你是否常常感到無助? (即是沒有人能幫自己)?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (59, 7, '你是否寧願晚上留在家，而不愛出外做些有新意的事情? (譬如:去海洋公園或大會堂看表演)', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (60, 7, '你是否覺得你比大多數人有多些記憶的問題呢?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (61, 7, '你認為現在活著是一件好事嗎?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (62, 7, '你是否覺得自己現在是一無是處呢?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (63, 7, '你是否感到精力充足?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (64, 7, '你是否覺得自己的處境無望?', '2024-08-22 14:20:45');
INSERT INTO `h_surveys_question` (`id`, `survey_id`, `description`, `created_at`) VALUES (65, 7, '你覺得大部分人的境況比自己好嗎?', '2024-08-22 14:20:45');
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
