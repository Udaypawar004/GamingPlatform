package com.gameplatform.rewards.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "reward_configs")
public class RewardConfig {
    @Id
    private String id;
    private String version;
    private boolean active;
    private LocalDateTime createdAt;
    private String createdBy;
    
    // Earning rules
    private Map<String, Integer> matchRewards; // WIN, LOSE, DRAW
    private Map<String, Integer> tournamentRewards; // 1ST, 2ND, 3RD
    private int dailyLoginReward;
    private int referralReward;
    private int spectatorReward;
    
    // Caps and limits
    private int dailyMatchCap;
    private int dailyTotalCap;
    private int perMatchCap;
    private int monthlyLeaderboardCap;
    
    // Conversion rates
    private double rpToRmRate; // RP per ₹1
    private int minCashoutRp;
    private boolean cashoutEnabled;
    
    // Expiry settings
    private int rpExpiryDays;
    private int bcExpiryDays;
    
    // Anti-abuse
    private int maxMatchesFullReward;
    private double reducedRewardRate;
    private double minimalRewardRate;

    // Constructors
    public RewardConfig() {}

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public Map<String, Integer> getMatchRewards() { return matchRewards; }
    public void setMatchRewards(Map<String, Integer> matchRewards) { this.matchRewards = matchRewards; }

    public Map<String, Integer> getTournamentRewards() { return tournamentRewards; }
    public void setTournamentRewards(Map<String, Integer> tournamentRewards) { this.tournamentRewards = tournamentRewards; }

    public int getDailyLoginReward() { return dailyLoginReward; }
    public void setDailyLoginReward(int dailyLoginReward) { this.dailyLoginReward = dailyLoginReward; }

    public int getReferralReward() { return referralReward; }
    public void setReferralReward(int referralReward) { this.referralReward = referralReward; }

    public int getSpectatorReward() { return spectatorReward; }
    public void setSpectatorReward(int spectatorReward) { this.spectatorReward = spectatorReward; }

    public int getDailyMatchCap() { return dailyMatchCap; }
    public void setDailyMatchCap(int dailyMatchCap) { this.dailyMatchCap = dailyMatchCap; }

    public int getDailyTotalCap() { return dailyTotalCap; }
    public void setDailyTotalCap(int dailyTotalCap) { this.dailyTotalCap = dailyTotalCap; }

    public int getPerMatchCap() { return perMatchCap; }
    public void setPerMatchCap(int perMatchCap) { this.perMatchCap = perMatchCap; }

    public int getMonthlyLeaderboardCap() { return monthlyLeaderboardCap; }
    public void setMonthlyLeaderboardCap(int monthlyLeaderboardCap) { this.monthlyLeaderboardCap = monthlyLeaderboardCap; }

    public double getRpToRmRate() { return rpToRmRate; }
    public void setRpToRmRate(double rpToRmRate) { this.rpToRmRate = rpToRmRate; }

    public int getMinCashoutRp() { return minCashoutRp; }
    public void setMinCashoutRp(int minCashoutRp) { this.minCashoutRp = minCashoutRp; }

    public boolean isCashoutEnabled() { return cashoutEnabled; }
    public void setCashoutEnabled(boolean cashoutEnabled) { this.cashoutEnabled = cashoutEnabled; }

    public int getRpExpiryDays() { return rpExpiryDays; }
    public void setRpExpiryDays(int rpExpiryDays) { this.rpExpiryDays = rpExpiryDays; }

    public int getBcExpiryDays() { return bcExpiryDays; }
    public void setBcExpiryDays(int bcExpiryDays) { this.bcExpiryDays = bcExpiryDays; }

    public int getMaxMatchesFullReward() { return maxMatchesFullReward; }
    public void setMaxMatchesFullReward(int maxMatchesFullReward) { this.maxMatchesFullReward = maxMatchesFullReward; }

    public double getReducedRewardRate() { return reducedRewardRate; }
    public void setReducedRewardRate(double reducedRewardRate) { this.reducedRewardRate = reducedRewardRate; }

    public double getMinimalRewardRate() { return minimalRewardRate; }
    public void setMinimalRewardRate(double minimalRewardRate) { this.minimalRewardRate = minimalRewardRate; }
}