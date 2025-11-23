package com.gameplatform.multiplayer.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Document(collection = "match_sessions")
public class MatchSession {
    @Id
    private String matchId;
    private String roomId;
    private LocalDateTime startTs;
    private LocalDateTime endTs;
    private List<StateLog> stateLog = new ArrayList<>();
    private MatchResult result;
    private String payoutTxId;
    private String evidenceUrl;

    public static class StateLog {
        private int seq;
        private LocalDateTime serverTs;
        private String stateHash;
        private Map<String, Object> delta;

        public StateLog() {}
        
        public StateLog(int seq, String stateHash, Map<String, Object> delta) {
            this.seq = seq;
            this.serverTs = LocalDateTime.now();
            this.stateHash = stateHash;
            this.delta = delta;
        }

        public int getSeq() { return seq; }
        public void setSeq(int seq) { this.seq = seq; }
        public LocalDateTime getServerTs() { return serverTs; }
        public void setServerTs(LocalDateTime serverTs) { this.serverTs = serverTs; }
        public String getStateHash() { return stateHash; }
        public void setStateHash(String stateHash) { this.stateHash = stateHash; }
        public Map<String, Object> getDelta() { return delta; }
        public void setDelta(Map<String, Object> delta) { this.delta = delta; }
    }

    public static class MatchResult {
        private String winner;
        private Map<String, Object> scores;
        private Map<String, Double> payouts;

        public String getWinner() { return winner; }
        public void setWinner(String winner) { this.winner = winner; }
        public Map<String, Object> getScores() { return scores; }
        public void setScores(Map<String, Object> scores) { this.scores = scores; }
        public Map<String, Double> getPayouts() { return payouts; }
        public void setPayouts(Map<String, Double> payouts) { this.payouts = payouts; }
    }

    // Getters and setters
    public String getMatchId() { return matchId; }
    public void setMatchId(String matchId) { this.matchId = matchId; }
    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }
    public LocalDateTime getStartTs() { return startTs; }
    public void setStartTs(LocalDateTime startTs) { this.startTs = startTs; }
    public LocalDateTime getEndTs() { return endTs; }
    public void setEndTs(LocalDateTime endTs) { this.endTs = endTs; }
    public List<StateLog> getStateLog() { return stateLog; }
    public void setStateLog(List<StateLog> stateLog) { this.stateLog = stateLog; }
    public MatchResult getResult() { return result; }
    public void setResult(MatchResult result) { this.result = result; }
    public String getPayoutTxId() { return payoutTxId; }
    public void setPayoutTxId(String payoutTxId) { this.payoutTxId = payoutTxId; }
    public String getEvidenceUrl() { return evidenceUrl; }
    public void setEvidenceUrl(String evidenceUrl) { this.evidenceUrl = evidenceUrl; }
}