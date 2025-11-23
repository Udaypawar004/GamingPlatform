package com.gameplatform.controller;

import com.gameplatform.model.Payment;
import com.gameplatform.service.PaymentService;
import com.gameplatform.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/create-wallet-order")
    public ResponseEntity<Map<String, Object>> createWalletOrder(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, Double> request) {
        try {
            String email = jwtUtil.extractEmail(token.substring(7));
            double amount = request.get("amount");
            Map<String, Object> response = paymentService.createWalletTopupOrder(email, amount);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyPayment(@RequestBody Map<String, String> request) {
        try {
            String orderId = request.get("orderId");
            String paymentId = request.get("paymentId");
            String signature = request.get("signature");
            
            Map<String, Object> response = paymentService.verifyPayment(orderId, paymentId, signature);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<Payment>> getPaymentHistory(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtUtil.extractEmail(token.substring(7));
            List<Payment> history = paymentService.getUserPayments(email);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}