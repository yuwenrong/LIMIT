package com.example.limit.service;

import com.example.limit.entity.PurchaseRule;
import com.example.limit.mapper.PurchaseRuleMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.redisson.api.RedissonClient;

import java.time.LocalDateTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class PurchaseLimitServiceTest {
    
    @Mock
    private PurchaseRuleMapper ruleMapper;
    
    @Mock
    private RedisCounterService counterService;
    
    @Mock
    private RedissonClient redissonClient;
    
    @InjectMocks
    private PurchaseLimitService limitService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testCheckPurchaseLimit_SingleUserLimit() {
        // 准备测试数据
        PurchaseRule rule = new PurchaseRule();
        rule.setRuleType(1); // 用户维度
        rule.setSubType(1); // 单用户限购
        rule.setLimitQuantity(2);
        rule.setStartTime(LocalDateTime.now().minusDays(1));
        rule.setEndTime(LocalDateTime.now().plusDays(1));
        rule.setStatus(1);
        
        when(ruleMapper.selectActiveRules()).thenReturn(Arrays.asList(rule));
        when(counterService.isExceedLimit(any(), any(), any(), any())).thenReturn(false);
        
        // 执行测试
        boolean result = limitService.checkPurchaseLimit(1L, "product001", "category001", 1);
        
        // 验证结果
        assertTrue(result);
    }
    
    @Test
    void testCheckPurchaseLimit_ExceedLimit() {
        // 准备测试数据
        PurchaseRule rule = new PurchaseRule();
        rule.setRuleType(1); // 用户维度
        rule.setSubType(1); // 单用户限购
        rule.setLimitQuantity(2);
        rule.setStartTime(LocalDateTime.now().minusDays(1));
        rule.setEndTime(LocalDateTime.now().plusDays(1));
        rule.setStatus(1);
        
        when(ruleMapper.selectActiveRules()).thenReturn(Arrays.asList(rule));
        when(counterService.isExceedLimit(any(), any(), any(), any())).thenReturn(true);
        
        // 执行测试
        boolean result = limitService.checkPurchaseLimit(1L, "product001", "category001", 3);
        
        // 验证结果
        assertFalse(result);
    }
}