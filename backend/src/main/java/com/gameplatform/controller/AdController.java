package com.gameplatform.controller;

import com.gameplatform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ads")
@CrossOrigin(origins = "*")
public class AdController {

    @Autowired
    private UserService userService;

    @PostMapping("/reward")
    public ResponseEntity<Map<String, Object>> claimAdReward(Authentication authentication) {
        try {
            // Ad rewards disabled in direct payment mode
            return ResponseEntity.badRequest().body(Map.of("error", "Ad rewards not available in direct payment mode"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}