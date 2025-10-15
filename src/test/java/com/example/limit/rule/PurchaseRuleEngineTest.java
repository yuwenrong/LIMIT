package com.example.limit.rule;

import com.example.limit.entity.PurchaseRule;
import com.example.limit.mapper.PurchaseRuleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

class PurchaseRuleEngineTest {
    
    @Mock
    private PurchaseRuleMapper ruleMapper;
    
    @InjectMocks
    private PurchaseRuleEngine ruleEngine;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCheckPurchaseLimit_SingleRule() {
        // 准备测试数据
        PurchaseRule rule = new PurchaseRule();
        rule.setId(1L);
        rule.setRuleName("单用户限购测试");
        rule.setRuleType(1); // 用户维度
        rule.setSubType(1); // 单用户限购
        rule.setLimitQuantity(2);
        rule.setStartTime(LocalDateTime.now().minusDays(1));
        rule.setEndTime(LocalDateTime.now().plusDays(1));
        rule.setStatus(1);
        rule.setPriority(10);
        
        when(ruleMapper.selectActiveRules()).thenReturn(Arrays.asList(rule));
        
        // 执行测试
        PurchaseRuleEngine.RuleEngineResult result = ruleEngine.checkPurchaseLimit(
            1001L, "product001", "category001", 1, new HashMap<>());
        
        // 验证结果
        assertTrue(result.isPassed());
        assertEquals("所有规则校验通过", result.getMessage());
        assertEquals(1, result.getRuleDetails().size());
    }
    
    @Test
    void testCheckPurchaseLimit_MultipleRules() {
        // 准备多个测试规则
        PurchaseRule userRule = new PurchaseRule();
        userRule.setId(1L);
        userRule.setRuleName("用户限购");
        userRule.setRuleType(1);
        userRule.setSubType(1);
        userRule.setLimitQuantity(2);
        userRule.setStartTime(LocalDateTime.now().minusDays(1));
        userRule.setEndTime(LocalDateTime.now().plusDays(1));
        userRule.setStatus(1);
        userRule.setPriority(10);
        
        PurchaseRule productRule = new PurchaseRule();
        productRule.setId(2L);
        productRule.setRuleName("商品限购");
        productRule.setRuleType(2);
        productRule.setSubType(3);
        productRule.setLimitQuantity(5);
        productRule.setStartTime(LocalDateTime.now().minusDays(1));
        productRule.setEndTime(LocalDateTime.now().plusDays(1));
        productRule.setStatus(1);
        productRule.setPriority(10);
        
        when(ruleMapper.selectActiveRules()).thenReturn(Arrays.asList(userRule, productRule));
        
        // 执行测试
        PurchaseRuleEngine.RuleEngineResult result = ruleEngine.checkPurchaseLimit(
            1001L, "product001", "category001", 1, new HashMap<>());
        
        // 验证结果
        assertTrue(result.isPassed());
        assertEquals(2, result.getRuleDetails().size());
    }
    
    @Test
    void testCheckPurchaseLimit_WithContext() {
        // 准备测试规则
        PurchaseRule rule = new PurchaseRule();
        rule.setId(1L);
        rule.setRuleName("VIP用户规则");
        rule.setRuleType(1);
        rule.setSubType(1);
        rule.setLimitQuantity(10);
        rule.setStartTime(LocalDateTime.now().minusDays(1));
        rule.setEndTime(LocalDateTime.now().plusDays(1));
        rule.setStatus(1);
        rule.setPriority(5);
        
        when(ruleMapper.selectActiveRules()).thenReturn(Arrays.asList(rule));
        
        // 添加上下文参数
        Map<String, Object> context = new HashMap<>();
        context.put("userLevel", "VIP");
        context.put("isNewUser", false);
        
        // 执行测试
        PurchaseRuleEngine.RuleEngineResult result = ruleEngine.checkPurchaseLimit(
            1001L, "product001", "category001", 1, context);
        
        // 验证结果
        assertTrue(result.isPassed());
    }
    
    @Test
    void testCheckPurchaseLimit_ExpiredRule() {
        // 准备过期规则
        PurchaseRule expiredRule = new PurchaseRule();
        expiredRule.setId(1L);
        expiredRule.setRuleName("过期规则");
        expiredRule.setRuleType(1);
        expiredRule.setSubType(1);
        expiredRule.setLimitQuantity(2);
        expiredRule.setStartTime(LocalDateTime.now().minusDays(10));
        expiredRule.setEndTime(LocalDateTime.now().minusDays(1)); // 已过期
        expiredRule.setStatus(1);
        expiredRule.setPriority(10);
        
        when(ruleMapper.selectActiveRules()).thenReturn(Arrays.asList(expiredRule));
        
        // 执行测试
        PurchaseRuleEngine.RuleEngineResult result = ruleEngine.checkPurchaseLimit(
            1001L, "product001", "category001", 1, new HashMap<>());
        
        // 验证结果 - 过期规则应该不会触发
        assertTrue(result.isPassed());
        assertEquals(1, result.getRuleDetails().size());
        assertFalse(result.getRuleDetails().get(0).isTriggered());
    }
    
    @Test
    void testCheckPurchaseLimit_DisabledRule() {
        // 准备禁用规则
        PurchaseRule disabledRule = new PurchaseRule();
        disabledRule.setId(1L);
        disabledRule.setRuleName("禁用规则");
        disabledRule.setRuleType(1);
        disabledRule.setSubType(1);
        disabledRule.setLimitQuantity(2);
        disabledRule.setStartTime(LocalDateTime.now().minusDays(1));
        disabledRule.setEndTime(LocalDateTime.now().plusDays(1));
        disabledRule.setStatus(0); // 禁用状态
        disabledRule.setPriority(10);
        
        when(ruleMapper.selectActiveRules()).thenReturn(Arrays.asList(disabledRule));
        
        // 执行测试
        PurchaseRuleEngine.RuleEngineResult result = ruleEngine.checkPurchaseLimit(
            1001L, "product001", "category001", 1, new HashMap<>());
        
        // 验证结果 - 禁用规则应该不会触发
        assertTrue(result.isPassed());
        assertEquals(1, result.getRuleDetails().size());
        assertFalse(result.getRuleDetails().get(0).isTriggered());
    }
}