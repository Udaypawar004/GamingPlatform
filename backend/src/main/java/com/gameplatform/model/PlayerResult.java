package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "player_results")
public class PlayerResult {
    @Id
    private String id;
    private String roomId;
    private String userId;
    private String userName;
    private double actualTime;
    private double timeDifference;
    private int rank;
    private LocalDateTime playedAt;

    public PlayerResult() {
        this.playedAt = LocalDateTime.now();
    }

    public PlayerResult(String roomId, String userId, String userName, double actualTime, double timeDifference) {
        this();
        this.roomId = roomId;
        this.userId = userId;
        this.userName = userName;
        this.actualTime = actualTime;
        this.timeDifference = timeDifference;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public double getActualTime() { return actualTime; }
    public void setActualTime(double actualTime) { this.actualTime = actualTime; }

    public double getTimeDifference() { return timeDifference; }
    public void setTimeDifference(double timeDifference) { this.timeDifference = timeDifference; }

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }

    public LocalDateTime getPlayedAt() { return playedAt; }
    public void setPlayedAt(LocalDateTime playedAt) { this.playedAt = playedAt; }
}