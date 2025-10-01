package com.gameplatform.controller;

import com.gameplatform.dto.CreateRoomRequest;
import com.gameplatform.dto.JoinRoomRequest;
import com.gameplatform.dto.PlayMultiplayerRequest;
import com.gameplatform.model.MultiplayerRoom;
import com.gameplatform.service.MultiplayerGameService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/multiplayer")
@CrossOrigin(origins = "*")
public class MultiplayerGameController {

    @Autowired
    private MultiplayerGameService multiplayerGameService;

    @PostMapping("/create-room")
    public ResponseEntity<Map<String, Object>> createRoom(
            @RequestBody CreateRoomRequest request,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> response = multiplayerGameService.createRoom(userEmail, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/join-room")
    public ResponseEntity<Map<String, Object>> joinRoom(
            @RequestBody JoinRoomRequest request,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> response = multiplayerGameService.joinRoom(userEmail, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/toggle-ready/{roomId}")
    public ResponseEntity<Map<String, Object>> toggleReady(
            @PathVariable String roomId,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> response = multiplayerGameService.toggleReady(userEmail, roomId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/start-game/{roomId}")
    public ResponseEntity<Map<String, Object>> startGame(
            @PathVariable String roomId,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> response = multiplayerGameService.startGame(userEmail, roomId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/play")
    public ResponseEntity<Map<String, Object>> playTurn(
            @RequestBody PlayMultiplayerRequest request,
            Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            Map<String, Object> response = multiplayerGameService.playTurn(userEmail, request);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/room/{roomId}/results")
    public ResponseEntity<Map<String, Object>> getRoomResults(@PathVariable String roomId) {
        try {
            Map<String, Object> response = multiplayerGameService.getRoomResults(roomId);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my-rooms")
    public ResponseEntity<List<MultiplayerRoom>> getUserRooms(Authentication authentication) {
        try {
            String userEmail = authentication.getName();
            List<MultiplayerRoom> rooms = multiplayerGameService.getUserRooms(userEmail);
            return ResponseEntity.ok(rooms);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}