package com.gameplatform.controller;

import com.gameplatform.dto.WithdrawRequest;
import com.gameplatform.model.Withdrawal;
import com.gameplatform.service.WithdrawalService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/withdrawal")
@CrossOrigin(origins = "*")
public class WithdrawalController {

    @Autowired
    private WithdrawalService withdrawalService;

    @PostMapping("/request")
    public ResponseEntity<Map<String, Object>> requestWithdrawal(
            Authentication authentication,
            @Valid @RequestBody WithdrawRequest request) {
        try {
            String email = authentication.getName();
            Map<String, Object> response = withdrawalService.requestWithdrawal(email, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<Withdrawal>> getWithdrawalHistory(Authentication authentication) {
        try {
            String email = authentication.getName();
            List<Withdrawal> history = withdrawalService.getUserWithdrawals(email);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}