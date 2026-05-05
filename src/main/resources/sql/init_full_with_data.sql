-- ==========================================
-- 1. 初始化表结构 (若存在则删除重建)
-- ==========================================

-- ----------------------------
-- Table structure for payment
-- ----------------------------
DROP TABLE IF EXISTS `payment`;
CREATE TABLE `payment` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '患者姓名',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `amount` decimal(10,2) NOT NULL COMMENT '金额',
  `status` varchar(20) DEFAULT 'UNPAID' COMMENT '支付状态: UNPAID(待支付), PAID(已支付)',
  `description` varchar(255) DEFAULT NULL COMMENT '费用描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '账单创建时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ----------------------------
-- Table structure for prescription
-- ----------------------------
DROP TABLE IF EXISTS `prescription`;
CREATE TABLE `prescription` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '患者姓名',
  `id_card` varchar(20) DEFAULT NULL COMMENT '身份证号',
  `diagnosis` varchar(255) DEFAULT NULL COMMENT '诊断结果',
  `medicine` varchar(255) NOT NULL COMMENT '药品名称',
  `dosage` varchar(100) DEFAULT NULL COMMENT '用法用量',
  `status` varchar(20) DEFAULT 'PENDING' COMMENT '状态: PENDING(待取药), TAKEN(已取药)',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '开方时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='处方记录表';

-- ==========================================
-- 2. 插入测试数据 (Mock Data)
-- ==========================================

-- 插入一条【待支付】的账单数据
INSERT INTO `payment` (`username`, `id_card`, `amount`, `status`, `description`, `create_time`) 
VALUES ('张三', '110101199003071234', 150.00, 'UNPAID', '挂号费+检查费', NOW());

-- 插入一条【已支付】的账单数据 (用于测试查询已支付状态)
INSERT INTO `payment` (`username`, `id_card`, `amount`, `status`, `description`, `create_time`) 
VALUES ('李四', '110101199205085678', 50.00, 'PAID', '挂号费', DATE_SUB(NOW(), INTERVAL 1 DAY));


-- 插入一条【待取药】的处方数据
INSERT INTO `prescription` (`username`, `id_card`, `diagnosis`, `medicine`, `dosage`, `status`, `create_time`) 
VALUES ('张三', '110101199003071234', '上呼吸道感染', '阿莫西林胶囊', '每日3次，每次2粒', 'PENDING', NOW());

-- 插入一条【已取药】的处方数据
INSERT INTO `prescription` (`username`, `id_card`, `diagnosis`, `medicine`, `dosage`, `status`, `create_time`) 
VALUES ('李四', '110101199205085678', '轻微擦伤', '碘伏消毒液', '外用，每日涂抹患处', 'TAKEN', DATE_SUB(NOW(), INTERVAL 1 DAY));
