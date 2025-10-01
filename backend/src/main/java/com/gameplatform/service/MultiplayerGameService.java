package com.gameplatform.service;

import com.gameplatform.dto.CreateRoomRequest;
import com.gameplatform.dto.JoinRoomRequest;
import com.gameplatform.dto.PlayMultiplayerRequest;
import com.gameplatform.model.MultiplayerRoom;
import com.gameplatform.model.PlayerResult;
import com.gameplatform.model.User;
import com.gameplatform.repository.MultiplayerRoomRepository;
import com.gameplatform.repository.PlayerResultRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MultiplayerGameService {

    @Autowired
    private MultiplayerRoomRepository roomRepository;

    @Autowired
    private PlayerResultRepository playerResultRepository;

    @Autowired
    private UserService userService;

    public Map<String, Object> createRoom(String userEmail, CreateRoomRequest request) {
        User user = userService.getUserByEmail(userEmail);
        
        MultiplayerRoom room = new MultiplayerRoom(user.getId(), user.getName(), 
            request.getGameMode(), request.getMaxPlayers());
        
        // Generate unique room code
        room.setRoomCode(generateRoomCode());
        
        // Generate target time for the room
        double targetTime = 3.00 + (Math.random() * 4.00);
        room.setTargetTime(new BigDecimal(targetTime).setScale(2, RoundingMode.HALF_UP).doubleValue());
        
        room = roomRepository.save(room);
        
        Map<String, Object> response = new HashMap<>();
        response.put("room", room);
        response.put("shareLink", "https://yourapp.com/join/" + room.getRoomCode());
        
        return response;
    }

    public Map<String, Object> joinRoom(String userEmail, JoinRoomRequest request) {
        User user = userService.getUserByEmail(userEmail);
        
        MultiplayerRoom room = roomRepository.findByRoomCode(request.getRoomCode())
            .orElseThrow(() -> new RuntimeException("Room not found"));
        
        if (room.getStatus().equals("COMPLETED")) {
            throw new RuntimeException("Room is already completed");
        }
        
        if (room.getPlayerIds().size() >= room.getMaxPlayers()) {
            throw new RuntimeException("Room is full");
        }
        
        if (room.getPlayerIds().contains(user.getId())) {
            throw new RuntimeException("Already joined this room");
        }
        
        room.getPlayerIds().add(user.getId());
        room.getPlayerNames().add(user.getName());
        roomRepository.save(room);
        
        Map<String, Object> response = new HashMap<>();
        response.put("room", room);
        response.put("message", "Successfully joined room");
        
        return response;
    }

    public Map<String, Object> toggleReady(String userEmail, String roomId) {
        User user = userService.getUserByEmail(userEmail);
        
        MultiplayerRoom room = roomRepository.findById(roomId)
            .orElseThrow(() -> new RuntimeException("Room not found"));
        
        if (!room.getPlayerIds().contains(user.getId())) {
            throw new RuntimeException("You are not in this room");
        }
        
        if (room.getHostUserId().equals(user.getId())) {
            throw new RuntimeException("Host doesn't need to be ready");
        }
        
        // Toggle ready status
        if (room.getReadyPlayerIds().contains(user.getId())) {
            room.getReadyPlayerIds().remove(user.getId());
        } else {
            room.getReadyPlayerIds().add(user.getId());
        }
        
        roomRepository.save(room);
        
        Map<String, Object> response = new HashMap<>();
        response.put("room", room);
        response.put("message", "Ready status updated");
        
        return response;
    }

    public Map<String, Object> startGame(String userEmail, String roomId) {
        User user = userService.getUserByEmail(userEmail);
        
        MultiplayerRoom room = roomRepository.findById(roomId)
            .orElseThrow(() -> new RuntimeException("Room not found"));
        
        if (!room.getHostUserId().equals(user.getId())) {
            throw new RuntimeException("Only host can start the game");
        }
        
        if (room.getPlayerIds().size() < 2) {
            throw new RuntimeException("Need at least 2 players to start");
        }
        
        // Check if all non-host players are ready
        int nonHostPlayers = room.getPlayerIds().size() - 1; // Exclude host
        if (room.getReadyPlayerIds().size() < nonHostPlayers) {
            throw new RuntimeException("All players must be ready before starting");
        }
        
        room.setStatus("IN_PROGRESS");
        room.setStartedAt(LocalDateTime.now());
        roomRepository.save(room);
        
        Map<String, Object> response = new HashMap<>();
        response.put("room", room);
        response.put("message", "Game started");
        
        return response;
    }

    public Map<String, Object> playTurn(String userEmail, PlayMultiplayerRequest request) {
        User user = userService.getUserByEmail(userEmail);
        
        MultiplayerRoom room = roomRepository.findById(request.getRoomId())
            .orElseThrow(() -> new RuntimeException("Room not found"));
        
        if (!room.getStatus().equals("IN_PROGRESS")) {
            throw new RuntimeException("Game is not in progress");
        }
        
        if (!room.getPlayerIds().contains(user.getId())) {
            throw new RuntimeException("You are not in this room");
        }
        
        // Check if it's player's turn (for offline mode)
        if (room.getGameMode().equals("OFFLINE")) {
            String currentPlayerId = room.getPlayerIds().get(room.getCurrentPlayerIndex());
            if (!currentPlayerId.equals(user.getId())) {
                throw new RuntimeException("Not your turn");
            }
        }
        
        // Check if player already played
        List<PlayerResult> existingResults = playerResultRepository.findByRoomIdOrderByRankAsc(room.getId());
        boolean alreadyPlayed = existingResults.stream()
            .anyMatch(result -> result.getUserId().equals(user.getId()));
        
        if (alreadyPlayed) {
            throw new RuntimeException("You have already played");
        }
        
        // Calculate time difference
        double actualTime = new BigDecimal(request.getActualTime())
            .setScale(2, RoundingMode.HALF_UP).doubleValue();
        double timeDifference = Math.abs(actualTime - room.getTargetTime());
        
        // Save player result
        PlayerResult result = new PlayerResult(room.getId(), user.getId(), 
            user.getName(), actualTime, timeDifference);
        playerResultRepository.save(result);
        
        // Move to next player (for offline mode)
        if (room.getGameMode().equals("OFFLINE")) {
            room.setCurrentPlayerIndex((room.getCurrentPlayerIndex() + 1) % room.getPlayerIds().size());
        }
        
        // Check if all players have played
        List<PlayerResult> allResults = playerResultRepository.findByRoomIdOrderByRankAsc(room.getId());
        if (allResults.size() == room.getPlayerIds().size()) {
            // Calculate rankings and complete game
            completeGame(room, allResults);
        } else {
            roomRepository.save(room);
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("result", result);
        response.put("room", room);
        response.put("timeDifference", timeDifference);
        
        return response;
    }

    public Map<String, Object> getRoomResults(String roomId) {
        MultiplayerRoom room = roomRepository.findById(roomId)
            .orElseThrow(() -> new RuntimeException("Room not found"));
        
        List<PlayerResult> results = playerResultRepository.findByRoomIdOrderByRankAsc(roomId);
        
        Map<String, Object> response = new HashMap<>();
        response.put("room", room);
        response.put("results", results);
        response.put("isCompleted", room.getStatus().equals("COMPLETED"));
        
        return response;
    }

    public List<MultiplayerRoom> getUserRooms(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        return roomRepository.findByPlayerIdsContainingOrderByCreatedAtDesc(user.getId());
    }

    private void completeGame(MultiplayerRoom room, List<PlayerResult> results) {
        // Sort by time difference (ascending - closest to target wins)
        results.sort(Comparator.comparingDouble(PlayerResult::getTimeDifference));
        
        // Assign ranks
        for (int i = 0; i < results.size(); i++) {
            results.get(i).setRank(i + 1);
            playerResultRepository.save(results.get(i));
        }
        
        // Complete the room
        room.setStatus("COMPLETED");
        room.setCompletedAt(LocalDateTime.now());
        roomRepository.save(room);
    }

    private String generateRoomCode() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        Random random = new Random();
        
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        
        // Check if code already exists
        if (roomRepository.findByRoomCode(code.toString()).isPresent()) {
            return generateRoomCode(); // Recursive call if code exists
        }
        
        return code.toString();
    }
}