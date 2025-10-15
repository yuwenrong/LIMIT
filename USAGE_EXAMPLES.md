# 规则组合使用示例

## 规则组合场景

### 1. 基础独立规则
```sql
-- 单用户限购2件（独立规则）
INSERT INTO purchase_rule (rule_name, rule_type, sub_type, limit_quantity, group_id) 
VALUES ('单用户限购2件', 1, 1, 2, NULL);
```

### 2. VIP用户特殊规则组（AND逻辑）
```sql
-- VIP规则组（两个规则必须同时满足）
INSERT INTO rule_group (group_name, logic_type) VALUES ('VIP用户特殊规则', 1); -- AND逻辑

-- VIP用户单品限购10件 + VIP用户每日限购20件
INSERT INTO purchase_rule (rule_name, rule_type, sub_type, limit_quantity, group_id, group_logic) 
VALUES 
('VIP用户单品限购10件', 2, 3, 10, 2, 1),
('VIP用户每日限购20件', 3, 5, 20, 2, 1);
```

### 3. 用户+商品组合规则
```sql
-- 特定用户(1001)购买商品A的特殊限制
INSERT INTO rule_group (group_name, logic_type) VALUES ('用户商品组合规则', 1);

-- 用户1001限购商品A 1件 + 商品A特殊限购2件
INSERT INTO purchase_rule (rule_name, rule_type, sub_type, limit_quantity, target_value, group_id, group_logic) 
VALUES 
('特定用户限购商品A', 1, 1, 1, '1001', 3, 1),
('商品A特殊限购', 2, 3, 2, 'productA', 3, 1);
```

## API调用示例

### 基础校验
```bash
# 普通用户购买商品A
curl -X POST "http://localhost:8080/api/v2/purchase/check?userId=1002&productId=productA&categoryId=category1&quantity=1"

# VIP用户购买商品A  
curl -X POST "http://localhost:8080/api/v2/purchase/check?userId=1001&productId=productA&categoryId=category1&quantity=1&userLevel=VIP"
```

### 新老用户差异化
```bash
# 新用户首单
curl -X POST "http://localhost:8080/api/v2/purchase/check?userId=1003&productId=productB&categoryId=category1&quantity=1&isNewUser=true"

# 老用户购买
curl -X POST "http://localhost:8080/api/v2/purchase/check?userId=1004&productId=productB&categoryId=category1&quantity=2&isNewUser=false"
```

## 规则优先级说明

1. **高优先级规则组** (priority ≤ 5): 校验失败立即返回
2. **普通优先级规则** (priority 6-9): 按顺序校验
3. **基础规则** (priority ≥ 10): 最后校验

## 组合逻辑类型

- **AND逻辑** (group_logic=1): 组内所有规则必须全部通过
- **OR逻辑** (group_logic=2): 组内任意规则通过即可

## 匹配条件扩展

支持通过 `match_condition` 字段实现复杂条件匹配：

```json
{
  "userLevel": ["VIP", "SVIP"],
  "productCategory": ["3C", "家电"],
  "timeRange": {"start": "09:00", "end": "18:00"},
  "purchaseCount": {"min": 0, "max": 100}
}
```

## 典型业务场景

### 场景1：秒杀活动
- 规则组：每个用户限购1件 + 活动期间限购
- 逻辑：AND（必须同时满足）
- 优先级：高（秒杀活动规则优先）

### 场景2：会员特权  
- 规则组：会员专享商品 + 会员更高限购额度
- 逻辑：AND（会员身份+商品限制）
- 匹配条件：userLevel = "VIP"

### 场景3：新用户优惠
- 规则组：新用户首单优惠 + 特定商品限制
- 逻辑：AND（新用户+商品限制）
- 匹配条件：isNewUser = true