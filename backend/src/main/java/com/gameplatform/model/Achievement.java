package com.gameplatform.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "achievements")
public class Achievement {
    @Id
    private String id;
    private String name;
    private String description;
    private String icon;
    private String type; // GAMES_PLAYED, ACCURACY, COINS_WON, STREAK, etc.
    private int targetValue;
    private int rewardCoins;
    private boolean isActive = true;
    private LocalDateTime createdAt = LocalDateTime.now();

    public Achievement() {}

    public Achievement(String name, String description, String icon, String type, int targetValue, int rewardCoins) {
        this.name = name;
        this.description = description;
        this.icon = icon;
        this.type = type;
        this.targetValue = targetValue;
        this.rewardCoins = rewardCoins;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public int getTargetValue() { return targetValue; }
    public void setTargetValue(int targetValue) { this.targetValue = targetValue; }

    public int getRewardCoins() { return rewardCoins; }
    public void setRewardCoins(int rewardCoins) { this.rewardCoins = rewardCoins; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}