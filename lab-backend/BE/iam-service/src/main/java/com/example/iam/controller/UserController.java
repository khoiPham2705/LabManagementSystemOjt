package com.example.iam.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.iam.dto.request.CreateUserRequest;
import com.example.iam.dto.request.UpdateUserRequest;
import com.example.iam.dto.request.UserQueryFilter;
import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.PageResponse;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

/**
 * User management controller
 * Handles all user-related operations (CRUD) with proper authentication and authorization
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "User Management", description = "APIs for managing users (CRUD operations)")
@SecurityRequirement(name = "bearer-jwt")
public class UserController {
    
    private final UserService userService;
    
    /**
     * Helper method to get real client IP address
     * Checks X-Forwarded-For header first (for proxied requests), then falls back to remote address
     */
    private String getClientIpAddress(jakarta.servlet.http.HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            // X-Forwarded-For can contain multiple IPs (client, proxy1, proxy2...)
            // First IP is the original client IP
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
    
    /**
     * Create new user
     * Required: Authentication + USER_CREATE privilege
     * Password is auto-generated and sent via email
     */
    @PostMapping
    @PreAuthorize("hasAuthority('USER_CREATE')")
    @Operation(
        summary = "Create new user",
        description = "Create a new user with full validation. Password is auto-generated and sent via email. Requires USER_CREATE privilege.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "User creation details (password will be auto-generated)",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CreateUserRequest.class),
                examples = @ExampleObject(
                    name = "Example User",
                    value = """
                        {
                          "fullName": "Nguyen Van A",
                          "email": "nguyenvana@example.com",
                          "identifyNumber": "123456789",
                          "phoneNumber": "0987654321",
                          "gender": "MALE",
                          "dateOfBirth": "1990-05-15",
                          "address": "123 Duong ABC, Quan 1, TP HCM",
                          "role": "role_id_here"
                        }
                        """
                )
            )
        )
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "User created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation failed",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 400,
                          "message": "Validation failed",
                          "data": {
                            "email": "Email is already in use",
                            "phoneNumber": "Invalid Phone number format (+84 or 0 followed by 9-10 digits)"
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing authentication token",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 401,
                          "message": "Unauthenticated",
                          "error": "Invalid or expired token"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - Missing USER_CREATE privilege",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 403,
                          "message": "Insufficient role privileges"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<UserDTO>> createUser(
            @RequestBody CreateUserRequest request,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        
        String ipAddress = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        UserDTO createdUser = userService.createUser(request, ipAddress, userAgent);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "User created successfully", createdUser));
    }
    
    /**
     * Get user by ID
     * Required: Authentication + USER_VIEW privilege
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_VIEW')")
    @Operation(
        summary = "Get user by ID",
        description = "Retrieve detailed information about a specific user. Requires USER_VIEW privilege.",
        parameters = {
            @Parameter(
                name = "id",
                description = "User ID",
                required = true,
                example = "507f1f77bcf86cd799439011"
            )
        }
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "User retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class)
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 404,
                          "message": "User not found"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing authentication token",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 401,
                          "message": "Unauthenticated",
                          "error": "Invalid or expired token"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - Missing USER_VIEW privilege",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 403,
                          "message": "Insufficient role privileges"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(
            @PathVariable String id,
            jakarta.servlet.http.HttpServletRequest request) {
        
        String ipAddress = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        
        UserDTO user = userService.getUserById(id, ipAddress, userAgent);
        
        return ResponseEntity.ok(ApiResponse.success(200, "User retrieved successfully", user));
    }
    
    /**
     * Update user by ID
     * Required: Authentication + USER_UPDATE privilege
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_UPDATE')")
    @Operation(
        summary = "Update user information",
        description = "Update user details with full validation. All fields are validated and all errors are returned at once. Requires USER_UPDATE privilege.",
        parameters = {
            @Parameter(
                name = "id",
                description = "User ID to update",
                required = true,
                example = "507f1f77bcf86cd799439011"
            )
        },
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Updated user information. All fields are required.",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UpdateUserRequest.class),
                examples = {
                    @ExampleObject(
                        name = "Update Male User",
                        value = """
                            {
                              "fullName": "Nguyen Van B",
                              "email": "nguyenvanb@example.com",
                              "phoneNumber": "0912345678",
                              "gender": "MALE",
                              "dateOfBirth": "1995-03-20",
                              "address": "456 Le Loi, Quan 3, TP HCM",
                              "roleId": "role_id_here"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Update Female User",
                        value = """
                            {
                              "fullName": "Tran Thi C",
                              "email": "tranthic@example.com",
                              "phoneNumber": "+84987654321",
                              "gender": "FEMALE",
                              "dateOfBirth": "1992-08-10",
                              "address": "789 Nguyen Hue, Quan 1, TP HCM",
                              "roleId": "role_id_here"
                            }
                            """
                    )
                }
            )
        )
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "User updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "User updated successfully",
                          "data": {
                            "id": "507f1f77bcf86cd799439011",
                            "fullName": "Nguyen Van B",
                            "email": "nguyenvanb@example.com",
                            "phoneNumber": "0912345678",
                            "gender": "MALE",
                            "dateOfBirth": "1995-03-20",
                            "address": "456 Le Loi, Quan 3, TP HCM",
                            "role": {
                              "id": "role_id",
                              "name": "Admin",
                              "code": "ADMIN"
                            }
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Validation failed - Invalid input data",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Validation Errors",
                    value = """
                        {
                          "status": 400,
                          "message": "Validation failed",
                          "data": {
                            "fullName": "Full name can only contain letters and spaces",
                            "email": "Invalid email format",
                            "phoneNumber": "Phone number is already in use"
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 404,
                          "message": "User not found"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Conflict - Email or phone number already in use by another user",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 409,
                          "message": "Conflict",
                          "data": {
                            "email": "Email is already in use"
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing authentication token",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 401,
                          "message": "Unauthenticated",
                          "error": "Invalid or expired token"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - Missing USER_UPDATE privilege",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 403,
                          "message": "Insufficient role privileges"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(
            @PathVariable String id,
            @RequestBody UpdateUserRequest request,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        
        String ipAddress = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        UserDTO updatedUser = userService.updateUser(id, request, ipAddress, userAgent);
        
        return ResponseEntity.ok(ApiResponse.success(200, "User updated successfully", updatedUser));
    }
    
    /**
     * Query users with filters, pagination and sorting
     * Required: Authentication + USER_VIEW privilege
     */
    @GetMapping("/query")
    @PreAuthorize("hasAuthority('USER_VIEW')")
    @Operation(
        summary = "Query users with filters, pagination and sorting",
        description = "Retrieve a paginated and sorted list of users with optional filters. Requires USER_VIEW privilege."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Users retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "Users retrieved successfully",
                          "data": {
                            "content": [
                              {
                                "id": "507f1f77bcf86cd799439011",
                                "fullName": "Nguyen Van A",
                                "email": "nguyenvana@example.com",
                                "phoneNumber": "0987654321",
                                "identifyNumber": "123456789",
                                "gender": "MALE",
                                "dateOfBirth": "1990-05-15",
                                "address": "123 Duong ABC, Quan 1, TP HCM",
                                "lastLoginAt": "2025-10-20T10:30:00",
                                "role": {
                                  "id": "role_id",
                                  "name": "Admin",
                                  "code": "ADMIN"
                                },
                                "privilegeCodes": ["USER_VIEW", "USER_CREATE", "USER_MODIFY"]
                              }
                            ],
                            "page": 0,
                            "size": 10,
                            "totalElements": 50,
                            "totalPages": 5,
                            "first": true,
                            "last": false,
                            "hasNext": true,
                            "hasPrevious": false
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing authentication token",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 401,
                          "message": "Unauthenticated",
                          "error": "Invalid or expired token"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - Missing USER_VIEW privilege",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 403,
                          "message": "Access denied. You don't have permission to perform this action"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<PageResponse<UserDTO>>> queryUsers(
            @Parameter(description = "Filter by full name (partial match)")
            @RequestParam(required = false) String fullName,
            
            @Parameter(description = "Filter by email (partial match)")
            @RequestParam(required = false) String email,
            
            @Parameter(description = "Filter by phone number (partial match)")
            @RequestParam(required = false) String phoneNumber,
            
            @Parameter(description = "Filter by gender (MALE/FEMALE)")
            @RequestParam(required = false) String gender,
            
            @Parameter(description = "Filter by identify number (exact match)")
            @RequestParam(required = false) String identifyNumber,
            
            @Parameter(description = "Filter by address (partial match)")
            @RequestParam(required = false) String address,
            
            @Parameter(description = "Filter by role ID")
            @RequestParam(required = false) String role,
            
            @Parameter(description = "Page number (0-indexed)", example = "0")
            @RequestParam(required = false, defaultValue = "0") Integer page,
            
            @Parameter(description = "Number of items per page (max 100)", example = "10")
            @RequestParam(required = false, defaultValue = "10") Integer size,
            
            @Parameter(description = "Field to sort by", example = "fullName")
            @RequestParam(required = false, defaultValue = "createdAt") String sortBy,
            
            @Parameter(description = "Sort direction (asc/desc)", example = "desc")
            @RequestParam(required = false, defaultValue = "desc") String sortDirection
    ) {
        // Build filter object from request params
        UserQueryFilter filter = new UserQueryFilter();
        filter.setFullName(fullName);
        filter.setEmail(email);
        filter.setPhoneNumber(phoneNumber);
        filter.setGender(gender);
        filter.setIdentifyNumber(identifyNumber);
        filter.setAddress(address);
        filter.setRole(role);
        filter.setPage(page);
        filter.setSize(size);
        filter.setSortBy(sortBy);
        filter.setSortDirection(sortDirection);
        
        PageResponse<UserDTO> users = userService.queryUsers(filter);
        return ResponseEntity.ok(
            ApiResponse.success(200, "Users retrieved successfully", users)
        );
    }
    
    /**
     * Soft delete user by ID
     * Required: Authentication + USER_DELETE privilege
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_DELETE')")
    @Operation(
        summary = "Delete user (soft delete)",
        description = "Soft delete a user by marking as deleted. The user will not be permanently removed. Requires USER_DELETE privilege.",
        parameters = {
            @Parameter(
                name = "id",
                description = "User ID to delete",
                required = true,
                example = "507f1f77bcf86cd799439011"
            )
        }
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "User deleted successfully",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "User deleted successfully",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Bad Request - Invalid ID format or user already deleted",
            content = @Content(
                mediaType = "application/json",
                examples = {
                    @ExampleObject(
                        name = "Invalid ID",
                        value = """
                            {
                              "status": 400,
                              "message": "Invalid user ID format"
                            }
                            """
                    ),
                    @ExampleObject(
                        name = "Already Deleted",
                        value = """
                            {
                              "status": 400,
                              "message": "User is already deleted"
                            }
                            """
                    )
                }
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "User not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 404,
                          "message": "User not found"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing authentication token",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 401,
                          "message": "Unauthenticated",
                          "error": "Invalid or expired token"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - Missing USER_DELETE privilege",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 403,
                          "message": "Access denied. You don't have permission to perform this action"
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteUser(
            @PathVariable String id,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        
        // Get current authenticated user ID
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String actorId = auth.getName();
        
        String ipAddress = getClientIpAddress(httpRequest);
        String userAgent = httpRequest.getHeader("User-Agent");
        
        // Delete user with audit logging
        userService.deleteUser(id, actorId, ipAddress, userAgent);
        
        return ResponseEntity.ok(ApiResponse.success(200, "User deleted successfully", null));
    }
}

