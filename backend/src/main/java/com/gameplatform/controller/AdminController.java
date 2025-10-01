package com.gameplatform.controller;

import com.gameplatform.model.Voucher;
import com.gameplatform.repository.VoucherRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
public class AdminController {

    @Autowired
    private VoucherRepository voucherRepository;

    @PostMapping("/create-sample-vouchers")
    public ResponseEntity<Map<String, Object>> createSampleVouchers() {
        List<Voucher> vouchers = new ArrayList<>();
        
        // Create sample vouchers
        Voucher welcome50 = new Voucher("WELCOME50", 50, "FIXED", LocalDateTime.now().plusDays(30));
        welcome50.setUsageLimit(100);
        vouchers.add(welcome50);
        
        Voucher bonus100 = new Voucher("BONUS100", 100, "FIXED", LocalDateTime.now().plusDays(7));
        bonus100.setUsageLimit(50);
        vouchers.add(bonus100);
        
        Voucher double20 = new Voucher("DOUBLE20", 20, "PERCENTAGE", LocalDateTime.now().plusDays(15));
        double20.setUsageLimit(25);
        vouchers.add(double20);
        
        // Save to database
        voucherRepository.saveAll(vouchers);
        
        return ResponseEntity.ok(Map.of(
            "message", "Sample vouchers created successfully",
            "vouchers", List.of("WELCOME50", "BONUS100", "DOUBLE20")
        ));
    }
}