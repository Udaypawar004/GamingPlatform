package com.gameplatform.controller;

import com.gameplatform.dto.RedeemVoucherRequest;
import com.gameplatform.model.VoucherRedemption;
import com.gameplatform.service.VoucherService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/voucher")
@CrossOrigin(origins = "*")
public class VoucherController {

    @Autowired
    private VoucherService voucherService;

    @PostMapping("/redeem")
    public ResponseEntity<Map<String, Object>> redeemVoucher(
            Authentication authentication,
            @Valid @RequestBody RedeemVoucherRequest request) {
        try {
            String email = authentication.getName();
            Map<String, Object> response = voucherService.redeemVoucher(email, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<VoucherRedemption>> getRedemptionHistory(Authentication authentication) {
        try {
            String email = authentication.getName();
            List<VoucherRedemption> history = voucherService.getUserRedemptions(email);
            return ResponseEntity.ok(history);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}