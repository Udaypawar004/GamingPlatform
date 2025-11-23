package com.gameplatform.service;

import com.gameplatform.dto.RedeemVoucherRequest;
import com.gameplatform.model.User;
import com.gameplatform.model.Voucher;
import com.gameplatform.model.VoucherRedemption;
import com.gameplatform.repository.VoucherRepository;
import com.gameplatform.repository.VoucherRedemptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class VoucherService {

    @Autowired
    private VoucherRepository voucherRepository;

    @Autowired
    private VoucherRedemptionRepository redemptionRepository;

    @Autowired
    private UserService userService;

    public Map<String, Object> redeemVoucher(String userEmail, RedeemVoucherRequest request) {
        User user = userService.getUserByEmail(userEmail);
        
        // Find voucher
        Optional<Voucher> voucherOpt = voucherRepository.findByCodeAndIsActiveTrueAndExpiresAtAfter(
            request.getCode().toUpperCase(), LocalDateTime.now());
        
        if (voucherOpt.isEmpty()) {
            throw new RuntimeException("Invalid or expired voucher code");
        }

        Voucher voucher = voucherOpt.get();

        // Check if user already redeemed this voucher
        if (redemptionRepository.existsByUserIdAndVoucherId(user.getId(), voucher.getId())) {
            throw new RuntimeException("Voucher already redeemed");
        }

        // Check usage limit
        if (voucher.getUsedCount() >= voucher.getUsageLimit()) {
            throw new RuntimeException("Voucher usage limit exceeded");
        }

        // Voucher system disabled - direct payment model only
        throw new RuntimeException("Voucher system not available in direct payment mode");
    }

    public List<VoucherRedemption> getUserRedemptions(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        return redemptionRepository.findByUserIdOrderByRedeemedAtDesc(user.getId());
    }
}