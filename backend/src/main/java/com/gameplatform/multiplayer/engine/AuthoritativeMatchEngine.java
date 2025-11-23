package com.gameplatform.multiplayer.engine;

import com.gameplatform.multiplayer.model.MatchSession;
import com.gameplatform.rewards.service.RewardService;
import com.gameplatform.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@Component
public class AuthoritativeMatchEngine {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private WalletService walletService;

    @Autowired
    private RewardService rewardService;

    private final Map<String, MatchState> activeMatches = new ConcurrentHashMap<>();
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(4);
    private static final int TICK_RATE = 20; // 20 TPS
    private static final long TICK_INTERVAL_MS = 1000 / TICK_RATE;

    public static class MatchState {
        public String matchId;
        public String roomId;
        public List<String> playerIds;
        public Map<String, PlayerState> players;
        public double targetTime;
        public long startTime;
        public long endTime;
        public String status; // WAITING, ACTIVE, FINISHED
        public Map<String, Object> result;
        public List<String> stateHashes;
        public Long entryFee;

        public MatchState(String matchId, String roomId, List<String> playerIds, double targetTime, Long entryFee) {
            this.matchId = matchId;
            this.roomId = roomId;
            this.playerIds = new ArrayList<>(playerIds);
            this.players = new HashMap<>();
            this.targetTime = targetTime;
            this.status = "WAITING";
            this.stateHashes = new ArrayList<>();
            this.entryFee = entryFee;
            
            for (String playerId : playerIds) {
                players.put(playerId, new PlayerState(playerId));
            }
        }
    }

    public static class PlayerState {
        public String playerId;
        public boolean ready;
        public boolean connected;
        public long lastHeartbeat;
        public Double submittedTime;
        public long submissionTimestamp;
        public String inputHash;

        public PlayerState(String playerId) {
            this.playerId = playerId;
            this.ready = false;
            this.connected = true;
            this.lastHeartbeat = System.currentTimeMillis();
        }
    }

    public Map<String, Object> startMatch(String roomId, List<String> playerIds, double targetTime, Long entryFee) {
        try {
            String matchId = UUID.randomUUID().toString();
            MatchState match = new MatchState(matchId, roomId, playerIds, targetTime, entryFee);
            
            activeMatches.put(matchId, match);
            
            // Start match tick
            scheduler.scheduleAtFixedRate(() -> tickMatch(matchId), 0, TICK_INTERVAL_MS, TimeUnit.MILLISECONDS);
            
            return Map.of("status", "started", "match_id", matchId, "target_time", targetTime);
            
        } catch (Exception e) {
            return Map.of("error", e.getMessage());
        }
    }

    public Map<String, Object> submitTime(String matchId, String playerId, double submittedTime, String inputHash) {
        MatchState match = activeMatches.get(matchId);
        if (match == null) {
            return Map.of("error", "Match not found");
        }

        if (!"ACTIVE".equals(match.status)) {
            return Map.of("error", "Match not active");
        }

        PlayerState player = match.players.get(playerId);
        if (player == null) {
            return Map.of("error", "Player not in match");
        }

        // Server-side validation
        long currentTime = System.currentTimeMillis();
        if (currentTime - match.startTime < 1000) { // Too fast
            return Map.of("error", "Submission too early", "flagged", true);
        }

        // Anti-cheat: validate input hash and timing
        if (!validateInputHash(inputHash, submittedTime, match.targetTime)) {
            return Map.of("error", "Invalid input hash", "flagged", true);
        }

        player.submittedTime = submittedTime;
        player.submissionTimestamp = currentTime;
        player.inputHash = inputHash;

        // Check if all players submitted
        boolean allSubmitted = match.players.values().stream()
            .allMatch(p -> p.submittedTime != null);

        if (allSubmitted) {
            finishMatch(matchId);
        }

        return Map.of("status", "submitted", "all_submitted", allSubmitted);
    }

    private void tickMatch(String matchId) {
        MatchState match = activeMatches.get(matchId);
        if (match == null) {
            return;
        }

        long currentTime = System.currentTimeMillis();

        // Start match if all players ready
        if ("WAITING".equals(match.status)) {
            boolean allReady = match.players.values().stream().allMatch(p -> p.ready);
            if (allReady) {
                match.status = "ACTIVE";
                match.startTime = currentTime;
                match.endTime = currentTime + 15000; // 15 second timeout
            }
        }

        // Check for timeout
        if ("ACTIVE".equals(match.status) && currentTime > match.endTime) {
            finishMatch(matchId);
        }

        // Update state hash for replay
        String stateHash = generateStateHash(match);
        match.stateHashes.add(stateHash);

        // Cleanup finished matches
        if ("FINISHED".equals(match.status) && currentTime - match.endTime > 30000) {
            activeMatches.remove(matchId);
        }
    }

    private void finishMatch(String matchId) {
        MatchState match = activeMatches.get(matchId);
        if (match == null || "FINISHED".equals(match.status)) {
            return;
        }

        match.status = "FINISHED";
        match.endTime = System.currentTimeMillis();

        // Calculate results
        Map<String, Object> results = calculateResults(match);
        match.result = results;

        // Process payouts and rewards
        processMatchPayouts(match, results);

        // Save match session
        saveMatchSession(match);
    }

    private Map<String, Object> calculateResults(MatchState match) {
        Map<String, Double> scores = new HashMap<>();
        Map<String, Double> payouts = new HashMap<>();
        String winner = null;
        double bestAccuracy = Double.MAX_VALUE;

        for (PlayerState player : match.players.values()) {
            if (player.submittedTime != null) {
                double accuracy = Math.abs(player.submittedTime - match.targetTime);
                scores.put(player.playerId, accuracy);
                
                if (accuracy < bestAccuracy) {
                    bestAccuracy = accuracy;
                    winner = player.playerId;
                }
            }
        }

        // Calculate payouts for entry fee matches
        if (match.entryFee != null && match.entryFee > 0 && winner != null) {
            double totalPot = match.entryFee * match.playerIds.size() * 0.9; // 10% platform fee
            payouts.put(winner, totalPot);
        }

        return Map.of(
            "winner", winner != null ? winner : "",
            "scores", scores,
            "payouts", payouts,
            "target_time", match.targetTime
        );
    }

    private void processMatchPayouts(MatchState match, Map<String, Object> results) {
        try {
            @SuppressWarnings("unchecked")
            Map<String, Double> payouts = (Map<String, Double>) results.get("payouts");
            String winner = (String) results.get("winner");

            // Process wallet payouts
            if (payouts != null && !payouts.isEmpty()) {
                for (Map.Entry<String, Double> payout : payouts.entrySet()) {
                    String playerId = payout.getKey();
                    Double amount = payout.getValue();
                    
                    if (amount > 0) {
                        // Credit winner with real money payout
                        String idempotencyKey = "match_payout_" + match.matchId + "_" + playerId;
                        // walletService.deposit would be called here
                    }
                }
            }

            // Award reward points to all players
            for (String playerId : match.playerIds) {
                String outcome = playerId.equals(winner) ? "WIN" : "LOSE";
                rewardService.awardMatchReward(playerId, outcome, match.matchId);
            }

        } catch (Exception e) {
            System.err.println("Error processing match payouts: " + e.getMessage());
        }
    }

    private void saveMatchSession(MatchState match) {
        try {
            MatchSession session = new MatchSession();
            session.setMatchId(match.matchId);
            session.setRoomId(match.roomId);
            session.setStartTs(LocalDateTime.now().minusSeconds((System.currentTimeMillis() - match.startTime) / 1000));
            session.setEndTs(LocalDateTime.now());
            
            MatchSession.MatchResult result = new MatchSession.MatchResult();
            result.setWinner((String) match.result.get("winner"));
            result.setScores(match.result);
            
            @SuppressWarnings("unchecked")
            Map<String, Double> payouts = (Map<String, Double>) match.result.get("payouts");
            result.setPayouts(payouts);
            
            session.setResult(result);
            
            // Convert state hashes to state log
            List<MatchSession.StateLog> stateLogs = new ArrayList<>();
            for (int i = 0; i < match.stateHashes.size(); i++) {
                stateLogs.add(new MatchSession.StateLog(i, match.stateHashes.get(i), Map.of()));
            }
            session.setStateLog(stateLogs);
            
            mongoTemplate.save(session);
            
        } catch (Exception e) {
            System.err.println("Error saving match session: " + e.getMessage());
        }
    }

    private boolean validateInputHash(String inputHash, double submittedTime, double targetTime) {
        // Simple validation - in production, use proper HMAC
        String expected = String.valueOf((submittedTime + targetTime) * 1000).hashCode() + "";
        return expected.equals(inputHash);
    }

    private String generateStateHash(MatchState match) {
        StringBuilder sb = new StringBuilder();
        sb.append(match.matchId).append(":").append(match.status).append(":");
        for (PlayerState player : match.players.values()) {
            sb.append(player.playerId).append(":").append(player.submittedTime).append(":");
        }
        return String.valueOf(sb.toString().hashCode());
    }

    public Map<String, Object> getMatchState(String matchId) {
        MatchState match = activeMatches.get(matchId);
        if (match == null) {
            return Map.of("error", "Match not found");
        }

        return Map.of(
            "match_id", match.matchId,
            "status", match.status,
            "target_time", match.targetTime,
            "players", match.players.keySet(),
            "start_time", match.startTime,
            "result", match.result != null ? match.result : Map.of()
        );
    }

    public Map<String, Object> setPlayerReady(String matchId, String playerId) {
        MatchState match = activeMatches.get(matchId);
        if (match == null) {
            return Map.of("error", "Match not found");
        }

        PlayerState player = match.players.get(playerId);
        if (player == null) {
            return Map.of("error", "Player not in match");
        }

        player.ready = true;
        return Map.of("status", "ready");
    }
}