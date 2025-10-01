package com.gameplatform;

import com.gameplatform.service.AchievementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GamePlatformApplication implements CommandLineRunner {
    
    @Autowired
    private AchievementService achievementService;
    
    public static void main(String[] args) {
        SpringApplication.run(GamePlatformApplication.class, args);
    }
    
    @Override
    public void run(String... args) throws Exception {
        achievementService.initializeDefaultAchievements();
    }
}