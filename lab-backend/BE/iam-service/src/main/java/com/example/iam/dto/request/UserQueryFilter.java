package com.example.iam.dto.request;

import lombok.Data;

/**
 * Filter parameters for querying users
 */
@Data
public class UserQueryFilter {
    
    private String fullName;       
    private String gender;         
    private String identifyNumber;  
    private String phoneNumber;  
    private String address;        
    private String email;           
    private String role;
}
