package com.example.iam.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Document(collection = "otps")
@Data
public class Otp {
    
    @Id
    private String id;
    
    @Indexed
    private String email;
    
    private String code;
    
    private LocalDateTime expiresAt;
    
    @Indexed(expireAfterSeconds = 600)
    private LocalDateTime createdAt = LocalDateTime.now();
}