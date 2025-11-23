package com.gameplatform.rewards.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "reward_transactions")
public class RewardTransaction {
    @Id
    private String id;
    private String userId;
    private String type; // RP, BC
    private int amount;
    private String reason; // MATCH_WIN, DAILY_LOGIN, TOURNAMENT, etc.
    private String matchId;
    private String adminOverride;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private boolean processed;
    private String idempotencyKey;

    public RewardTransaction() {}

    public RewardTransaction(String userId, String type, int amount, String reason, String idempotencyKey) {
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.reason = reason;
        this.idempotencyKey = idempotencyKey;
        this.createdAt = LocalDateTime.now();
        this.processed = false;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getAmount() { return amount; }
    public void setAmount(int amount) { this.amount = amount; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }

    public String getAdminOverride() { return adminOverride; }
    public void setAdminOverride(String adminOverride) { this.adminOverride = adminOverride; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public boolean isProcessed() { return processed; }
    public void setProcessed(boolean processed) { this.processed = processed; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }
}