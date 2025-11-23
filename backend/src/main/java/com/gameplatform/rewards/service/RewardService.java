package com.gameplatform.rewards.service;

import com.gameplatform.rewards.model.RewardBalance;
import com.gameplatform.rewards.model.RewardConfig;
import com.gameplatform.rewards.model.RewardTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
public class RewardService {

    @Autowired
    private MongoTemplate mongoTemplate;

    private RewardConfig activeConfig;

    @Transactional
    public Map<String, Object> awardMatchReward(String userId, String outcome, String matchId) {
        try {
            RewardConfig config = getActiveConfig();
            RewardBalance balance = getOrCreateBalance(userId);
            
            resetDailyCountersIfNeeded(balance);
            
            if (balance.getDailyEarned() >= config.getDailyTotalCap()) {
                return Map.of("status", "daily_limit_reached", "earned", 0);
            }

            int baseReward = config.getMatchRewards().getOrDefault(outcome, 0);
            double multiplier = getRewardMultiplier(balance.getMatchesToday(), config);
            int finalReward = Math.min((int)(baseReward * multiplier), config.getPerMatchCap());
            
            int remainingDaily = config.getDailyTotalCap() - balance.getDailyEarned();
            finalReward = Math.min(finalReward, remainingDaily);

            if (finalReward > 0) {
                String idempotencyKey = "match_" + matchId + "_" + userId;
                creditReward(userId, "RP", finalReward, "MATCH_" + outcome, idempotencyKey, matchId);
                
                balance.setDailyEarned(balance.getDailyEarned() + finalReward);
                balance.setMatchesToday(balance.getMatchesToday() + 1);
                balance.setLastActivity(LocalDateTime.now());
                mongoTemplate.save(balance);
            }

            return Map.of("status", "success", "earned", finalReward, "type", "RP");
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    @Transactional
    public Map<String, Object> awardDailyLogin(String userId) {
        try {
            RewardConfig config = getActiveConfig();
            String idempotencyKey = "daily_login_" + userId + "_" + LocalDateTime.now().toLocalDate();
            
            Query query = new Query(Criteria.where("userId").is(userId)
                .and("reason").is("DAILY_LOGIN")
                .and("idempotencyKey").is(idempotencyKey));
            
            if (mongoTemplate.exists(query, RewardTransaction.class)) {
                return Map.of("status", "already_claimed");
            }

            creditReward(userId, "RP", config.getDailyLoginReward(), "DAILY_LOGIN", idempotencyKey, null);
            return Map.of("status", "success", "earned", config.getDailyLoginReward(), "type", "RP");
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    private void creditReward(String userId, String type, int amount, String reason, String idempotencyKey, String matchId) {
        Query idempotencyQuery = new Query(Criteria.where("idempotencyKey").is(idempotencyKey));
        if (mongoTemplate.exists(idempotencyQuery, RewardTransaction.class)) {
            return;
        }

        RewardTransaction transaction = new RewardTransaction(userId, type, amount, reason, idempotencyKey);
        transaction.setMatchId(matchId);
        mongoTemplate.save(transaction);

        RewardBalance balance = getOrCreateBalance(userId);
        if ("RP".equals(type)) {
            balance.setRewardPoints(balance.getRewardPoints() + amount);
        } else if ("BC".equals(type)) {
            balance.setBonusCoins(balance.getBonusCoins() + amount);
        }
        balance.setLastUpdated(LocalDateTime.now());
        mongoTemplate.save(balance);
    }

    private RewardBalance getOrCreateBalance(String userId) {
        Query query = new Query(Criteria.where("userId").is(userId));
        RewardBalance balance = mongoTemplate.findOne(query, RewardBalance.class);
        
        if (balance == null) {
            balance = new RewardBalance(userId);
            mongoTemplate.save(balance);
        }
        
        return balance;
    }

    private void resetDailyCountersIfNeeded(RewardBalance balance) {
        if (LocalDateTime.now().isAfter(balance.getDailyResetAt())) {
            balance.setDailyEarned(0);
            balance.setMatchesToday(0);
            balance.setDailyResetAt(LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0));
            mongoTemplate.save(balance);
        }
    }

    private double getRewardMultiplier(int matchesToday, RewardConfig config) {
        if (matchesToday < config.getMaxMatchesFullReward()) {
            return 1.0;
        } else if (matchesToday < 30) {
            return config.getReducedRewardRate();
        } else {
            return config.getMinimalRewardRate();
        }
    }

    private RewardConfig getActiveConfig() {
        if (activeConfig == null) {
            Query query = new Query(Criteria.where("active").is(true));
            activeConfig = mongoTemplate.findOne(query, RewardConfig.class);
            
            if (activeConfig == null) {
                activeConfig = createDefaultConfig();
                mongoTemplate.save(activeConfig);
            }
        }
        return activeConfig;
    }

    private RewardConfig createDefaultConfig() {
        RewardConfig config = new RewardConfig();
        config.setVersion("1.0");
        config.setActive(true);
        config.setCreatedAt(LocalDateTime.now());
        config.setCreatedBy("system");
        
        config.setMatchRewards(Map.of("WIN", 10, "LOSE", 3, "DRAW", 5));
        config.setTournamentRewards(Map.of("1ST", 300, "2ND", 120, "3RD", 60));
        config.setDailyLoginReward(5);
        config.setReferralReward(250);
        config.setSpectatorReward(2);
        
        config.setDailyMatchCap(10);
        config.setDailyTotalCap(5000);
        config.setPerMatchCap(1000);
        config.setMonthlyLeaderboardCap(10000);
        
        config.setRpToRmRate(100.0);
        config.setMinCashoutRp(10000);
        config.setCashoutEnabled(false);
        
        config.setRpExpiryDays(365);
        config.setBcExpiryDays(30);
        
        config.setMaxMatchesFullReward(10);
        config.setReducedRewardRate(0.5);
        config.setMinimalRewardRate(0.1);
        
        return config;
    }

    public Map<String, Object> getBalance(String userId) {
        RewardBalance balance = getOrCreateBalance(userId);
        return Map.of(
            "rewardPoints", balance.getRewardPoints(),
            "bonusCoins", balance.getBonusCoins(),
            "dailyEarned", balance.getDailyEarned(),
            "matchesToday", balance.getMatchesToday()
        );
    }

    public void refreshConfig() {
        activeConfig = null;
    }
}