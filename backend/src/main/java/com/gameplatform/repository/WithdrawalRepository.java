package com.gameplatform.repository;

import com.gameplatform.model.Withdrawal;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WithdrawalRepository extends MongoRepository<Withdrawal, String> {
    List<Withdrawal> findByUserIdOrderByRequestedAtDesc(String userId);
}