package com.gameplatform.controller;

import com.gameplatform.service.AchievementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/achievements")
@CrossOrigin(origins = "*")
public class AchievementController {

    @Autowired
    private AchievementService achievementService;

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getUserAchievements(Authentication authentication) {
        try {
            String email = authentication.getName();
            List<Map<String, Object>> achievements = achievementService.getUserAchievements(email);
            return ResponseEntity.ok(achievements);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}