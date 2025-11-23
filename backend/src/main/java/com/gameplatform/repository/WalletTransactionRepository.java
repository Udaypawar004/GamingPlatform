package com.gameplatform.repository;

import com.gameplatform.model.WalletTransaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface WalletTransactionRepository extends MongoRepository<WalletTransaction, String> {
    Optional<WalletTransaction> findByIdempotencyKey(String idempotencyKey);
    
    Page<WalletTransaction> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
    
    List<WalletTransaction> findByUserIdAndTxSubtypeAndCreatedAtBetween(
        String userId, String txSubtype, LocalDateTime from, LocalDateTime to);
    
    Page<WalletTransaction> findByUserIdAndTxSubtypeOrderByCreatedAtDesc(
        String userId, String txSubtype, Pageable pageable);
}