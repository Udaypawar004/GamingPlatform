package com.gameplatform.rewards.controller;

import com.gameplatform.rewards.service.RewardService;
import com.gameplatform.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rewards")
@CrossOrigin(origins = "*")
public class RewardController {

    @Autowired
    private RewardService rewardService;

    @Autowired
    private JwtUtil jwtUtil;

    @GetMapping("/balance")
    public ResponseEntity<Map<String, Object>> getBalance(@RequestHeader("Authorization") String token) {
        try {
            String userEmail = jwtUtil.extractUsername(token.substring(7));
            String userId = getUserIdFromEmail(userEmail);
            
            Map<String, Object> balance = rewardService.getBalance(userId);
            return ResponseEntity.ok(balance);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/daily-login")
    public ResponseEntity<Map<String, Object>> claimDailyLogin(@RequestHeader("Authorization") String token) {
        try {
            String userEmail = jwtUtil.extractUsername(token.substring(7));
            String userId = getUserIdFromEmail(userEmail);
            
            Map<String, Object> result = rewardService.awardDailyLogin(userId);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/admin/refresh-config")
    public ResponseEntity<Map<String, Object>> refreshConfig(@RequestHeader("Authorization") String token) {
        try {
            rewardService.refreshConfig();
            return ResponseEntity.ok(Map.of("status", "config_refreshed"));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String getUserIdFromEmail(String email) {
        return email;
    }
}