package com.gameplatform.repository;

import com.gameplatform.model.GameSession;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GameSessionRepository extends MongoRepository<GameSession, String> {
    List<GameSession> findByUserIdOrderByPlayedAtDesc(String userId);
    List<GameSession> findByUserId(String userId);
    List<GameSession> findTop10ByOrderByWinningsDesc();
    long countByUserId(String userId);
}