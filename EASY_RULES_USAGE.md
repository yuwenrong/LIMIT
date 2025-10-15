# Easy Rules 规则引擎使用指南

## 架构概述

系统现在提供三种规则引擎实现：

1. **基础规则引擎** (`PurchaseRuleEngine`) - 简单的规则执行
2. **Redis集成引擎** (`EnhancedPurchaseRuleEngine`) - 集成Redis计数和分布式锁  
3. **组合规则引擎** - 支持复杂的规则组合逻辑

## 核心特性

### 1. 声明式规则定义
```java
// 通过注解定义规则
@Rule(name = "用户限购规则", description = "检查用户购买限制")
public class UserPurchaseRule {
    
    @Condition
    public boolean shouldApply(@Fact("userId") Long userId) {
        return userId != null;
    }
    
    @Action
    public void checkLimit(@Fact("userId") Long userId, 
                          @Fact("productId") String productId) {
        // 执行限制检查
    }
}
```

### 2. 规则组合支持
```java
// AND逻辑组合
CompositeRule andGroup = CompositeRuleBuilder.buildAndRuleGroup(
    "VIP用户规则组", vipRules);

// OR逻辑组合  
CompositeRule orGroup = CompositeRuleBuilder.buildOrRuleGroup(
    "新老用户规则组", userTypeRules);

// 条件规则组合
CompositeRule conditionalGroup = new ConditionalRuleGroup(
    "活动期间规则组", "context.activityId != null");
```

### 3. MVEL表达式支持
```java
// 使用MVEL表达式定义复杂条件
Rule mvelRule = MVELRuleFactory.createRuleFromMVEL(
    "name: '复杂条件规则'",
    "description: '使用MVEL表达式的规则'", 
    "condition: 'context.userLevel == \"VIP\" && context.quantity > 0'",
    "actions: 'redisCounter.incrementCount(context.userId, context.quantity)'"
);
```

## API使用示例

### 基础校验
```java
// 使用基础规则引擎
RuleEngineResult result = purchaseRuleEngine.checkPurchaseLimit(
    userId, productId, categoryId, quantity, context);
```

### 带分布式锁的校验
```java
// 使用增强规则引擎（集成Redis和分布式锁）
RuleEngineResult result = enhancedRuleEngine.checkPurchaseLimitWithLock(
    userId, productId, categoryId, quantity, context);
```

### 复杂业务场景
```java
// 秒杀活动场景
Map<String, Object> context = new HashMap<>();
context.put("activityId", "seckill_2025");
context.put("userLevel", "VIP");
context.put("isNewUser", false);

RuleEngineResult result = ruleEngine.checkPurchaseLimit(
    1001L, "product_seckill", "category_seckill", 1, context);
```

## 规则优先级管理

### 优先级配置
```yaml
# 规则优先级配置（数字越小优先级越高）
rule-priorities:
  - 紧急规则: 1    # 最高优先级
  - 重要规则: 3    # 高优先级  
  - 普通规则: 5    # 普通优先级
  - 基础规则: 10   # 基础优先级
```

### 优先级执行策略
- **高优先级规则** (1-3): 校验失败立即返回
- **普通优先级规则** (4-6): 按顺序执行
- **基础规则** (7-10): 最后执行

## 规则模板系统

### 预定义模板
```java
// 用户限购模板
RuleTemplate userLimitTemplate = new RuleTemplate(
    "用户限购模板",
    "context.userId != null && context.quantity > 0",
    "redisCounter.checkUserLimit(context.userId, context.productId, context.quantity)"
);

// 商品限购模板  
RuleTemplate productLimitTemplate = new RuleTemplate(
    "商品限购模板", 
    "context.productId != null",
    "redisCounter.checkProductLimit(context.productId, context.quantity)"
);
```

### 动态规则创建
```java
// 根据业务需求动态创建规则
Rule dynamicRule = RuleBuilder.createRule()
    .name("动态活动规则")
    .when("context.activityId == \"promo_2025\"")
    .then("applyPromotionDiscount(context)")
    .build();
```

## 性能优化建议

### 1. 规则缓存
```java
@Cacheable("rules")
public Rules loadCachedRules() {
    // 缓存热点规则，减少数据库查询
    return ruleLoader.loadActiveRules();
}
```

### 2. 规则预编译
```java
// 预编译MVEL表达式提高执行效率
CompiledRule compiledRule = MVELRuleFactory.compileRule(ruleDefinition);
```

### 3. 批量规则执行
```java
// 批量处理多个购买请求
List<RuleEngineResult> batchResults = ruleEngine.batchCheckPurchaseLimits(purchaseRequests);
```

## 监控和调试

### 规则执行监控
```java
// 启用规则执行日志
RulesEngineParameters parameters = new RulesEngineParameters()
    .silentMode(false)  // 关闭静默模式
    .logLevel(LogLevel.DEBUG);
```

### 规则命中统计
```java
// 统计规则执行情况
RuleExecutionMetrics metrics = ruleEngine.getExecutionMetrics();
System.out.println("规则命中率: " + metrics.getHitRate());
```

## 最佳实践

1. **规则粒度**：保持规则单一职责，便于维护和组合
2. **性能考虑**：复杂规则考虑预编译和缓存
3. **可测试性**：为每个规则编写单元测试
4. **监控告警**：监控规则执行性能和命中率
5. **版本管理**：规则变更需要考虑版本兼容性