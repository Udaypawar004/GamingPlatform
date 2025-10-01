package com.gameplatform.repository;

import com.gameplatform.model.VoucherRedemption;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VoucherRedemptionRepository extends MongoRepository<VoucherRedemption, String> {
    boolean existsByUserIdAndVoucherId(String userId, String voucherId);
    List<VoucherRedemption> findByUserIdOrderByRedeemedAtDesc(String userId);
}