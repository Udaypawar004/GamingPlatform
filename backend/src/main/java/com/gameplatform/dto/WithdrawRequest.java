package com.gameplatform.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class WithdrawRequest {
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "10.0", message = "Minimum withdrawal amount is ₹10")
    private Double amount;

    @NotBlank(message = "UPI ID is required")
    private String upiId;

    public WithdrawRequest() {}

    public WithdrawRequest(Double amount, String upiId) {
        this.amount = amount;
        this.upiId = upiId;
    }

    public Double getAmount() { return amount; }
    public void setAmount(Double amount) { this.amount = amount; }

    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
}