package com.gameplatform.multiplayer.service;

import com.gameplatform.multiplayer.model.MatchSession;
import com.gameplatform.service.UserService;
import com.gameplatform.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class MatchmakingService {

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private UserService userService;

    @Autowired
    private WalletService walletService;

    @Autowired
    private MultiplayerRoomService roomService;

    private static final String MATCHMAKING_QUEUE = "matchmaking:stopwatch:";
    private static final long MATCH_TIMEOUT_SECONDS = 30;

    public Map<String, Object> joinMatchmaking(String userEmail, String gameId, 
                                             Long entryFee, String skillLevel) {
        try {
            String userId = userService.getUserByEmail(userEmail).getId();
            String queueKey = MATCHMAKING_QUEUE + skillLevel;
            
            // Check if already in queue
            if (isUserInQueue(userId)) {
                return Map.of("status", "already_queued");
            }

            // Add to matchmaking queue with timestamp
            long timestamp = System.currentTimeMillis();
            String playerData = userId + ":" + entryFee + ":" + timestamp;
            
            redisTemplate.opsForZSet().add(queueKey, playerData, timestamp);
            redisTemplate.expire(queueKey, MATCH_TIMEOUT_SECONDS, TimeUnit.SECONDS);

            // Try to find match immediately
            String matchId = tryCreateMatch(queueKey, entryFee);
            
            if (matchId != null) {
                return Map.of("status", "matched", "match_id", matchId);
            }

            return Map.of("status", "queued", "estimated_wait", 15);
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> leaveMatchmaking(String userEmail) {
        try {
            String userId = userService.getUserByEmail(userEmail).getId();
            removeUserFromAllQueues(userId);
            return Map.of("status", "removed");
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    private String tryCreateMatch(String queueKey, Long entryFee) {
        Set<String> players = redisTemplate.opsForZSet().range(queueKey, 0, 1);
        
        if (players.size() >= 2) {
            List<String> playerList = new ArrayList<>(players);
            String player1Data = playerList.get(0);
            String player2Data = playerList.get(1);
            
            String player1Id = player1Data.split(":")[0];
            String player2Id = player2Data.split(":")[0];
            
            // Remove from queue
            redisTemplate.opsForZSet().remove(queueKey, player1Data, player2Data);
            
            // Create match room
            return roomService.createMatchRoom(Arrays.asList(player1Id, player2Id), 
                                             "real_time", entryFee);
        }
        
        return null;
    }

    private boolean isUserInQueue(String userId) {
        // Check all skill level queues
        String[] skillLevels = {"BEGINNER", "EASY", "MEDIUM", "HARD", "PROFESSIONAL", "ELITE"};
        
        for (String skill : skillLevels) {
            String queueKey = MATCHMAKING_QUEUE + skill;
            Set<String> players = redisTemplate.opsForZSet().range(queueKey, 0, -1);
            
            for (String playerData : players) {
                if (playerData.startsWith(userId + ":")) {
                    return true;
                }
            }
        }
        return false;
    }

    private void removeUserFromAllQueues(String userId) {
        String[] skillLevels = {"BEGINNER", "EASY", "MEDIUM", "HARD", "PROFESSIONAL", "ELITE"};
        
        for (String skill : skillLevels) {
            String queueKey = MATCHMAKING_QUEUE + skill;
            Set<String> players = redisTemplate.opsForZSet().range(queueKey, 0, -1);
            
            for (String playerData : players) {
                if (playerData.startsWith(userId + ":")) {
                    redisTemplate.opsForZSet().remove(queueKey, playerData);
                }
            }
        }
    }

    public Map<String, Object> getQueueStatus(String userEmail) {
        try {
            String userId = userService.getUserByEmail(userEmail).getId();
            
            if (isUserInQueue(userId)) {
                return Map.of("status", "queued", "position", getQueuePosition(userId));
            }
            
            return Map.of("status", "not_queued");
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    private int getQueuePosition(String userId) {
        String[] skillLevels = {"BEGINNER", "EASY", "MEDIUM", "HARD", "PROFESSIONAL", "ELITE"};
        
        for (String skill : skillLevels) {
            String queueKey = MATCHMAKING_QUEUE + skill;
            Set<String> players = redisTemplate.opsForZSet().range(queueKey, 0, -1);
            
            int position = 0;
            for (String playerData : players) {
                if (playerData.startsWith(userId + ":")) {
                    return position + 1;
                }
                position++;
            }
        }
        return -1;
    }
}