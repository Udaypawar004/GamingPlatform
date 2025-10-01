package com.gameplatform.repository;

import com.gameplatform.model.MultiplayerRoom;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MultiplayerRoomRepository extends MongoRepository<MultiplayerRoom, String> {
    Optional<MultiplayerRoom> findByRoomCode(String roomCode);
    List<MultiplayerRoom> findByHostUserIdOrderByCreatedAtDesc(String hostUserId);
    List<MultiplayerRoom> findByPlayerIdsContainingOrderByCreatedAtDesc(String userId);
    List<MultiplayerRoom> findByStatusOrderByCreatedAtDesc(String status);
}