package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.Map;

@Document(collection = "wallet_transactions")
public class WalletTransaction {
    @Id
    private String id;
    private String walletId;
    private String userId;
    private String txType; // CREDIT, DEBIT
    private String txSubtype; // DEPOSIT, PURCHASE, WITHDRAWAL, REFUND, PROMO, TRANSFER
    private Long amount; // In smallest unit (paise)
    private String balanceType; // real_money, coins, gems, bonus, locked
    private String status; // PENDING, COMPLETED, FAILED
    private String referenceId; // External reference
    private String idempotencyKey;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime processedAt;

    public WalletTransaction() {}

    public WalletTransaction(String walletId, String userId, String txType, String txSubtype, 
                           Long amount, String balanceType, String idempotencyKey) {
        this.walletId = walletId;
        this.userId = userId;
        this.txType = txType;
        this.txSubtype = txSubtype;
        this.amount = amount;
        this.balanceType = balanceType;
        this.idempotencyKey = idempotencyKey;
        this.status = "PENDING";
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getWalletId() { return walletId; }
    public void setWalletId(String walletId) { this.walletId = walletId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getTxType() { return txType; }
    public void setTxType(String txType) { this.txType = txType; }

    public String getTxSubtype() { return txSubtype; }
    public void setTxSubtype(String txSubtype) { this.txSubtype = txSubtype; }

    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }

    public String getBalanceType() { return balanceType; }
    public void setBalanceType(String balanceType) { this.balanceType = balanceType; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public String getIdempotencyKey() { return idempotencyKey; }
    public void setIdempotencyKey(String idempotencyKey) { this.idempotencyKey = idempotencyKey; }

    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
}