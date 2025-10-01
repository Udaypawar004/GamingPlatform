package com.gameplatform.controller;

import com.gameplatform.dto.GamePlayRequest;
import com.gameplatform.model.GameSession;
import com.gameplatform.service.GameService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/game")
@CrossOrigin(origins = "*")
public class GameController {

    @Autowired
    private GameService gameService;

    @PostMapping("/play")
    public ResponseEntity<Map<String, Object>> playGame(
            Authentication authentication,
            @Valid @RequestBody GamePlayRequest request) {
        try {
            String email = authentication.getName();
            Map<String, Object> response = gameService.playGame(email, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/history")
    public ResponseEntity<List<GameSession>> getGameHistory(Authentication authentication) {
        try {
            String email = authentication.getName();
            List<GameSession> history = gameService.getUserGameHistory(email);
            return ResponseEntity.ok(history != null ? history : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of()); // Return empty list instead of error
        }
    }
    
    @GetMapping("/leaderboard")
    public ResponseEntity<List<Map<String, Object>>> getLeaderboard() {
        try {
            List<Map<String, Object>> leaderboard = gameService.getLeaderboard();
            return ResponseEntity.ok(leaderboard != null ? leaderboard : List.of());
        } catch (Exception e) {
            return ResponseEntity.ok(List.of()); // Return empty list instead of error
        }
    }
    
    @PostMapping("/start")
    public ResponseEntity<Map<String, Object>> startGame(Authentication authentication) {
        try {
            String email = authentication.getName();
            Map<String, Object> gameStart = gameService.startGame(email);
            return ResponseEntity.ok(gameStart);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}