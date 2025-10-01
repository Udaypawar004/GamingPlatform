package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "multiplayer_rooms")
public class MultiplayerRoom {
    @Id
    private String id;
    private String roomCode;
    private String hostUserId;
    private String hostName;
    private String gameMode; // "OFFLINE" or "ONLINE"
    private String status; // "WAITING", "IN_PROGRESS", "COMPLETED"
    private double targetTime;
    private int maxPlayers;
    private List<String> playerIds = new ArrayList<>();
    private List<String> playerNames = new ArrayList<>();
    private List<String> readyPlayerIds = new ArrayList<>();
    private int currentPlayerIndex = 0;
    private LocalDateTime createdAt;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;

    public MultiplayerRoom() {
        this.createdAt = LocalDateTime.now();
        this.status = "WAITING";
    }

    public MultiplayerRoom(String hostUserId, String hostName, String gameMode, int maxPlayers) {
        this();
        this.hostUserId = hostUserId;
        this.hostName = hostName;
        this.gameMode = gameMode;
        this.maxPlayers = maxPlayers;
        this.playerIds.add(hostUserId);
        this.playerNames.add(hostName);
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomCode() { return roomCode; }
    public void setRoomCode(String roomCode) { this.roomCode = roomCode; }

    public String getHostUserId() { return hostUserId; }
    public void setHostUserId(String hostUserId) { this.hostUserId = hostUserId; }

    public String getHostName() { return hostName; }
    public void setHostName(String hostName) { this.hostName = hostName; }

    public String getGameMode() { return gameMode; }
    public void setGameMode(String gameMode) { this.gameMode = gameMode; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getTargetTime() { return targetTime; }
    public void setTargetTime(double targetTime) { this.targetTime = targetTime; }

    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }

    public List<String> getPlayerIds() { return playerIds; }
    public void setPlayerIds(List<String> playerIds) { this.playerIds = playerIds; }

    public List<String> getPlayerNames() { return playerNames; }
    public void setPlayerNames(List<String> playerNames) { this.playerNames = playerNames; }

    public List<String> getReadyPlayerIds() { return readyPlayerIds; }
    public void setReadyPlayerIds(List<String> readyPlayerIds) { this.readyPlayerIds = readyPlayerIds; }

    public int getCurrentPlayerIndex() { return currentPlayerIndex; }
    public void setCurrentPlayerIndex(int currentPlayerIndex) { this.currentPlayerIndex = currentPlayerIndex; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }

    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}