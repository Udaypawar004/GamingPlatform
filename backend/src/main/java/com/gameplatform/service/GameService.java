package com.gameplatform.service;

import com.gameplatform.dto.GamePlayRequest;
import com.gameplatform.model.GameSession;
import com.gameplatform.model.User;
import com.gameplatform.repository.GameSessionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GameService {

    @Autowired
    private GameSessionRepository gameSessionRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private AchievementService achievementService;

    public Map<String, Object> playGame(String userEmail, GamePlayRequest request) {
        User user = userService.getUserByEmail(userEmail);
        boolean isFreeAttempt = false;

        // Check if it's a free attempt
        if (request.getBetAmount() == 0) {
            if (user.getFreeAttemptsLeft() <= 0) {
                throw new RuntimeException("No free attempts left");
            }
            isFreeAttempt = true;
        } else {
            // For paid games, check wallet balance
            if (user.getWalletBalance() < request.getBetAmount()) {
                throw new RuntimeException("Insufficient wallet balance");
            }
        }

        // Use target time from request (pre-generated)
        double targetTime = new BigDecimal(request.getTargetTime())
            .setScale(2, RoundingMode.HALF_UP).doubleValue();
        
        // Process the game
        if (isFreeAttempt) {
            user.setFreeAttemptsLeft(user.getFreeAttemptsLeft() - 1);
        } else {
            // Deduct from wallet
            user.setWalletBalance(user.getWalletBalance() - request.getBetAmount());
        }
        
        // Update total games played and level
        user.setTotalGamesPlayed(user.getTotalGamesPlayed() + 1);
        updateUserLevel(user);

        double roundedActualTime = new BigDecimal(request.getActualTime())
            .setScale(2, RoundingMode.HALF_UP).doubleValue();
        
        // Calculate time difference and reward based on user level
        double timeDifference = Math.abs(roundedActualTime - targetTime);
        double marginOfError = getMarginOfErrorByLevel(user.getLevel());
        double rewardMultiplier = calculateRewardMultiplier(timeDifference, marginOfError);
        double totalPayout = isFreeAttempt ? 0 : request.getBetAmount() * rewardMultiplier;
        
        // Add payout to wallet for paid games
        if (!isFreeAttempt && totalPayout > 0) {
            user.setWalletBalance(user.getWalletBalance() + totalPayout);
        }

        // Save user updates
        userService.saveUser(user);

        // Create game session
        GameSession session = new GameSession(user.getId(), request.getBetAmount(), isFreeAttempt);
        session.setTargetTime(targetTime);
        session.setActualTime(roundedActualTime);
        session.setTimeDifference(timeDifference);
        session.setWinnings(totalPayout);
        session.setWon(totalPayout > request.getBetAmount());
        if (!isFreeAttempt) {
            session.setPaymentId(request.getPaymentId());
        }
        gameSessionRepository.save(session);
        
        // Update achievements
        updateUserAchievements(user, session);

        Map<String, Object> response = new HashMap<>();
        response.put("payout", totalPayout);
        response.put("rewardMultiplier", rewardMultiplier);
        response.put("newWalletBalance", user.getWalletBalance());
        response.put("freeAttempts", user.getFreeAttemptsLeft());
        response.put("session", session);
        response.put("timeDifference", timeDifference);
        response.put("targetTime", targetTime);
        response.put("actualTime", roundedActualTime);
        
        return response;
    }

    public List<GameSession> getUserGameHistory(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        return gameSessionRepository.findByUserIdOrderByPlayedAtDesc(user.getId());
    }

    private double calculateRewardMultiplier(double timeDifference, double marginOfError) {
        // Perfect timing (within margin): 150% bonus (2.5x payout)
        if (timeDifference <= marginOfError) return 2.5;
        
        // Close timing (within 1.5x margin): 100% bonus (2.0x payout)
        if (timeDifference <= marginOfError * 1.5) return 2.0;
        
        // Good timing (within 2x margin): 80% bonus (1.8x payout)
        if (timeDifference <= marginOfError * 2) return 1.8;
        
        // Acceptable timing (within 3x margin): 30% bonus (1.3x payout)
        if (timeDifference <= marginOfError * 3) return 1.3;
        
        // Outside tolerance: lose bet (0x payout)
        return 0;
    }
    
    private double getMarginOfErrorByLevel(String level) {
        switch (level) {
            case "BEGINNER": return 0.50;
            case "EASY": return 0.40;
            case "MEDIUM": return 0.30;
            case "HARD": return 0.20;
            case "PROFESSIONAL": return 0.15;
            case "ELITE": return 0.10;
            default: return 0.50;
        }
    }
    
    private void updateUserLevel(User user) {
        int games = user.getTotalGamesPlayed();
        String newLevel;
        if (games >= 100) {
            newLevel = "ELITE";
        } else if (games >= 50) {
            newLevel = "PROFESSIONAL";
        } else if (games >= 25) {
            newLevel = "HARD";
        } else if (games >= 10) {
            newLevel = "MEDIUM";
        } else if (games >= 5) {
            newLevel = "EASY";
        } else {
            newLevel = "BEGINNER";
        }
        user.setLevel(newLevel);
    }
    
    private void updateUserAchievements(User user, GameSession session) {
        try {
            // Update games played achievement
            int totalGames = (int) gameSessionRepository.countByUserId(user.getId());
            achievementService.updateAchievementProgress(user.getId(), "GAMES_PLAYED", totalGames);
            
            // Update total winnings achievement
            double totalWinnings = gameSessionRepository.findByUserId(user.getId())
                .stream().mapToDouble(GameSession::getWinnings).sum();
            achievementService.updateAchievementProgress(user.getId(), "COINS_WON", (int) totalWinnings);
            
            // Calculate accuracy for this session based on margin of error
            double marginOfError = getMarginOfErrorByLevel(user.getLevel());
            if (session.getTimeDifference() <= marginOfError) {
                achievementService.updateAchievementProgress(user.getId(), "ACCURACY", 95);
            } else if (session.getTimeDifference() <= marginOfError * 1.5) {
                achievementService.updateAchievementProgress(user.getId(), "ACCURACY", 90);
            } else if (session.getTimeDifference() <= marginOfError * 2) {
                achievementService.updateAchievementProgress(user.getId(), "ACCURACY", 80);
            }
        } catch (Exception e) {
            // Log error but don't fail the game
            System.err.println("Achievement update failed: " + e.getMessage());
        }
    }
    
    public Map<String, Object> startGame(String userEmail) {
        User user = userService.getUserByEmail(userEmail);
        
        // Generate random target time (3.00 to 7.00 seconds)
        double randomTargetTime = 3.00 + (Math.random() * 4.00);
        randomTargetTime = new BigDecimal(randomTargetTime).setScale(2, RoundingMode.HALF_UP).doubleValue();
        
        Map<String, Object> response = new HashMap<>();
        response.put("targetTime", randomTargetTime);
        response.put("marginOfError", getMarginOfErrorByLevel(user.getLevel()));
        response.put("level", user.getLevel());
        
        return response;
    }
    
    public List<Map<String, Object>> getLeaderboard() {
        // Get top 10 users by total winnings
        List<GameSession> topSessions = gameSessionRepository.findTop10ByOrderByWinningsDesc();
        
        return topSessions.stream().map(session -> {
            User user = userService.getUserById(session.getUserId());
            int totalGames = (int) gameSessionRepository.countByUserId(user.getId());
            double totalWinnings = gameSessionRepository.findByUserId(user.getId())
                .stream().mapToDouble(GameSession::getWinnings).sum();
            
            Map<String, Object> entry = new HashMap<>();
            entry.put("name", user.getName());
            entry.put("totalGames", totalGames);
            entry.put("totalWinnings", totalWinnings);
            return entry;
        }).toList();
    }
}