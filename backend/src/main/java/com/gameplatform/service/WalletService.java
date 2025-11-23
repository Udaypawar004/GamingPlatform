package com.gameplatform.service;

import com.gameplatform.model.User;
import com.gameplatform.model.Wallet;
import com.gameplatform.model.WalletTransaction;
import com.gameplatform.repository.WalletRepository;
import com.gameplatform.repository.WalletTransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class WalletService {

    @Autowired
    private WalletRepository walletRepository;

    @Autowired
    private WalletTransactionRepository transactionRepository;

    @Autowired
    private UserService userService;

    public Wallet getOrCreateWallet(String userId) {
        return walletRepository.findByUserId(userId)
            .orElseGet(() -> {
                Wallet wallet = new Wallet(userId);
                return walletRepository.save(wallet);
            });
    }

    public Map<String, Object> getWalletBalances(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        Wallet wallet = getOrCreateWallet(user.getId());
        
        Map<String, Object> response = new HashMap<>();
        response.put("user_id", user.getId());
        response.put("currency", wallet.getCurrency());
        
        Map<String, Object> balances = new HashMap<>();
        wallet.getBalances().forEach((type, amount) -> {
            Map<String, Object> balance = new HashMap<>();
            balance.put("balance_type", type);
            balance.put("amount", amount);
            balance.put("amount_display", formatAmount(amount));
            balances.put(type, balance);
        });
        
        response.put("balances", balances);
        return response;
    }

    @Transactional
    public Map<String, Object> deposit(String userEmail, Long amount, String method, String idempotencyKey) {
        // Check idempotency
        Optional<WalletTransaction> existing = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return Map.of("transaction_id", existing.get().getId(), "status", existing.get().getStatus());
        }

        User user = userService.getUserByEmail(userEmail);
        Wallet wallet = getOrCreateWallet(user.getId());

        // Create pending transaction
        WalletTransaction transaction = new WalletTransaction(
            wallet.getId(), user.getId(), "CREDIT", "DEPOSIT", 
            amount, "real_money", idempotencyKey
        );
        transaction.setMetadata(Map.of("method", method));
        transaction = transactionRepository.save(transaction);

        return Map.of(
            "transaction_id", transaction.getId(),
            "status", "PENDING",
            "amount", amount
        );
    }

    @Transactional
    public Map<String, Object> completeDeposit(String transactionId) {
        WalletTransaction transaction = transactionRepository.findById(transactionId)
            .orElseThrow(() -> new RuntimeException("Transaction not found"));

        if (!"PENDING".equals(transaction.getStatus())) {
            return Map.of("status", transaction.getStatus());
        }

        Wallet wallet = walletRepository.findById(transaction.getWalletId())
            .orElseThrow(() -> new RuntimeException("Wallet not found"));

        // Credit wallet
        wallet.addBalance(transaction.getBalanceType(), transaction.getAmount());
        walletRepository.save(wallet);

        // Update transaction
        transaction.setStatus("COMPLETED");
        transaction.setProcessedAt(LocalDateTime.now());
        transactionRepository.save(transaction);

        return Map.of("status", "COMPLETED", "new_balance", wallet.getBalance(transaction.getBalanceType()));
    }

    @Transactional
    public Map<String, Object> spend(String userEmail, Long amount, String balanceType, 
                                   String purpose, String idempotencyKey) {
        // Check idempotency
        Optional<WalletTransaction> existing = transactionRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            return Map.of("transaction_id", existing.get().getId(), "status", existing.get().getStatus());
        }

        User user = userService.getUserByEmail(userEmail);
        Wallet wallet = getOrCreateWallet(user.getId());

        // Check balance
        if (wallet.getBalance(balanceType) < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        // Deduct balance
        wallet.deductBalance(balanceType, amount);
        walletRepository.save(wallet);

        // Create transaction
        WalletTransaction transaction = new WalletTransaction(
            wallet.getId(), user.getId(), "DEBIT", "PURCHASE", 
            amount, balanceType, idempotencyKey
        );
        transaction.setMetadata(Map.of("purpose", purpose));
        transaction.setStatus("COMPLETED");
        transaction.setProcessedAt(LocalDateTime.now());
        transaction = transactionRepository.save(transaction);

        return Map.of(
            "transaction_id", transaction.getId(),
            "status", "COMPLETED",
            "new_balance", wallet.getBalance(balanceType)
        );
    }

    @Transactional
    public Map<String, Object> lockFunds(String userEmail, Long amount, String balanceType, 
                                       String contestId, String idempotencyKey) {
        User user = userService.getUserByEmail(userEmail);
        Wallet wallet = getOrCreateWallet(user.getId());

        // Check balance
        if (wallet.getBalance(balanceType) < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        // Move to locked
        wallet.deductBalance(balanceType, amount);
        wallet.addBalance("locked", amount);
        walletRepository.save(wallet);

        // Create transaction
        WalletTransaction transaction = new WalletTransaction(
            wallet.getId(), user.getId(), "DEBIT", "LOCK", 
            amount, balanceType, idempotencyKey
        );
        transaction.setMetadata(Map.of("contest_id", contestId, "original_type", balanceType));
        transaction.setStatus("COMPLETED");
        transaction.setProcessedAt(LocalDateTime.now());
        transactionRepository.save(transaction);

        return Map.of("status", "LOCKED", "locked_amount", amount);
    }

    public Page<WalletTransaction> getTransactionHistory(String userEmail, Pageable pageable) {
        User user = userService.getUserByEmail(userEmail);
        return transactionRepository.findByUserIdOrderByCreatedAtDesc(user.getId(), pageable);
    }

    public Map<String, Object> getPaymentHistory(String userEmail, int page, int limit) {
        User user = userService.getUserByEmail(userEmail);
        
        // Get payment transactions (deposits)
        Page<WalletTransaction> payments = transactionRepository.findByUserIdAndTxSubtypeOrderByCreatedAtDesc(
            user.getId(), "DEPOSIT", org.springframework.data.domain.PageRequest.of(page, limit));
        
        return Map.of(
            "payments", payments.getContent(),
            "total_pages", payments.getTotalPages(),
            "total_elements", payments.getTotalElements(),
            "current_page", page
        );
    }

    private String formatAmount(Long amount) {
        return String.format("%.2f", amount / 100.0);
    }
}