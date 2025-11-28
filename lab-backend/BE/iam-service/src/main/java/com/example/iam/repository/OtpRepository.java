package com.example.iam.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.iam.model.Otp;
import com.example.iam.model.Otp.OtpType;

@Repository
public interface OtpRepository extends MongoRepository<Otp, String> {
    
    Optional<Otp> findByEmailAndCode(String email, String code);
    Optional<Otp> findByEmailAndCodeAndOtpType(String email, String code, OtpType otpType);
    List<Otp> findByEmailAndOtpTypeOrderByCreatedAtDesc(String email, OtpType otpType);
    
    // Find latest unused OTP by email and type
    Optional<Otp> findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(String email, OtpType otpType, Boolean isUsed);
    
    // Find OTP by verification token
    Optional<Otp> findByVerificationToken(String verificationToken);
    
    // Find OTP by verification token and type
    Optional<Otp> findByVerificationTokenAndOtpType(String verificationToken, OtpType otpType);
    
    void deleteByEmail(String email);
    void deleteByUserId(String userId);
}
