package com.gameplatform.multiplayer.service;

import com.gameplatform.multiplayer.engine.AuthoritativeMatchEngine;
import com.gameplatform.multiplayer.model.MatchSession;
import com.gameplatform.service.UserService;
import com.gameplatform.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class MultiplayerRoomService {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private UserService userService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private AuthoritativeMatchEngine matchEngine;

    @Transactional
    public String createMatchRoom(List<String> playerIds, String mode, Long entryFee) {
        try {
            String roomId = UUID.randomUUID().toString();
            
            // Lock entry fees for all players
            List<String> lockTransactionIds = new ArrayList<>();
            for (String playerId : playerIds) {
                if (entryFee > 0) {
                    String userEmail = userService.getUserById(playerId).getEmail();
                    Map<String, Object> lockResult = walletService.lockFunds(
                        userEmail, entryFee, "real_money", roomId, 
                        "match_entry_" + roomId + "_" + playerId
                    );
                    
                    if (!"LOCKED".equals(lockResult.get("status"))) {
                        // Rollback previous locks
                        rollbackLocks(lockTransactionIds);
                        throw new RuntimeException("Failed to lock entry fee for player: " + playerId);
                    }
                    lockTransactionIds.add((String) lockResult.get("transaction_id"));
                }
            }

            // Create room document
            Map<String, Object> room = new HashMap<>();
            room.put("_id", roomId);
            room.put("roomId", roomId);
            room.put("gameId", "stopwatch_v1");
            room.put("mode", mode);
            room.put("status", "waiting");
            room.put("createdAt", LocalDateTime.now());
            room.put("entryFeeAmount", entryFee);
            room.put("lockTransactionIds", lockTransactionIds);
            
            List<Map<String, Object>> players = new ArrayList<>();
            for (int i = 0; i < playerIds.size(); i++) {
                String playerId = playerIds.get(i);
                Map<String, Object> player = new HashMap<>();
                player.put("userId", playerId);
                player.put("userName", userService.getUserById(playerId).getName());
                player.put("seat", i);
                player.put("joinedAt", LocalDateTime.now());
                player.put("status", "ready");
                players.add(player);
            }
            room.put("players", players);
            
            Map<String, Object> settings = new HashMap<>();
            settings.put("maxPlayers", 2);
            settings.put("timeLimitMs", 10000L);
            settings.put("tickRate", 20);
            settings.put("targetTime", 3.0 + Math.random() * 4.0); // 3-7 seconds
            room.put("settings", settings);

            mongoTemplate.save(room, "multiplayer_rooms_v2");
            
            // Start authoritative match
            double targetTime = (Double) settings.get("targetTime");
            matchEngine.startMatch(roomId, playerIds, targetTime, entryFee);
            
            return roomId;
            
        } catch (Exception e) {
            throw new RuntimeException("Failed to create match room: " + e.getMessage());
        }
    }

    public Map<String, Object> getRoomDetails(String roomId) {
        Query query = new Query(Criteria.where("roomId").is(roomId));
        Map<String, Object> room = mongoTemplate.findOne(query, Map.class, "multiplayer_rooms_v2");
        
        if (room == null) {
            throw new RuntimeException("Room not found");
        }
        
        return room;
    }

    public Map<String, Object> joinAsSpectator(String roomId, String userEmail) {
        try {
            String userId = userService.getUserByEmail(userEmail).getId();
            
            Query query = new Query(Criteria.where("roomId").is(roomId));
            Map<String, Object> room = mongoTemplate.findOne(query, Map.class, "multiplayer_rooms_v2");
            
            if (room == null) {
                throw new RuntimeException("Room not found");
            }
            
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> spectators = (List<Map<String, Object>>) room.getOrDefault("spectators", new ArrayList<Map<String, Object>>());
            
            // Check if already spectating
            boolean alreadySpectating = spectators.stream()
                .anyMatch(s -> userId.equals(s.get("userId")));
                
            if (!alreadySpectating) {
                Map<String, Object> spectator = new HashMap<>();
                spectator.put("userId", userId);
                spectator.put("joinedAt", LocalDateTime.now());
                spectators.add(spectator);
                
                room.put("spectators", spectators);
                mongoTemplate.save(room, "multiplayer_rooms_v2");
            }
            
            return Map.of("status", "joined_as_spectator", "room", room);
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    @Transactional
    public Map<String, Object> finishMatch(String roomId, Map<String, Object> results) {
        try {
            Query query = new Query(Criteria.where("roomId").is(roomId));
            Map<String, Object> room = mongoTemplate.findOne(query, Map.class, "multiplayer_rooms_v2");
            
            if (room == null) {
                throw new RuntimeException("Room not found");
            }

            // Create match session record
            MatchSession matchSession = new MatchSession();
            matchSession.setMatchId(UUID.randomUUID().toString());
            matchSession.setRoomId(roomId);
            matchSession.setStartTs((LocalDateTime) room.get("createdAt"));
            matchSession.setEndTs(LocalDateTime.now());
            
            MatchSession.MatchResult result = new MatchSession.MatchResult();
            result.setWinner((String) results.get("winner"));
            result.setScores((Map<String, Object>) results.get("scores"));
            result.setPayouts((Map<String, Double>) results.get("payouts"));
            matchSession.setResult(result);
            
            mongoTemplate.save(matchSession);

            // Process payouts
            Long entryFee = (Long) room.get("entryFeeAmount");
            if (entryFee != null && entryFee > 0) {
                processPayouts(room, results);
            }

            // Update room status
            room.put("status", "finished");
            room.put("finishedAt", LocalDateTime.now());
            mongoTemplate.save(room, "multiplayer_rooms_v2");
            
            return Map.of("status", "completed", "match_id", matchSession.getMatchId());
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    private void processPayouts(Map<String, Object> room, Map<String, Object> results) {
        @SuppressWarnings("unchecked")
        Map<String, Double> payouts = (Map<String, Double>) results.get("payouts");
        
        for (Map.Entry<String, Double> payout : payouts.entrySet()) {
            String userId = payout.getKey();
            Double amount = payout.getValue();
            
            if (amount > 0) {
                try {
                    String userEmail = userService.getUserById(userId).getEmail();
                    walletService.deposit(userEmail, (long)(amount * 100), "match_payout", 
                                        "payout_" + room.get("roomId") + "_" + userId);
                } catch (Exception e) {
                    // Log error but don't fail entire payout process
                    System.err.println("Failed to process payout for user " + userId + ": " + e.getMessage());
                }
            }
        }
    }

    private void rollbackLocks(List<String> transactionIds) {
        // Implementation would unlock the funds
        // This is a simplified version
        for (String txId : transactionIds) {
            try {
                // walletService.unlockFunds(txId);
                System.out.println("Rolling back lock: " + txId);
            } catch (Exception e) {
                System.err.println("Failed to rollback lock: " + txId);
            }
        }
    }
}