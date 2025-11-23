package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "payments")
public class Payment {
    @Id
    private String id;
    private String userId;
    private String razorpayOrderId;
    private String razorpayPaymentId;
    private double amount;
    private String status;
    private String type; // "GAME_BET", "WALLET_TOPUP"
    private LocalDateTime createdAt = LocalDateTime.now();

    public Payment() {}

    public Payment(String userId, String razorpayOrderId, double amount, String type) {
        this.userId = userId;
        this.razorpayOrderId = razorpayOrderId;
        this.amount = amount;
        this.status = "PENDING";
        this.type = type;
    }
    
    public Payment(String userId, String razorpayOrderId, double amount) {
        this(userId, razorpayOrderId, amount, "GAME_BET");
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getRazorpayOrderId() { return razorpayOrderId; }
    public void setRazorpayOrderId(String razorpayOrderId) { this.razorpayOrderId = razorpayOrderId; }

    public String getRazorpayPaymentId() { return razorpayPaymentId; }
    public void setRazorpayPaymentId(String razorpayPaymentId) { this.razorpayPaymentId = razorpayPaymentId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}