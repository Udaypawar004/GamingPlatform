package com.gameplatform.service;

import com.gameplatform.dto.WithdrawRequest;
import com.gameplatform.model.User;
import com.gameplatform.model.Withdrawal;
import com.gameplatform.repository.WithdrawalRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class WithdrawalService {

    @Autowired
    private WithdrawalRepository withdrawalRepository;

    @Autowired
    private UserService userService;

    public Map<String, Object> requestWithdrawal(String userEmail, WithdrawRequest request) {
        User user = userService.getUserByEmail(userEmail);

        // Validate balance
        if (user.getBalance() < request.getAmount()) {
            throw new RuntimeException("Insufficient balance");
        }

        // Validate minimum withdrawal
        if (request.getAmount() < 10) {
            throw new RuntimeException("Minimum withdrawal amount is ₹10");
        }

        // Deduct amount from user balance
        user.setBalance(user.getBalance() - request.getAmount());
        userService.saveUser(user);

        // Create withdrawal request
        Withdrawal withdrawal = new Withdrawal(user.getId(), request.getAmount(), request.getUpiId());
        withdrawalRepository.save(withdrawal);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Withdrawal request submitted successfully");
        response.put("withdrawalId", withdrawal.getId());
        response.put("amount", request.getAmount());
        response.put("upiId", request.getUpiId());
        response.put("status", withdrawal.getStatus());
        response.put("newBalance", user.getBalance());
        return response;
    }

    public List<Withdrawal> getUserWithdrawals(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        return withdrawalRepository.findByUserIdOrderByRequestedAtDesc(user.getId());
    }

    public Map<String, Object> processWithdrawal(String withdrawalId, String status) {
        Withdrawal withdrawal = withdrawalRepository.findById(withdrawalId)
            .orElseThrow(() -> new RuntimeException("Withdrawal not found"));

        withdrawal.setStatus(status);
        withdrawal.setProcessedAt(LocalDateTime.now());
        withdrawalRepository.save(withdrawal);

        // If failed, refund to user
        if ("FAILED".equals(status)) {
            User user = userService.getUserByEmail(
                userService.getUserById(withdrawal.getUserId()).getEmail());
            user.setBalance(user.getBalance() + withdrawal.getAmount());
            userService.saveUser(user);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Withdrawal " + status.toLowerCase());
        response.put("withdrawalId", withdrawalId);
        response.put("status", status);
        return response;
    }
}