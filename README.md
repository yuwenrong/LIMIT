# 限购系统

基于Spring Boot + Redis + MyBatis + Easy Rules的分布式限购系统，支持多种维度的限购规则和复杂的规则组合。

## 功能特性

### 支持的维度
- **用户维度**：单用户限购、新/老用户差异化限购
- **商品维度**：单品限购、品类限购
- **时间维度**：时间段限购（每日限购、活动期间限购）
- **订单维度**：单订单限购、多订单累计限购

### 规则组合能力
- **AND/OR逻辑**：支持规则间的逻辑组合
- **规则组管理**：灵活的规则分组和优先级控制
- **条件规则**：根据上下文动态选择执行规则
- **优先级系统**：高优先级规则失败立即返回

### 技术架构
- **规则管理模块**：Spring Boot + MyBatis
- **规则引擎模块**：Easy Rules（声明式规则定义）
- **限购校验模块**：核心校验逻辑 + 规则引擎
- **计数存储**：Redis（高效计数 + 过期时间）
- **分布式锁**：Redisson（RLock）
- **缓存层**：Redis + Caffeine（本地缓存）

## 系统架构

### 三层规则引擎架构

1. **基础限购系统** (传统实现)
   - 规则CRUD管理
   - 基本的维度校验
   - Redis计数和分布式锁

2. **规则组合优化** (增强功能)
   - 规则组概念
   - AND/OR逻辑支持
   - 优先级管理系统

3. **Easy Rules引擎** (企业级规则引擎)
   - 声明式规则定义
   - 复杂的规则组合逻辑
   - MVEL表达式支持
   - 多种规则引擎配置

## 快速开始

### 环境要求
- JDK 17+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 数据库配置
1. 创建数据库 `limit_db`
2. 执行 `src/main/resources/schema.sql`

### 配置文件
修改 `src/main/resources/application.properties`：
```properties
# Redis配置
spring.data.redis.host=localhost
spring.data.redis.port=6379

# 数据库配置
spring.datasource.url=jdbc:mysql://localhost:3306/limit_db
spring.datasource.username=root
spring.datasource.password=123456

# Easy Rules配置
easy-rules.engine.mode=default
```

### 启动应用
```bash
mvn spring-boot:run
```

## API接口

### 基础API (传统实现)
- `POST /api/rules` - 创建限购规则
- `PUT /api/rules/{id}` - 更新限购规则
- `DELETE /api/rules/{id}` - 删除限购规则
- `GET /api/rules` - 获取生效规则
- `GET /api/rules/{id}` - 获取规则详情
- `POST /api/purchase/check` - 校验购买限制
- `POST /api/purchase` - 执行购买操作

### 规则组管理API
- `POST /api/rule-groups` - 创建规则组
- `PUT /api/rule-groups/{id}` - 更新规则组
- `DELETE /api/rule-groups/{id}` - 删除规则组
- `GET /api/rule-groups` - 获取规则组列表

### 规则引擎API (Easy Rules)
- `POST /api/rule-engine/check` - 使用规则引擎校验
- `POST /api/rule-engine/complex-check` - 复杂条件校验
- `POST /api/v2/purchase/check` - 增强版购买校验

## 使用示例

### 基础限购规则
```bash
# 创建基础限购规则
curl -X POST http://localhost:8080/api/rules \
  -H "Content-Type: application/json" \
  -d '{
    "ruleName": "单用户限购2件",
    "ruleType": 1,
    "subType": 1,
    "limitQuantity": 2,
    "startTime": "2025-01-01T00:00:00",
    "endTime": "2025-12-31T23:59:59",
    "status": 1
  }'

# 基础购买校验
curl -X POST "http://localhost:8080/api/purchase/check?userId=1&productId=product001&categoryId=category001&quantity=1"
```

### 规则组合示例
```bash
# 创建规则组
curl -X POST http://localhost:8080/api/rule-groups \
  -H "Content-Type: application/json" \
  -d '{
    "groupName": "VIP用户规则组",
    "description": "VIP用户的特殊限购规则",
    "groupType": 2,
    "logicType": 1,
    "priority": 3,
    "status": 1
  }'

# 创建组合规则
curl -X POST http://localhost:8080/api/rules \
  -H "Content-Type: application/json" \
  -d '{
    "ruleName": "VIP用户单品限购",
    "ruleType": 2,
    "subType": 3,
    "limitQuantity": 10,
    "groupId": 2,
    "groupLogic": 1,
    "priority": 3,
    "startTime": "2025-01-01T00:00:00",
    "endTime": "2025-12-31T23:59:59",
    "status": 1
  }'
```

### 规则引擎使用
```bash
# 使用规则引擎校验
curl -X POST "http://localhost:8080/api/rule-engine/check?userId=1001&productId=productA&categoryId=category1&quantity=1&userLevel=VIP"

# 复杂条件校验
curl -X POST http://localhost:8080/api/rule-engine/complex-check \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1001,
    "productId": "product_seckill",
    "categoryId": "category_seckill",
    "quantity": 1,
    "context": {
      "activityId": "seckill_2025",
      "userLevel": "VIP",
      "isNewUser": false
    }
  }'
```

## 核心特性

### 三层架构优势
1. **兼容性**：保留传统实现，平滑升级
2. **灵活性**：规则组合满足复杂业务需求
3. **企业级**：Easy Rules提供完整的规则引擎能力

### 规则引擎特性
- **声明式编程**：规则与业务逻辑分离
- **复杂组合**：支持AND/OR/条件规则组合
- **高性能**：多种引擎配置适应不同场景
- **可扩展**：易于添加新规则类型

### 分布式架构
- Redis集群：高可用计数存储
- 分布式锁：防止并发超购
- 二级缓存：Redis + Caffeine优化性能

## 测试
```bash
# 运行所有测试
mvn test

# 运行规则引擎专项测试
mvn test -Dtest=PurchaseRuleEngineTest
```

## 部署建议
- **Redis集群**：提高计数存储的可用性
- **数据库主从**：规则数据的读写分离
- **规则引擎监控**：监控规则执行性能和命中率
- **缓存策略优化**：根据业务特点调整缓存配置

## 文档资源
- [使用示例](USAGE_EXAMPLES.md) - 规则组合使用指南
- [Easy Rules指南](EASY_RULES_USAGE.md) - 规则引擎详细使用说明
- [API文档] - 完整的API接口说明

## 版本特性
- **v1.0**：基础限购功能
- **v2.0**：规则组合优化
- **v3.0**：Easy Rules规则引擎集成