package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "game_sessions")
public class GameSession {
    @Id
    private String id;
    private String userId;
    private double betAmount;
    private double targetTime;
    private double actualTime;
    private double timeDifference;
    private double winnings;
    private boolean isWon;
    private boolean isFreeAttempt;
    private String paymentId; // Reference to payment for paid games
    private LocalDateTime playedAt = LocalDateTime.now();

    public GameSession() {}

    public GameSession(String userId, double betAmount, boolean isFreeAttempt) {
        this.userId = userId;
        this.betAmount = betAmount;
        this.isFreeAttempt = isFreeAttempt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getBetAmount() { return betAmount; }
    public void setBetAmount(double betAmount) { this.betAmount = betAmount; }

    public double getTargetTime() { return targetTime; }
    public void setTargetTime(double targetTime) { this.targetTime = targetTime; }
    
    public double getActualTime() { return actualTime; }
    public void setActualTime(double actualTime) { this.actualTime = actualTime; }
    
    public double getTimeDifference() { return timeDifference; }
    public void setTimeDifference(double timeDifference) { this.timeDifference = timeDifference; }

    public double getWinnings() { return winnings; }
    public void setWinnings(double winnings) { this.winnings = winnings; }

    public boolean isWon() { return isWon; }
    public void setWon(boolean won) { isWon = won; }

    public boolean isFreeAttempt() { return isFreeAttempt; }
    public void setFreeAttempt(boolean freeAttempt) { this.isFreeAttempt = freeAttempt; }

    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }

    public LocalDateTime getPlayedAt() { return playedAt; }
    public void setPlayedAt(LocalDateTime playedAt) { this.playedAt = playedAt; }
}