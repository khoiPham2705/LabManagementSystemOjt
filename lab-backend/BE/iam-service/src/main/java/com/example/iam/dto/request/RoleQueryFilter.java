package com.example.iam.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Filter parameters for querying roles with pagination and sorting
 */
@Data
@Schema(description = "Query filter for roles with pagination and sorting")
public class RoleQueryFilter {
    
    @Schema(description = "Filter by role name (partial match, case-insensitive)")
    private String roleName;
    
    @Schema(description = "Filter by role code (partial match, case-insensitive)")
    private String roleCode;
    
    @Schema(description = "Filter by role description (partial match, case-insensitive)")
    private String description;
    
    @Schema(description = "Filter by default role status", example = "true")
    private Boolean isDefault;
    
    // Pagination
    @Schema(description = "Page number (0-indexed)", example = "0", defaultValue = "0")
    private Integer page = 0;
    
    @Schema(description = "Number of items per page", example = "10", defaultValue = "10")
    private Integer size = 10;
    
    // Sorting
    @Schema(description = "Field to sort by", example = "roleName", 
            allowableValues = {"roleName", "roleCode", "createdAt", "updatedAt", "isDefault"})
    private String sortBy = "createdAt";
    
    @Schema(description = "Sort direction", example = "desc", allowableValues = {"asc", "desc"}, defaultValue = "desc")
    private String sortDirection = "desc";
}