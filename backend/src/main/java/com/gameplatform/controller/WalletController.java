package com.gameplatform.controller;

import com.gameplatform.model.WalletTransaction;
import com.gameplatform.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
@CrossOrigin(origins = "*")
public class WalletController {

    @Autowired
    private WalletService walletService;

    @GetMapping
    public ResponseEntity<Map<String, Object>> getWallet(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> wallet = walletService.getWalletBalances(userEmail);
            return ResponseEntity.ok(wallet);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/transactions")
    public ResponseEntity<Page<WalletTransaction>> getTransactions(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            String userEmail = authentication.getName();
            Page<WalletTransaction> transactions = walletService.getTransactionHistory(
                userEmail, PageRequest.of(page, limit));
            return ResponseEntity.ok(transactions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/deposit")
    public ResponseEntity<Map<String, Object>> deposit(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            String userEmail = authentication.getName();
            Long amount = ((Number) request.get("amount")).longValue() * 100; // Convert to paise
            String method = (String) request.get("method");
            String idempotencyKey = (String) request.get("idempotency_key");
            
            Map<String, Object> result = walletService.deposit(userEmail, amount, method, idempotencyKey);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/spend")
    public ResponseEntity<Map<String, Object>> spend(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            String userEmail = authentication.getName();
            Long amount = ((Number) request.get("amount")).longValue() * 100; // Convert to paise
            String balanceType = (String) request.get("balance_type");
            String purpose = (String) request.get("purpose");
            String idempotencyKey = (String) request.get("idempotency_key");
            
            Map<String, Object> result = walletService.spend(userEmail, amount, balanceType, purpose, idempotencyKey);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/lock")
    public ResponseEntity<Map<String, Object>> lockFunds(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            String userEmail = authentication.getName();
            Long amount = ((Number) request.get("amount")).longValue() * 100; // Convert to paise
            String balanceType = (String) request.get("balance_type");
            String contestId = (String) request.get("contest_id");
            String idempotencyKey = (String) request.get("idempotency_key");
            
            Map<String, Object> result = walletService.lockFunds(userEmail, amount, balanceType, contestId, idempotencyKey);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/payment-history")
    public ResponseEntity<Map<String, Object>> getPaymentHistory(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int limit) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> result = walletService.getPaymentHistory(userEmail, page, limit);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}