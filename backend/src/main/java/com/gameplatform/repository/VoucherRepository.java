package com.gameplatform.repository;

import com.gameplatform.model.Voucher;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface VoucherRepository extends MongoRepository<Voucher, String> {
    Optional<Voucher> findByCodeAndIsActiveTrueAndExpiresAtAfter(String code, LocalDateTime now);
}