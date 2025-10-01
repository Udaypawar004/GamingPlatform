package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "withdrawals")
public class Withdrawal {
    @Id
    private String id;
    private String userId;
    private double amount;
    private String upiId;
    private String status = "PENDING"; // PENDING, COMPLETED, FAILED
    private LocalDateTime requestedAt = LocalDateTime.now();
    private LocalDateTime processedAt;

    public Withdrawal() {}

    public Withdrawal(String userId, double amount, String upiId) {
        this.userId = userId;
        this.amount = amount;
        this.upiId = upiId;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getRequestedAt() { return requestedAt; }
    public void setRequestedAt(LocalDateTime requestedAt) { this.requestedAt = requestedAt; }

    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
}