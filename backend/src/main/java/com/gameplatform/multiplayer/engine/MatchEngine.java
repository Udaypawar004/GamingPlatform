package com.gameplatform.multiplayer.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class MatchEngine {
    
    private final Map<String, GameState> activeMatches = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(10);
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public static class GameState {
        private String roomId;
        private String mode;
        private double targetTime;
        private long startTime;
        private Map<String, PlayerState> players = new HashMap<>();
        private String phase = "waiting"; // waiting, running, finished
        private int sequenceNumber = 0;
        private List<GameEvent> events = new ArrayList<>();
        
        public static class PlayerState {
            private String userId;
            private String status = "ready"; // ready, playing, finished
            private Double submittedTime;
            private long submitTimestamp;
            private double accuracy;
            
            public String getUserId() { return userId; }
            public void setUserId(String userId) { this.userId = userId; }
            public String getStatus() { return status; }
            public void setStatus(String status) { this.status = status; }
            public Double getSubmittedTime() { return submittedTime; }
            public void setSubmittedTime(Double submittedTime) { this.submittedTime = submittedTime; }
            public long getSubmitTimestamp() { return submitTimestamp; }
            public void setSubmitTimestamp(long submitTimestamp) { this.submitTimestamp = submitTimestamp; }
            public double getAccuracy() { return accuracy; }
            public void setAccuracy(double accuracy) { this.accuracy = accuracy; }
        }
        
        public static class GameEvent {
            private int seq;
            private LocalDateTime timestamp;
            private String type;
            private String userId;
            private Map<String, Object> data;
            private String stateHash;
            
            public int getSeq() { return seq; }
            public void setSeq(int seq) { this.seq = seq; }
            public LocalDateTime getTimestamp() { return timestamp; }
            public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
            public String getType() { return type; }
            public void setType(String type) { this.type = type; }
            public String getUserId() { return userId; }
            public void setUserId(String userId) { this.userId = userId; }
            public Map<String, Object> getData() { return data; }
            public void setData(Map<String, Object> data) { this.data = data; }
            public String getStateHash() { return stateHash; }
            public void setStateHash(String stateHash) { this.stateHash = stateHash; }
        }
        
        // Getters and setters
        public String getRoomId() { return roomId; }
        public void setRoomId(String roomId) { this.roomId = roomId; }
        public String getMode() { return mode; }
        public void setMode(String mode) { this.mode = mode; }
        public double getTargetTime() { return targetTime; }
        public void setTargetTime(double targetTime) { this.targetTime = targetTime; }
        public long getStartTime() { return startTime; }
        public void setStartTime(long startTime) { this.startTime = startTime; }
        public Map<String, PlayerState> getPlayers() { return players; }
        public void setPlayers(Map<String, PlayerState> players) { this.players = players; }
        public String getPhase() { return phase; }
        public void setPhase(String phase) { this.phase = phase; }
        public int getSequenceNumber() { return sequenceNumber; }
        public void setSequenceNumber(int sequenceNumber) { this.sequenceNumber = sequenceNumber; }
        public List<GameEvent> getEvents() { return events; }
        public void setEvents(List<GameEvent> events) { this.events = events; }
    }
    
    public String startMatch(String roomId, List<String> playerIds, String mode, double targetTime) {
        GameState gameState = new GameState();
        gameState.setRoomId(roomId);
        gameState.setMode(mode);
        gameState.setTargetTime(targetTime);
        gameState.setStartTime(System.currentTimeMillis());
        
        // Initialize players
        for (String playerId : playerIds) {
            GameState.PlayerState playerState = new GameState.PlayerState();
            playerState.setUserId(playerId);
            gameState.getPlayers().put(playerId, playerState);
        }
        
        activeMatches.put(roomId, gameState);
        
        // Start game tick for real-time mode
        if ("real_time".equals(mode)) {
            startGameTick(roomId);
        }
        
        // Record start event
        recordEvent(gameState, "match_started", null, Map.of("target_time", targetTime));
        
        return roomId;
    }
    
    public Map<String, Object> processPlayerInput(String roomId, String userId, String action, Map<String, Object> params) {
        GameState gameState = activeMatches.get(roomId);
        if (gameState == null) {
            return Map.of("error", "Match not found");
        }
        
        GameState.PlayerState playerState = gameState.getPlayers().get(userId);
        if (playerState == null) {
            return Map.of("error", "Player not in match");
        }
        
        // Validate input timing
        long currentTime = System.currentTimeMillis();
        long gameElapsed = currentTime - gameState.getStartTime();
        
        if ("stop_timer".equals(action)) {
            Double clientTime = (Double) params.get("elapsed_ms");
            if (clientTime == null) {
                return Map.of("error", "Missing elapsed_ms parameter");
            }
            
            // Server authoritative timing - use server time as ground truth
            double serverTime = gameElapsed / 1000.0;
            double accuracy = Math.abs(serverTime - gameState.getTargetTime());
            
            playerState.setSubmittedTime(serverTime);
            playerState.setSubmitTimestamp(currentTime);
            playerState.setAccuracy(accuracy);
            playerState.setStatus("finished");
            
            // Record event
            recordEvent(gameState, "player_input", userId, Map.of(
                "action", action,
                "client_time", clientTime,
                "server_time", serverTime,
                "accuracy", accuracy
            ));
            
            // Check if match is complete
            boolean allFinished = gameState.getPlayers().values().stream()
                .allMatch(p -> "finished".equals(p.getStatus()));
                
            if (allFinished) {
                finishMatch(gameState);
            }
            
            return Map.of("status", "accepted", "server_time", serverTime, "accuracy", accuracy);
        }
        
        return Map.of("error", "Unknown action: " + action);
    }
    
    private void startGameTick(String roomId) {
        scheduler.scheduleAtFixedRate(() -> {
            GameState gameState = activeMatches.get(roomId);
            if (gameState != null && "running".equals(gameState.getPhase())) {
                broadcastGameTick(gameState);
            }
        }, 0, 50, TimeUnit.MILLISECONDS); // 20 TPS
    }
    
    private void broadcastGameTick(GameState gameState) {
        long currentTime = System.currentTimeMillis();
        double elapsed = (currentTime - gameState.getStartTime()) / 1000.0;
        
        Map<String, Object> tickData = Map.of(
            "type", "game_tick",
            "seq", gameState.getSequenceNumber(),
            "server_ts", LocalDateTime.now(),
            "elapsed", elapsed,
            "target_time", gameState.getTargetTime()
        );
        
        // In a real implementation, this would broadcast to WebSocket connections
        // For now, we just increment sequence number
        gameState.setSequenceNumber(gameState.getSequenceNumber() + 1);
    }
    
    private void finishMatch(GameState gameState) {
        gameState.setPhase("finished");
        
        // Calculate results
        Map<String, Object> results = calculateResults(gameState);
        
        // Record finish event
        recordEvent(gameState, "match_finished", null, results);
        
        // Remove from active matches
        activeMatches.remove(gameState.getRoomId());
        
        // In a real implementation, this would trigger payout processing
        System.out.println("Match finished: " + gameState.getRoomId() + " Results: " + results);
    }
    
    private Map<String, Object> calculateResults(GameState gameState) {
        Map<String, Object> scores = new HashMap<>();
        Map<String, Double> payouts = new HashMap<>();
        String winner = null;
        double bestAccuracy = Double.MAX_VALUE;
        
        // Find winner (best accuracy)
        for (Map.Entry<String, GameState.PlayerState> entry : gameState.getPlayers().entrySet()) {
            String userId = entry.getKey();
            GameState.PlayerState player = entry.getValue();
            
            scores.put(userId, Map.of(
                "submitted_time", player.getSubmittedTime(),
                "accuracy", player.getAccuracy(),
                "target_time", gameState.getTargetTime()
            ));
            
            if (player.getAccuracy() < bestAccuracy) {
                bestAccuracy = player.getAccuracy();
                winner = userId;
            }
        }
        
        // Calculate payouts (winner takes 80%, others get 20% split)
        double totalPot = gameState.getPlayers().size() * 100.0; // Assuming 100 entry fee
        for (String userId : gameState.getPlayers().keySet()) {
            if (userId.equals(winner)) {
                payouts.put(userId, totalPot * 0.8);
            } else {
                payouts.put(userId, totalPot * 0.2 / (gameState.getPlayers().size() - 1));
            }
        }
        
        return Map.of(
            "winner", winner,
            "scores", scores,
            "payouts", payouts
        );
    }
    
    private void recordEvent(GameState gameState, String eventType, String userId, Map<String, Object> data) {
        GameState.GameEvent event = new GameState.GameEvent();
        event.setSeq(gameState.getSequenceNumber());
        event.setTimestamp(LocalDateTime.now());
        event.setType(eventType);
        event.setUserId(userId);
        event.setData(data);
        event.setStateHash(calculateStateHash(gameState));
        
        gameState.getEvents().add(event);
        gameState.setSequenceNumber(gameState.getSequenceNumber() + 1);
    }
    
    private String calculateStateHash(GameState gameState) {
        try {
            String stateJson = objectMapper.writeValueAsString(gameState);
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(stateJson.getBytes());
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return "hash_error";
        }
    }
    
    public GameState getMatchState(String roomId) {
        return activeMatches.get(roomId);
    }
    
    public Map<String, Object> getMatchReplay(String roomId) {
        GameState gameState = activeMatches.get(roomId);
        if (gameState == null) {
            return Map.of("error", "Match not found");
        }
        
        return Map.of(
            "room_id", roomId,
            "events", gameState.getEvents(),
            "final_state", gameState
        );
    }
}