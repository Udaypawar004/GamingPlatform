package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "vouchers")
public class Voucher {
    @Id
    private String id;
    private String code;
    private double amount;
    private String type; // FIXED, PERCENTAGE
    private boolean isActive = true;
    private LocalDateTime expiresAt;
    private LocalDateTime createdAt = LocalDateTime.now();
    private int usageLimit = 1;
    private int usedCount = 0;

    public Voucher() {}

    public Voucher(String code, double amount, String type, LocalDateTime expiresAt) {
        this.code = code;
        this.amount = amount;
        this.type = type;
        this.expiresAt = expiresAt;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public int getUsageLimit() { return usageLimit; }
    public void setUsageLimit(int usageLimit) { this.usageLimit = usageLimit; }

    public int getUsedCount() { return usedCount; }
    public void setUsedCount(int usedCount) { this.usedCount = usedCount; }
}