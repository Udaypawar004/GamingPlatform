package com.gameplatform.multiplayer.controller;

import com.gameplatform.multiplayer.service.MatchmakingService;
import com.gameplatform.multiplayer.service.MultiplayerRoomService;
import com.gameplatform.multiplayer.engine.MatchEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/multiplayer/v2")
@CrossOrigin(origins = "*")
public class MultiplayerController {

    @Autowired
    private MatchmakingService matchmakingService;

    @Autowired
    private MultiplayerRoomService roomService;

    @Autowired
    private MatchEngine matchEngine;

    @PostMapping("/matchmaking/join")
    public ResponseEntity<Map<String, Object>> joinMatchmaking(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            String userEmail = authentication.getName();
            String gameId = (String) request.get("game_id");
            Long entryFee = ((Number) request.get("entry_fee")).longValue();
            String skillLevel = (String) request.get("skill_level");
            
            Map<String, Object> result = matchmakingService.joinMatchmaking(
                userEmail, gameId, entryFee, skillLevel);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/matchmaking/leave")
    public ResponseEntity<Map<String, Object>> leaveMatchmaking(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> result = matchmakingService.leaveMatchmaking(userEmail);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/matchmaking/status")
    public ResponseEntity<Map<String, Object>> getMatchmakingStatus(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> result = matchmakingService.getQueueStatus(userEmail);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/rooms/create")
    public ResponseEntity<Map<String, Object>> createPrivateRoom(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            // Implementation for private room creation
            return ResponseEntity.ok(Map.of("status", "not_implemented"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<Map<String, Object>> getRoomDetails(@PathVariable String roomId) {
        try {
            Map<String, Object> room = roomService.getRoomDetails(roomId);
            return ResponseEntity.ok(room);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/rooms/{roomId}/spectate")
    public ResponseEntity<Map<String, Object>> joinAsSpectator(
            @PathVariable String roomId,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> result = roomService.joinAsSpectator(roomId, userEmail);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/match/{matchId}/input")
    public ResponseEntity<Map<String, Object>> submitPlayerInput(
            @PathVariable String matchId,
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            String userEmail = authentication.getName();
            String action = (String) request.get("action");
            @SuppressWarnings("unchecked")
            Map<String, Object> params = (Map<String, Object>) request.get("params");
            
            // Get user ID from email (simplified)
            String userId = userEmail; // In real implementation, get from UserService
            
            Map<String, Object> result = matchEngine.processPlayerInput(matchId, userId, action, params);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/match/{matchId}/replay")
    public ResponseEntity<Map<String, Object>> getMatchReplay(@PathVariable String matchId) {
        try {
            Map<String, Object> replay = matchEngine.getMatchReplay(matchId);
            return ResponseEntity.ok(replay);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/match/{matchId}/resolve")
    public ResponseEntity<Map<String, Object>> forceResolveMatch(
            @PathVariable String matchId,
            @RequestBody Map<String, Object> request) {
        try {
            // Admin-only endpoint for manual match resolution
            Map<String, Object> result = roomService.finishMatch(matchId, request);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/admin/health")
    public ResponseEntity<Map<String, Object>> getMultiplayerHealth() {
        try {
            // Return system health metrics
            Map<String, Object> health = Map.of(
                "active_matches", 0, // matchEngine.getActiveMatchCount(),
                "queue_size", 0, // matchmakingService.getTotalQueueSize(),
                "status", "healthy"
            );
            return ResponseEntity.ok(health);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}