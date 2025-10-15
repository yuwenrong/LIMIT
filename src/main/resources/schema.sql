-- 规则组表
CREATE TABLE IF NOT EXISTS rule_group (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    group_name VARCHAR(100) NOT NULL COMMENT '规则组名称',
    description VARCHAR(500) COMMENT '规则组描述',
    group_type TINYINT DEFAULT 1 COMMENT '组类型: 1-独立规则 2-组合规则',
    logic_type TINYINT DEFAULT 1 COMMENT '逻辑类型: 1-AND 2-OR 3-复杂逻辑',
    condition_expression TEXT COMMENT '条件表达式',
    priority INT DEFAULT 10 COMMENT '优先级，数值越小优先级越高',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_priority_status (priority, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='规则组表';

-- 限购规则表
CREATE TABLE IF NOT EXISTS purchase_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    rule_type TINYINT NOT NULL COMMENT '规则类型: 1-用户维度 2-商品维度 3-时间维度 4-订单维度',
    sub_type TINYINT NOT NULL COMMENT '子类型: 1-单用户限购 2-新老用户 3-单品限购 4-品类限购 5-时间段限购 6-单订单限购 7-多订单累计',
    limit_quantity INT NOT NULL COMMENT '限购数量',
    target_value VARCHAR(200) COMMENT '目标值: 用户ID、商品ID、品类ID等',
    start_time DATETIME NOT NULL COMMENT '规则生效时间',
    end_time DATETIME NOT NULL COMMENT '规则失效时间',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    priority INT DEFAULT 10 COMMENT '优先级，数值越小优先级越高',
    group_id BIGINT COMMENT '规则组ID',
    group_logic TINYINT DEFAULT 1 COMMENT '组内逻辑: 1-AND 2-OR',
    match_condition TEXT COMMENT '匹配条件，JSON格式',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_rule_type (rule_type),
    INDEX idx_status_time (status, start_time, end_time),
    INDEX idx_group_id (group_id),
    INDEX idx_priority (priority),
    FOREIGN KEY (group_id) REFERENCES rule_group(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='限购规则表';

-- 购买记录表
CREATE TABLE IF NOT EXISTS purchase_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    product_id VARCHAR(50) NOT NULL COMMENT '商品ID',
    category_id VARCHAR(50) COMMENT '品类ID',
    quantity INT NOT NULL COMMENT '购买数量',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    purchase_time DATETIME NOT NULL COMMENT '购买时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_user_product (user_id, product_id),
    INDEX idx_user_category (user_id, category_id),
    INDEX idx_purchase_time (purchase_time),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='购买记录表';

-- 插入规则组示例数据
INSERT INTO rule_group (group_name, description, group_type, logic_type, priority, status) VALUES
('基础限购规则', '基础的用户和商品限购规则', 1, 1, 5, 1),
('VIP用户特殊规则', 'VIP用户的特殊限购规则', 2, 1, 3, 1),
('组合规则示例', '用户+商品的组合限购规则', 2, 1, 8, 1);

-- 插入示例规则数据
INSERT INTO purchase_rule (rule_name, rule_type, sub_type, limit_quantity, target_value, start_time, end_time, status, priority, group_id, group_logic) VALUES
-- 基础规则（独立）
('单用户限购2件', 1, 1, 2, NULL, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 10, NULL, 1),
('单品限购5件', 2, 3, 5, NULL, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 10, NULL, 1),

-- VIP用户特殊规则组（AND逻辑）
('VIP用户单品限购10件', 2, 3, 10, NULL, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 3, 2, 1),
('VIP用户每日限购20件', 3, 5, 20, NULL, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 3, 2, 1),

-- 组合规则示例（用户+商品特定组合）
('特定用户限购商品A', 1, 1, 1, '1001', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 8, 3, 1),
('商品A特殊限购', 2, 3, 2, 'productA', '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 8, 3, 1),

-- 新老用户差异化规则
('新用户首单限购1件', 1, 2, 1, NULL, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 6, NULL, 1),
('老用户限购3件', 1, 2, 3, NULL, '2025-01-01 00:00:00', '2025-12-31 23:59:59', 1, 6, NULL, 1);