package com.gameplatform.repository;

import com.gameplatform.model.PlayerResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlayerResultRepository extends MongoRepository<PlayerResult, String> {
    List<PlayerResult> findByRoomIdOrderByRankAsc(String roomId);
    List<PlayerResult> findByUserIdOrderByPlayedAtDesc(String userId);
}