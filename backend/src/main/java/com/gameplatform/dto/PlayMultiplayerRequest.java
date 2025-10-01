package com.gameplatform.dto;

public class PlayMultiplayerRequest {
    private String roomId;
    private double actualTime;

    public PlayMultiplayerRequest() {}

    public PlayMultiplayerRequest(String roomId, double actualTime) {
        this.roomId = roomId;
        this.actualTime = actualTime;
    }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public double getActualTime() { return actualTime; }
    public void setActualTime(double actualTime) { this.actualTime = actualTime; }
}