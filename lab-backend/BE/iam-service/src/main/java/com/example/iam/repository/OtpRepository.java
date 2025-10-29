package com.example.iam.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.iam.model.Otp;
import com.example.iam.model.Otp.OtpType;

@Repository
public interface OtpRepository extends MongoRepository<Otp, String> {
    
    // Find OTP by email and code
    Optional<Otp> findByEmailAndCode(String email, String code);
    
    // Find OTP by email, code, and type
    Optional<Otp> findByEmailAndCodeAndOtpType(String email, String code, OtpType otpType);
    
    // Find all OTPs by email and type (sorted by createdAt desc)
    List<Otp> findByEmailAndOtpTypeOrderByCreatedAtDesc(String email, OtpType otpType);
    
    // Find latest unused OTP by email and type
    Optional<Otp> findFirstByEmailAndOtpTypeAndIsUsedOrderByCreatedAtDesc(String email, OtpType otpType, Boolean isUsed);
    
    // Delete all OTPs by email
    void deleteByEmail(String email);
    
    // Delete all OTPs by userId
    void deleteByUserId(String userId);
}
