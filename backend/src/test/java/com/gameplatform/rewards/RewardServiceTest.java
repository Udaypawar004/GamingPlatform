package com.gameplatform.rewards;

import com.gameplatform.rewards.model.RewardBalance;
import com.gameplatform.rewards.model.RewardConfig;
import com.gameplatform.rewards.model.RewardTransaction;
import com.gameplatform.rewards.service.RewardService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.test.context.TestPropertySource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(properties = {
    "spring.data.mongodb.database=gaming_platform_test"
})
public class RewardServiceTest {

    @Autowired
    private RewardService rewardService;

    @Autowired
    private MongoTemplate mongoTemplate;

    private final String testUserId = "test_user_123";
    private final String testMatchId = "test_match_456";

    @BeforeEach
    void setUp() {
        mongoTemplate.remove(new org.springframework.data.mongodb.core.query.Query(), RewardBalance.class);
        mongoTemplate.remove(new org.springframework.data.mongodb.core.query.Query(), RewardTransaction.class);
        mongoTemplate.remove(new org.springframework.data.mongodb.core.query.Query(), RewardConfig.class);
        
        rewardService.refreshConfig();
    }

    @Test
    void testMatchRewardWin() {
        Map<String, Object> result = rewardService.awardMatchReward(testUserId, "WIN", testMatchId);
        
        assertEquals("success", result.get("status"));
        assertEquals(10, result.get("earned"));
        assertEquals("RP", result.get("type"));
        
        Map<String, Object> balance = rewardService.getBalance(testUserId);
        assertEquals(10, balance.get("rewardPoints"));
        assertEquals(1, balance.get("matchesToday"));
    }

    @Test
    void testDailyCapEnforcement() {
        for (int i = 0; i < 500; i++) {
            rewardService.awardMatchReward(testUserId, "WIN", "match_" + i);
        }
        
        Map<String, Object> balance = rewardService.getBalance(testUserId);
        assertEquals(5000, balance.get("dailyEarned"));
        
        Map<String, Object> result = rewardService.awardMatchReward(testUserId, "WIN", "match_overflow");
        assertEquals("daily_limit_reached", result.get("status"));
        assertEquals(0, result.get("earned"));
    }

    @Test
    void testDiminishingReturns() {
        for (int i = 0; i < 10; i++) {
            Map<String, Object> result = rewardService.awardMatchReward(testUserId, "WIN", "match_" + i);
            assertEquals(10, result.get("earned"));
        }
        
        for (int i = 10; i < 30; i++) {
            Map<String, Object> result = rewardService.awardMatchReward(testUserId, "WIN", "match_" + i);
            assertEquals(5, result.get("earned"));
        }
        
        Map<String, Object> result = rewardService.awardMatchReward(testUserId, "WIN", "match_30");
        assertEquals(1, result.get("earned"));
    }

    @Test
    void testIdempotency() {
        Map<String, Object> result1 = rewardService.awardMatchReward(testUserId, "WIN", testMatchId);
        Map<String, Object> result2 = rewardService.awardMatchReward(testUserId, "WIN", testMatchId);
        
        assertEquals("success", result1.get("status"));
        assertEquals("success", result2.get("status"));
        
        Map<String, Object> balance = rewardService.getBalance(testUserId);
        assertEquals(10, balance.get("rewardPoints"));
        assertEquals(1, balance.get("matchesToday"));
    }

    @Test
    void testDailyLoginReward() {
        Map<String, Object> result1 = rewardService.awardDailyLogin(testUserId);
        assertEquals("success", result1.get("status"));
        assertEquals(5, result1.get("earned"));
        
        Map<String, Object> result2 = rewardService.awardDailyLogin(testUserId);
        assertEquals("already_claimed", result2.get("status"));
        
        Map<String, Object> balance = rewardService.getBalance(testUserId);
        assertEquals(5, balance.get("rewardPoints"));
    }
}