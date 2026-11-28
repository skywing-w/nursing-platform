-- ----------------------------------------------------------------------------
-- 护理平台 · AI 助手与配套业务表
-- 执行顺序：先执行本脚本，再启动后端
-- 说明：
--   1. 前三张 ai_* 表供 AI 助手使用（会话、消息、知识库切片）
--   2. 后三张 elder_* / alert_* / health_* 表原此前端有页面、后端无表，
--      本脚本按前端字段补齐，同时为 AI 的 ToolCalling 提供可查的数据源
--   3. 表名不带 t_ 前缀，与库内既有 nursing_plan / nursing_project 风格保持一致
-- ----------------------------------------------------------------------------

SET NAMES utf8mb4;

-- ----------------------------
-- 1. AI 会话表
-- ----------------------------
DROP TABLE IF EXISTS `ai_conversation`;
CREATE TABLE `ai_conversation` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `conversation_id` varchar(64)  NOT NULL COMMENT '会话号，对外暴露，前端持有',
  `user_id`         bigint       DEFAULT NULL COMMENT '所属用户ID（sys_user.id）',
  `user_name`       varchar(64)  DEFAULT NULL COMMENT '所属用户名，冗余便于排查',
  `title`           varchar(120) DEFAULT NULL COMMENT '会话标题，取首条提问前 20 字',
  `message_count`   int          NOT NULL DEFAULT 0 COMMENT '消息条数',
  `create_time`     datetime     DEFAULT NULL COMMENT '创建时间',
  `update_time`     datetime     DEFAULT NULL COMMENT '最后活跃时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_conversation_id` (`conversation_id`),
  KEY `idx_user_update` (`user_id`, `update_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 会话';

-- ----------------------------
-- 2. AI 消息明细表
-- ----------------------------
DROP TABLE IF EXISTS `ai_message`;
CREATE TABLE `ai_message` (
  `id`              bigint      NOT NULL AUTO_INCREMENT COMMENT '主键',
  `conversation_id` varchar(64) NOT NULL COMMENT '所属会话号',
  `role`            varchar(16) NOT NULL COMMENT '角色：user / assistant / tool / system',
  `content`         text        COMMENT '消息内容',
  `cost_ms`         int         DEFAULT NULL COMMENT '本轮模型调用耗时(ms)',
  `prompt_tokens`   int         DEFAULT NULL COMMENT '输入 token',
  `output_tokens`   int         DEFAULT NULL COMMENT '输出 token',
  `create_time`     datetime    DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_conversation_id` (`conversation_id`, `id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 消息明细';

-- ----------------------------
-- 3. AI 知识库切片表（RAG 用）
-- ----------------------------
DROP TABLE IF EXISTS `ai_knowledge_chunk`;
CREATE TABLE `ai_knowledge_chunk` (
  `id`              bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `category`        varchar(32)  DEFAULT NULL COMMENT '分类：护理分级/护理项目/操作规范/安全制度',
  `title`           varchar(120) DEFAULT NULL COMMENT '切片标题',
  `content`         text         NOT NULL COMMENT '切片正文',
  `embedding_state` tinyint      NOT NULL DEFAULT 0 COMMENT '0 待向量化 1 已向量化',
  `create_time`     datetime     DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_state` (`embedding_state`),
  KEY `idx_category` (`category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI 知识库切片';

-- ----------------------------
-- 4. 老人档案表（前端 oldPeople 页面此前无后端）
--    注：前端该页是「楼层-房间-床位」可视化，床位维度用 floor_no/room_no/bed_no 三个文本字段承载，
--       不建独立床位表，避免一次性铺开过多表结构
-- ----------------------------
DROP TABLE IF EXISTS `elder_info`;
CREATE TABLE `elder_info` (
  `id`                 bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `elder_name`         varchar(32)  NOT NULL COMMENT '老人姓名',
  `id_card`            varchar(18)  DEFAULT NULL COMMENT '身份证号',
  `gender`             char(1)      DEFAULT NULL COMMENT '性别：0男 1女',
  `birth_date`         date         DEFAULT NULL COMMENT '出生日期',
  `age`                int          DEFAULT NULL COMMENT '年龄（冗余，便于查询）',
  `phone`              varchar(20)  DEFAULT NULL COMMENT '联系电话',
  `floor_no`           varchar(16)  DEFAULT NULL COMMENT '楼层',
  `room_no`            varchar(16)  DEFAULT NULL COMMENT '房间号',
  `bed_no`             varchar(16)  DEFAULT NULL COMMENT '床位号',
  `check_in_status`    varchar(16)  DEFAULT '已入住' COMMENT '入住情况：已入住/已退住/待入住',
  `check_in_date`      date         DEFAULT NULL COMMENT '入住日期',
  `nursing_level_id`   bigint       DEFAULT NULL COMMENT '护理等级ID（nursing_level.id）',
  `nursing_level_name` varchar(64)  DEFAULT NULL COMMENT '护理等级名称（冗余，便于查询与展示）',
  `health_note`        varchar(500) DEFAULT NULL COMMENT '健康状况备注：既往病史、过敏、忌口等',
  `guardian_name`      varchar(32)  DEFAULT NULL COMMENT '监护人姓名',
  `guardian_phone`     varchar(20)  DEFAULT NULL COMMENT '监护人电话',
  `create_time`        datetime     DEFAULT NULL COMMENT '创建时间',
  `update_time`        datetime     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_id_card` (`id_card`),
  KEY `idx_name` (`elder_name`),
  KEY `idx_level` (`nursing_level_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='老人档案';

-- ----------------------------
-- 5. 告警记录表（前端 alertData 页面此前无后端）
-- ----------------------------
DROP TABLE IF EXISTS `alert_record`;
CREATE TABLE `alert_record` (
  `id`                bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `elder_id`          bigint       DEFAULT NULL COMMENT '关联老人ID',
  `elder_name`        varchar(32)  DEFAULT NULL COMMENT '老人姓名（冗余）',
  `device_name`       varchar(64)  DEFAULT NULL COMMENT '设备名称',
  `product_name`      varchar(64)  DEFAULT NULL COMMENT '所属产品',
  `type`              varchar(32)  DEFAULT NULL COMMENT '报警数据类型：心率/血压/跌倒/离床/呼叫',
  `alert_reason`      varchar(200) DEFAULT NULL COMMENT '报警规则/报警原因',
  `data_value`        varchar(32)  DEFAULT NULL COMMENT '触发时的数据值',
  `time_data`         datetime     DEFAULT NULL COMMENT '报警时间',
  `status`            tinyint      NOT NULL DEFAULT 0 COMMENT '状态：0 未处理 1 已处理 2 已忽略',
  `processor_name`    varchar(64)  DEFAULT NULL COMMENT '处理人',
  `processing_time`   datetime     DEFAULT NULL COMMENT '处理时间',
  `processing_result` varchar(200) DEFAULT NULL COMMENT '处理结果',
  `remark`            varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time`       datetime     DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_elder_time` (`elder_id`, `time_data`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备告警记录';

-- ----------------------------
-- 6. 健康评估表（前端 healthAssessment 页面此前无后端）
-- ----------------------------
DROP TABLE IF EXISTS `health_assessment`;
CREATE TABLE `health_assessment` (
  `id`                     bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
  `elder_id`               bigint       DEFAULT NULL COMMENT '关联老人ID',
  `elder_name`             varchar(32)  DEFAULT NULL COMMENT '老人姓名',
  `id_card`                varchar(18)  DEFAULT NULL COMMENT '老人身份证号',
  `health_score`           int          DEFAULT NULL COMMENT '健康评分（0-100）',
  `evaluation_progress`    varchar(32)  DEFAULT NULL COMMENT '评估进度：未开始/进行中/已完成',
  `core_suggestion`        varchar(500) DEFAULT NULL COMMENT '核心建议',
  `nursing_level_name`     varchar(64)  DEFAULT NULL COMMENT '推荐护理等级',
  `physical_exam_institution` varchar(120) DEFAULT NULL COMMENT '体检单位',
  `physical_report_url`    varchar(300) DEFAULT NULL COMMENT '体检报告地址',
  `check_in_status`        varchar(16)  DEFAULT NULL COMMENT '入住情况',
  `create_time`            datetime     DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_elder` (`elder_id`),
  KEY `idx_id_card` (`id_card`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='健康评估';

-- ============================================================================
-- 初始化数据（供 AI 工具查询演示；生产环境请删除本段）
-- ============================================================================

INSERT INTO `elder_info`
(`elder_name`,`id_card`,`gender`,`birth_date`,`age`,`phone`,`floor_no`,`room_no`,`bed_no`,
 `check_in_status`,`check_in_date`,`nursing_level_name`,`health_note`,`guardian_name`,`guardian_phone`,`create_time`,`update_time`)
VALUES
('张秀兰','410701194203150021','1','1942-03-15',84,'13900001111','2F','201','1',
 '已入住','2025-03-01','三级护理','高血压病史 12 年，每日服氨氯地平；对青霉素过敏；忌高盐饮食','张建国','13900002222',NOW(),NOW()),
('李长顺','410701193908070033','0','1939-08-07',87,'13900003333','2F','202','2',
 '已入住','2024-11-20','二级护理','2 型糖尿病，餐前需测血糖；轻度认知障碍，需防走失','李梅','13900004444',NOW(),NOW()),
('王桂英','410701194511230044','1','1945-11-23',80,'13900005555','3F','305','1',
 '已入住','2025-06-12','一级护理','右髋关节置换术后恢复期，需辅助行走；无药物过敏史','王强','13900006666',NOW(),NOW()),
('赵德海','410701194004180055','0','1940-04-18',86,'13900007777','3F','306','2',
 '待入住',NULL,'二级护理','冠心病，长期服用阿司匹林；夜间易起夜，需床边护栏','赵丽','13900008888',NOW(),NOW());

INSERT INTO `alert_record`
(`elder_id`,`elder_name`,`device_name`,`product_name`,`type`,`alert_reason`,`data_value`,`time_data`,`status`,`processor_name`,`processing_time`,`processing_result`,`remark`,`create_time`)
VALUES
(2,'李长顺','智能床垫 A-02','智能床垫','离床','夜间离床超过 15 分钟未返回','离床 18 分钟','2026-11-25 02:14:00',1,'护理员-刘敏','2026-11-25 02:26:00','已协助返回床位，生命体征正常','老人起夜后迷路，已加装床边护栏',NOW()),
(1,'张秀兰','血压计 B-01','健康监测','血压','收缩压超过 160 mmHg','168/95','2026-11-26 08:30:00',1,'护理员-刘敏','2026-11-26 08:45:00','已联系家属并调整用药时间','复测 152/90',NOW()),
(3,'王桂英','呼叫器 C-03','紧急呼叫','呼叫','床边呼叫按钮触发','持续 45 秒','2026-11-27 14:20:00',1,'护理员-陈刚','2026-11-27 14:21:00','协助如厕，无异常','',NOW()),
(2,'李长顺','智能床垫 A-02','智能床垫','心率','静息心率低于 50 次/分','46 次/分','2026-11-27 23:40:00',0,NULL,NULL,NULL,'需复测确认',NOW()),
(4,'赵德海','血压计 B-02','健康监测','血压','收缩压超过 170 mmHg','175/100','2026-11-28 09:10:00',0,NULL,NULL,NULL,'待入住老人，已通知家属',NOW());

INSERT INTO `health_assessment`
(`elder_id`,`elder_name`,`id_card`,`health_score`,`evaluation_progress`,`core_suggestion`,`nursing_level_name`,`physical_exam_institution`,`physical_report_url`,`check_in_status`,`create_time`)
VALUES
(1,'张秀兰','410701194203150021',72,'已完成','血压控制不稳定，建议每日固定时段测量并记录；饮食低盐，每日钠摄入控制在 5g 以内','三级护理','市第一人民医院','/profile/report/zhang.pdf','已入住',NOW()),
(2,'李长顺','410701193908070033',58,'已完成','血糖波动较大，建议餐前监测并调整胰岛素用量；认知功能下降，建议增加防走失措施与日常陪伴','二级护理','市第二人民医院','/profile/report/li.pdf','已入住',NOW()),
(3,'王桂英','410701194511230044',81,'进行中','术后恢复良好，建议继续每日两次辅助行走训练，逐步减少助行器依赖','一级护理','市中医院',NULL,'已入住',NOW());

-- 知识库初始切片：护理分级与常见照护规范
INSERT INTO `ai_knowledge_chunk` (`category`,`title`,`content`,`embedding_state`,`create_time`) VALUES
('护理分级','一级护理适用对象与服务内容','一级护理适用于生活完全不能自理、病情较重或术后恢复期的老人。服务内容包括：每日整理床单位、协助翻身叩背每 2 小时一次、协助进餐与服药、每日测量体温脉搏呼吸、观察病情变化并记录、按医嘱进行康复训练。护理员每 1 小时巡视一次。',0,NOW()),
('护理分级','二级护理适用对象与服务内容','二级护理适用于生活部分自理、病情稳定的老人。服务内容包括：协助洗漱与更衣、协助如厕、每周测量体重、每日测量血压一次、提醒按时服药、指导康复锻炼。护理员每 2 小时巡视一次。',0,NOW()),
('护理分级','三级护理适用对象与服务内容','三级护理适用于生活基本自理、病情稳定的老人。服务内容包括：每日清扫房间、更换床品每周一次、督促个人卫生、组织参加文娱活动、每日测量血压。护理员每 3 小时巡视一次。',0,NOW()),
('操作规范','压疮预防与翻身规范','长期卧床老人需每 2 小时翻身一次，翻身时避免拖、拉、拽。骨突部位（骶尾、足跟、肩胛、髋部）使用减压垫保护。每日检查皮肤是否有发红、破损，发现一期压疮（局部发红压之不褪色）应立即上报并按医嘱处理，禁止按摩发红部位。',0,NOW()),
('操作规范','跌倒风险防范','对高龄、服用降压药或镇静药、有跌倒史的老人，床头挂防跌倒标识。房间保持地面干燥、夜间开地灯、床边加护栏。老人起身遵循「三个 30 秒」：醒后躺 30 秒、坐起 30 秒、床边坐 30 秒再站立。',0,NOW()),
('操作规范','进食与噎呛防范','进食时保持坐位或半卧位，头部略前倾。对吞咽功能下降的老人，食物应做成糊状或软烂状，避免干硬、粘性大的食物。进食过程中不催促、不交谈。出现呛咳立即停止进食，采用海姆立克法急救并呼叫医护。',0,NOW()),
('安全制度','用药管理与三查七对','发药前查对床号、姓名、药名、剂量、浓度、时间、用法。口服药需看服到口，确认咽下再离开。发现药物过期、变色、标签不清一律停用并上报。老人自备药品须登记并由护理站统一保管。',0,NOW()),
('安全制度','走失防范与应急处置','对认知障碍老人，入口处设置门禁与警示，佩戴定位手环。发现走失后 10 分钟内启动应急预案：调取监控、封锁出入口、通知家属与院方负责人，同时向属地派出所报备。',0,NOW()),
('常见问题','老人血压突然升高怎么处理','首先让老人安静平卧休息 10 分钟后复测；若收缩压持续高于 180 mmHg 或伴头痛、呕吐、意识改变、肢体无力，立即呼叫医护并准备送医。不要自行加服降压药。记录测量时间、数值与伴随症状，事后补录告警记录。',0,NOW()),
('常见问题','老人夜间频繁起夜如何照护','评估是否与饮水时间、利尿剂服用时间、前列腺问题相关，建议睡前 2 小时限制饮水并将利尿剂调整至上午服用。床旁设置夜灯与便器，床加护栏。连续多晚起夜超过 3 次需上报医护评估。',0,NOW());
