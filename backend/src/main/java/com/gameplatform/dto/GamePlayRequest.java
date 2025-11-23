package com.gameplatform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public class GamePlayRequest {
    @NotNull
    @DecimalMin(value = "0.0", message = "Bet amount must be positive")
    private Double betAmount;
    
    @NotNull
    @DecimalMin(value = "0.0", message = "Target time must be positive")
    private Double targetTime;
    
    @NotNull
    @DecimalMin(value = "0.0", message = "Actual time must be positive")
    private Double actualTime;
    
    private String paymentId; // For paid games

    public GamePlayRequest() {}

    public GamePlayRequest(Double betAmount, Double targetTime, Double actualTime) {
        this.betAmount = betAmount;
        this.targetTime = targetTime;
        this.actualTime = actualTime;
    }

    public Double getBetAmount() { return betAmount; }
    public void setBetAmount(Double betAmount) { this.betAmount = betAmount; }

    public Double getTargetTime() { return targetTime; }
    public void setTargetTime(Double targetTime) { this.targetTime = targetTime; }
    
    public Double getActualTime() { return actualTime; }
    public void setActualTime(Double actualTime) { this.actualTime = actualTime; }
    
    public String getPaymentId() { return paymentId; }
    public void setPaymentId(String paymentId) { this.paymentId = paymentId; }
}