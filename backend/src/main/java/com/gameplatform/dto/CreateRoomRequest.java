package com.gameplatform.dto;

public class CreateRoomRequest {
    private String gameMode; // "OFFLINE" or "ONLINE"
    private int maxPlayers;

    public CreateRoomRequest() {}

    public CreateRoomRequest(String gameMode, int maxPlayers) {
        this.gameMode = gameMode;
        this.maxPlayers = maxPlayers;
    }

    public String getGameMode() { return gameMode; }
    public void setGameMode(String gameMode) { this.gameMode = gameMode; }

    public int getMaxPlayers() { return maxPlayers; }
    public void setMaxPlayers(int maxPlayers) { this.maxPlayers = maxPlayers; }
}