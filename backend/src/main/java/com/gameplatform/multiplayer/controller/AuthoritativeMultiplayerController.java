package com.gameplatform.multiplayer.controller;

import com.gameplatform.multiplayer.engine.AuthoritativeMatchEngine;
import com.gameplatform.multiplayer.service.MatchmakingService;
import com.gameplatform.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/multiplayer/auth")
@CrossOrigin(origins = "*")
public class AuthoritativeMultiplayerController {

    @Autowired
    private MatchmakingService matchmakingService;

    @Autowired
    private AuthoritativeMatchEngine matchEngine;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/matchmaking/join")
    public ResponseEntity<Map<String, Object>> joinMatchmaking(
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, Object> request) {
        try {
            String userEmail = jwtUtil.extractUsername(token.substring(7));
            String gameId = (String) request.get("gameId");
            Long entryFee = Long.valueOf(request.get("entryFee").toString());
            String skillLevel = (String) request.get("skillLevel");

            Map<String, Object> result = matchmakingService.joinMatchmaking(userEmail, gameId, entryFee, skillLevel);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/matchmaking/leave")
    public ResponseEntity<Map<String, Object>> leaveMatchmaking(@RequestHeader("Authorization") String token) {
        try {
            String userEmail = jwtUtil.extractUsername(token.substring(7));
            Map<String, Object> result = matchmakingService.leaveMatchmaking(userEmail);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/matchmaking/status")
    public ResponseEntity<Map<String, Object>> getMatchmakingStatus(@RequestHeader("Authorization") String token) {
        try {
            String userEmail = jwtUtil.extractUsername(token.substring(7));
            Map<String, Object> result = matchmakingService.getQueueStatus(userEmail);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/match/{matchId}/submit")
    public ResponseEntity<Map<String, Object>> submitTime(
            @PathVariable String matchId,
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, Object> request) {
        try {
            String userEmail = jwtUtil.extractUsername(token.substring(7));
            String userId = getUserIdFromEmail(userEmail);
            
            Double submittedTime = Double.valueOf(request.get("submittedTime").toString());
            String inputHash = (String) request.get("inputHash");

            Map<String, Object> result = matchEngine.submitTime(matchId, userId, submittedTime, inputHash);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/match/{matchId}/ready")
    public ResponseEntity<Map<String, Object>> setReady(
            @PathVariable String matchId,
            @RequestHeader("Authorization") String token) {
        try {
            String userEmail = jwtUtil.extractUsername(token.substring(7));
            String userId = getUserIdFromEmail(userEmail);

            Map<String, Object> result = matchEngine.setPlayerReady(matchId, userId);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/match/{matchId}/state")
    public ResponseEntity<Map<String, Object>> getMatchState(@PathVariable String matchId) {
        try {
            Map<String, Object> result = matchEngine.getMatchState(matchId);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    private String getUserIdFromEmail(String email) {
        return email;
    }
}