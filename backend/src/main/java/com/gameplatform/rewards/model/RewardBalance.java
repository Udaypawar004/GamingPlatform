package com.gameplatform.rewards.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "reward_balances")
public class RewardBalance {
    @Id
    private String id;
    private String userId;
    private int rewardPoints; // RP
    private int bonusCoins; // BC
    private LocalDateTime lastUpdated;
    private LocalDateTime lastActivity;
    private int dailyEarned;
    private LocalDateTime dailyResetAt;
    private int matchesToday;

    public RewardBalance() {}

    public RewardBalance(String userId) {
        this.userId = userId;
        this.rewardPoints = 0;
        this.bonusCoins = 0;
        this.lastUpdated = LocalDateTime.now();
        this.lastActivity = LocalDateTime.now();
        this.dailyEarned = 0;
        this.dailyResetAt = LocalDateTime.now().plusDays(1).withHour(0).withMinute(0).withSecond(0);
        this.matchesToday = 0;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public int getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(int rewardPoints) { this.rewardPoints = rewardPoints; }

    public int getBonusCoins() { return bonusCoins; }
    public void setBonusCoins(int bonusCoins) { this.bonusCoins = bonusCoins; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public LocalDateTime getLastActivity() { return lastActivity; }
    public void setLastActivity(LocalDateTime lastActivity) { this.lastActivity = lastActivity; }

    public int getDailyEarned() { return dailyEarned; }
    public void setDailyEarned(int dailyEarned) { this.dailyEarned = dailyEarned; }

    public LocalDateTime getDailyResetAt() { return dailyResetAt; }
    public void setDailyResetAt(LocalDateTime dailyResetAt) { this.dailyResetAt = dailyResetAt; }

    public int getMatchesToday() { return matchesToday; }
    public void setMatchesToday(int matchesToday) { this.matchesToday = matchesToday; }
}