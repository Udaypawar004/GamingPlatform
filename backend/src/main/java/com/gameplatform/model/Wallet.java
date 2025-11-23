package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Document(collection = "wallets")
public class Wallet {
    @Id
    private String id;
    private String userId;
    private String currency = "INR";
    private Map<String, Long> balances = new HashMap<>(); // Store in smallest unit (paise)
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();

    public Wallet() {}

    public Wallet(String userId) {
        this.userId = userId;
        // Initialize all balance types to 0
        this.balances.put("real_money", 0L);
        this.balances.put("coins", 0L);
        this.balances.put("gems", 0L);
        this.balances.put("bonus", 0L);
        this.balances.put("locked", 0L);
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public Map<String, Long> getBalances() { return balances; }
    public void setBalances(Map<String, Long> balances) { this.balances = balances; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    // Helper methods
    public Long getBalance(String balanceType) {
        return balances.getOrDefault(balanceType, 0L);
    }

    public void setBalance(String balanceType, Long amount) {
        balances.put(balanceType, amount);
        this.updatedAt = LocalDateTime.now();
    }

    public void addBalance(String balanceType, Long amount) {
        Long current = getBalance(balanceType);
        setBalance(balanceType, current + amount);
    }

    public boolean deductBalance(String balanceType, Long amount) {
        Long current = getBalance(balanceType);
        if (current >= amount) {
            setBalance(balanceType, current - amount);
            return true;
        }
        return false;
    }
}