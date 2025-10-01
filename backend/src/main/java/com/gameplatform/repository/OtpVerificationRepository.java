package com.gameplatform.repository;

import com.gameplatform.model.OtpVerification;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface OtpVerificationRepository extends MongoRepository<OtpVerification, String> {
    Optional<OtpVerification> findByEmailAndOtpAndVerifiedFalseAndExpiryTimeAfter(String email, String otp, LocalDateTime time);
    void deleteByEmail(String email);
}