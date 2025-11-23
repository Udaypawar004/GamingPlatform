package com.gameplatform.rewards.service;

import com.gameplatform.rewards.model.RewardConfig;
import com.gameplatform.rewards.model.RewardTransaction;
import com.gameplatform.rewards.model.RewardBalance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class RewardAdminService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private RewardService rewardService;

    @Transactional
    public Map<String, Object> updateRewardConfig(RewardConfig newConfig, String adminId) {
        try {
            // Deactivate current config
            Query activeQuery = new Query(Criteria.where("active").is(true));
            List<RewardConfig> activeConfigs = mongoTemplate.find(activeQuery, RewardConfig.class);
            
            for (RewardConfig config : activeConfigs) {
                config.setActive(false);
                mongoTemplate.save(config);
            }

            // Activate new config
            newConfig.setActive(true);
            newConfig.setCreatedAt(LocalDateTime.now());
            newConfig.setCreatedBy(adminId);
            newConfig.setVersion(generateVersion());
            
            mongoTemplate.save(newConfig);
            rewardService.refreshConfig();

            return Map.of("status", "config_updated", "version", newConfig.getVersion());
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    @Transactional
    public Map<String, Object> manualRewardAdjustment(String userId, String type, int amount, String reason, String adminId) {
        try {
            String idempotencyKey = "admin_" + adminId + "_" + System.currentTimeMillis();
            
            // Create transaction record
            RewardTransaction transaction = new RewardTransaction(userId, type, amount, reason, idempotencyKey);
            transaction.setAdminOverride(adminId);
            mongoTemplate.save(transaction);

            // Update balance
            Query balanceQuery = new Query(Criteria.where("userId").is(userId));
            RewardBalance balance = mongoTemplate.findOne(balanceQuery, RewardBalance.class);
            
            if (balance == null) {
                balance = new RewardBalance(userId);
            }

            if ("RP".equals(type)) {
                balance.setRewardPoints(Math.max(0, balance.getRewardPoints() + amount));
            } else if ("BC".equals(type)) {
                balance.setBonusCoins(Math.max(0, balance.getBonusCoins() + amount));
            }
            
            balance.setLastUpdated(LocalDateTime.now());
            mongoTemplate.save(balance);

            return Map.of("status", "adjustment_applied", "new_balance", 
                         Map.of("RP", balance.getRewardPoints(), "BC", balance.getBonusCoins()));
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> getRewardMetrics() {
        try {
            // Total RP minted
            Query rpQuery = new Query(Criteria.where("type").is("RP"));
            List<RewardTransaction> rpTransactions = mongoTemplate.find(rpQuery, RewardTransaction.class);
            long totalRpMinted = rpTransactions.stream().mapToLong(RewardTransaction::getAmount).sum();

            // Active users with rewards
            long activeUsers = mongoTemplate.count(new Query(), RewardBalance.class);

            // Top 1% concentration
            List<RewardBalance> topBalances = mongoTemplate.find(
                new Query().with(org.springframework.data.domain.Sort.by(
                    org.springframework.data.domain.Sort.Direction.DESC, "rewardPoints")).limit((int)(activeUsers * 0.01)), 
                RewardBalance.class);
            
            long top1PercentRp = topBalances.stream().mapToLong(RewardBalance::getRewardPoints).sum();
            double concentration = activeUsers > 0 ? (double)top1PercentRp / totalRpMinted * 100 : 0;

            // Daily metrics
            LocalDateTime yesterday = LocalDateTime.now().minusDays(1);
            Query dailyQuery = new Query(Criteria.where("createdAt").gte(yesterday));
            List<RewardTransaction> dailyTransactions = mongoTemplate.find(dailyQuery, RewardTransaction.class);
            long dailyRpMinted = dailyTransactions.stream().mapToLong(RewardTransaction::getAmount).sum();

            return Map.of(
                "total_rp_minted", totalRpMinted,
                "active_users", activeUsers,
                "top_1_percent_concentration", concentration,
                "daily_rp_minted", dailyRpMinted,
                "alert_thresholds", Map.of(
                    "concentration_alert", concentration > 40,
                    "daily_growth_alert", dailyRpMinted > totalRpMinted * 0.1
                )
            );
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    public List<RewardTransaction> getUserRewardHistory(String userId, int limit) {
        Query query = new Query(Criteria.where("userId").is(userId))
            .with(org.springframework.data.domain.Sort.by(
                org.springframework.data.domain.Sort.Direction.DESC, "createdAt"))
            .limit(limit);
        
        return mongoTemplate.find(query, RewardTransaction.class);
    }

    public Map<String, Object> simulateRewardImpact(RewardConfig testConfig, int days) {
        // Simplified simulation - in production, use historical data
        try {
            long estimatedDailyUsers = 1000;
            long estimatedDailyMatches = 5000;
            
            // Calculate daily RP minting
            int avgMatchReward = testConfig.getMatchRewards().values().stream()
                .mapToInt(Integer::intValue).sum() / testConfig.getMatchRewards().size();
            
            long dailyRpMinted = estimatedDailyMatches * avgMatchReward;
            long totalRpMinted = dailyRpMinted * days;
            
            // Estimate with caps
            long cappedDailyRp = Math.min(dailyRpMinted, estimatedDailyUsers * testConfig.getDailyTotalCap());
            long cappedTotalRp = cappedDailyRp * days;

            return Map.of(
                "simulation_days", days,
                "estimated_daily_users", estimatedDailyUsers,
                "estimated_daily_matches", estimatedDailyMatches,
                "uncapped_daily_rp", dailyRpMinted,
                "capped_daily_rp", cappedDailyRp,
                "total_rp_impact", cappedTotalRp,
                "avg_rp_per_user", cappedTotalRp / estimatedDailyUsers
            );
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    private String generateVersion() {
        return "v" + System.currentTimeMillis();
    }
}