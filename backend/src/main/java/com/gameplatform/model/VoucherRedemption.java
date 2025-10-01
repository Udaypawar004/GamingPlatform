package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "voucher_redemptions")
public class VoucherRedemption {
    @Id
    private String id;
    private String userId;
    private String voucherId;
    private String voucherCode;
    private double amountRedeemed;
    private LocalDateTime redeemedAt = LocalDateTime.now();

    public VoucherRedemption() {}

    public VoucherRedemption(String userId, String voucherId, String voucherCode, double amountRedeemed) {
        this.userId = userId;
        this.voucherId = voucherId;
        this.voucherCode = voucherCode;
        this.amountRedeemed = amountRedeemed;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getVoucherId() { return voucherId; }
    public void setVoucherId(String voucherId) { this.voucherId = voucherId; }

    public String getVoucherCode() { return voucherCode; }
    public void setVoucherCode(String voucherCode) { this.voucherCode = voucherCode; }

    public double getAmountRedeemed() { return amountRedeemed; }
    public void setAmountRedeemed(double amountRedeemed) { this.amountRedeemed = amountRedeemed; }

    public LocalDateTime getRedeemedAt() { return redeemedAt; }
    public void setRedeemedAt(LocalDateTime redeemedAt) { this.redeemedAt = redeemedAt; }
}