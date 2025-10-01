package com.gameplatform.service;

import com.gameplatform.model.Achievement;
import com.gameplatform.model.UserAchievement;
import com.gameplatform.model.User;
import com.gameplatform.repository.AchievementRepository;
import com.gameplatform.repository.UserAchievementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class AchievementService {

    @Autowired
    private AchievementRepository achievementRepository;

    @Autowired
    private UserAchievementRepository userAchievementRepository;

    @Autowired
    private UserService userService;

    public List<Map<String, Object>> getUserAchievements(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        List<Achievement> allAchievements = achievementRepository.findByIsActiveTrue();
        
        return allAchievements.stream().map(achievement -> {
            Optional<UserAchievement> userAchievement = userAchievementRepository
                .findByUserIdAndAchievementId(user.getId(), achievement.getId());
            
            Map<String, Object> achievementData = new HashMap<>();
            achievementData.put("id", achievement.getId());
            achievementData.put("name", achievement.getName());
            achievementData.put("description", achievement.getDescription());
            achievementData.put("icon", achievement.getIcon());
            achievementData.put("targetValue", achievement.getTargetValue());
            achievementData.put("rewardCoins", achievement.getRewardCoins());
            
            if (userAchievement.isPresent()) {
                achievementData.put("currentProgress", userAchievement.get().getCurrentProgress());
                achievementData.put("isCompleted", userAchievement.get().isCompleted());
                achievementData.put("completedAt", userAchievement.get().getCompletedAt());
            } else {
                achievementData.put("currentProgress", 0);
                achievementData.put("isCompleted", false);
                achievementData.put("completedAt", null);
            }
            
            return achievementData;
        }).toList();
    }

    public void updateAchievementProgress(String userId, String type, int value) {
        List<Achievement> achievements = achievementRepository.findByType(type);
        
        for (Achievement achievement : achievements) {
            Optional<UserAchievement> userAchievementOpt = userAchievementRepository
                .findByUserIdAndAchievementId(userId, achievement.getId());
            
            UserAchievement userAchievement;
            if (userAchievementOpt.isPresent()) {
                userAchievement = userAchievementOpt.get();
            } else {
                userAchievement = new UserAchievement(userId, achievement.getId());
            }
            
            if (!userAchievement.isCompleted()) {
                userAchievement.setCurrentProgress(Math.max(userAchievement.getCurrentProgress(), value));
                
                if (userAchievement.getCurrentProgress() >= achievement.getTargetValue()) {
                    userAchievement.setCompleted(true);
                    userAchievement.setCompletedAt(LocalDateTime.now());
                    
                    // Award coins
                    User user = userService.getUserById(userId);
                    user.setBalance(user.getBalance() + achievement.getRewardCoins());
                    userService.saveUser(user);
                }
                
                userAchievementRepository.save(userAchievement);
            }
        }
    }

    public void initializeDefaultAchievements() {
        if (achievementRepository.count() == 0) {
            Achievement[] defaultAchievements = {
                new Achievement("First Steps", "Play your first game", "🎮", "GAMES_PLAYED", 1, 10),
                new Achievement("Getting Started", "Play 5 games", "🎯", "GAMES_PLAYED", 5, 25),
                new Achievement("Regular Player", "Play 25 games", "🏆", "GAMES_PLAYED", 25, 100),
                new Achievement("Game Master", "Play 100 games", "👑", "GAMES_PLAYED", 100, 500),
                new Achievement("Precision Rookie", "Achieve 80% accuracy", "🎯", "ACCURACY", 80, 50),
                new Achievement("Sharp Shooter", "Achieve 90% accuracy", "🏹", "ACCURACY", 90, 100),
                new Achievement("Perfect Aim", "Achieve 95% accuracy", "💎", "ACCURACY", 95, 200),
                new Achievement("Coin Collector", "Earn 1000 coins", "💰", "COINS_WON", 1000, 100),
                new Achievement("Wealthy Player", "Earn 5000 coins", "💎", "COINS_WON", 5000, 250),
                new Achievement("Millionaire", "Earn 10000 coins", "👑", "COINS_WON", 10000, 500)
            };
            
            for (Achievement achievement : defaultAchievements) {
                achievementRepository.save(achievement);
            }
        }
    }
}