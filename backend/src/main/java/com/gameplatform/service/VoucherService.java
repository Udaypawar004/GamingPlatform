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

        // Calculate amount
        double redeemAmount = voucher.getAmount();
        if ("PERCENTAGE".equals(voucher.getType())) {
            redeemAmount = user.getBalance() * (voucher.getAmount() / 100);
        }

        // Update user balance
        user.setBalance(user.getBalance() + redeemAmount);
        userService.saveUser(user);

        // Update voucher usage
        voucher.setUsedCount(voucher.getUsedCount() + 1);
        voucherRepository.save(voucher);

        // Save redemption record
        VoucherRedemption redemption = new VoucherRedemption(
            user.getId(), voucher.getId(), voucher.getCode(), redeemAmount);
        redemptionRepository.save(redemption);

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Voucher redeemed successfully");
        response.put("amountAdded", redeemAmount);
        response.put("newBalance", user.getBalance());
        return response;
    }

    public List<VoucherRedemption> getUserRedemptions(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        return redemptionRepository.findByUserIdOrderByRedeemedAtDesc(user.getId());
    }
}