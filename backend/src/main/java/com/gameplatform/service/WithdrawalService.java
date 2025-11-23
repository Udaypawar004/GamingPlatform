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
        // Withdrawal system disabled in direct payment mode
        throw new RuntimeException("Withdrawal system not available in direct payment mode");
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

        // Refund logic disabled in direct payment mode

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Withdrawal " + status.toLowerCase());
        response.put("withdrawalId", withdrawalId);
        response.put("status", status);
        return response;
    }
}