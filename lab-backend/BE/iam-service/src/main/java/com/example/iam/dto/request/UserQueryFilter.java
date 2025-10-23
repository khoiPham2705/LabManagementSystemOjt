package com.example.iam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Filter parameters for querying users with pagination and sorting
 */
@Data
@Schema(description = "Query filter for users with pagination and sorting")
public class UserQueryFilter {
    
    @Schema(description = "Filter by full name (partial match, case-insensitive)", example = "Nguyen")
    private String fullName;
    
    @Schema(description = "Filter by gender", example = "MALE", allowableValues = {"MALE", "FEMALE"})
    private String gender;
    
    @Schema(description = "Filter by identify number (exact match)", example = "123456789")
    private String identifyNumber;
    
    @Schema(description = "Filter by phone number (partial match)", example = "0987")
    private String phoneNumber;
    
    @Schema(description = "Filter by address (partial match)", example = "Ho Chi Minh")
    private String address;
    
    @Schema(description = "Filter by email (partial match, case-insensitive)", example = "example.com")
    private String email;
    
    @Schema(description = "Filter by role ID (exact match)", example = "507f1f77bcf86cd799439011")
    private String role;
    
    // Pagination
    @Schema(description = "Page number (0-indexed)", example = "0", defaultValue = "0")
    private Integer page = 0;
    
    @Schema(description = "Number of items per page", example = "10", defaultValue = "10")
    private Integer size = 10;
    
    // Sorting
    @Schema(description = "Field to sort by", example = "fullName", 
            allowableValues = {"fullName", "email", "createdAt", "updatedAt", "dateOfBirth", "gender", "roleId"})
    private String sortBy = "createdAt";
    
    @Schema(description = "Sort direction", example = "desc", allowableValues = {"asc", "desc"}, defaultValue = "desc")
    private String sortDirection = "desc";
}
