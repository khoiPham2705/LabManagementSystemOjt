package com.example.iam.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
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
     * Create new user
     * Required: Authentication + USER_CREATE privilege
     */
    @PostMapping
    @PreAuthorize("hasAuthority('USER_CREATE')")
    @Operation(
        summary = "Create new user",
        description = "Create a new user with full validation. Requires USER_CREATE privilege.",
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "User creation details",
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
                          "password": "Password123!",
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
            @RequestBody CreateUserRequest request) {
        UserDTO createdUser = userService.createUser(request);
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
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable String id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(200, "User retrieved successfully", user));
    }
    
    /**
     * Update user by ID
     * Required: Authentication + USER_UPDATE privilege
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('USER_MODIFY')")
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
            @RequestBody UpdateUserRequest request) {
        UserDTO updatedUser = userService.updateUser(id, request);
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
        description = "Retrieve a paginated and sorted list of users with optional filters. Requires USER_VIEW privilege.",
        parameters = {
            @Parameter(name = "fullName", description = "Filter by full name (partial match)", example = "Nguyen"),
            @Parameter(name = "gender", description = "Filter by gender", example = "MALE"),
            @Parameter(name = "identifyNumber", description = "Filter by identify number", example = "123456789"),
            @Parameter(name = "phoneNumber", description = "Filter by phone number", example = "0987"),
            @Parameter(name = "address", description = "Filter by address", example = "Ho Chi Minh"),
            @Parameter(name = "email", description = "Filter by email", example = "example.com"),
            @Parameter(name = "role", description = "Filter by role ID", example = "507f1f77bcf86cd799439011"),
            @Parameter(name = "page", description = "Page number (0-indexed)", example = "0"),
            @Parameter(name = "size", description = "Number of items per page (max 100)", example = "10"),
            @Parameter(name = "sortBy", description = "Field to sort by", example = "fullName"),
            @Parameter(name = "sortDirection", description = "Sort direction (asc/desc)", example = "desc")
        }
    )
    public ResponseEntity<ApiResponse<PageResponse<UserDTO>>> queryUsers(UserQueryFilter filter) {
        PageResponse<UserDTO> users = userService.queryUsers(filter);
        return ResponseEntity.ok(
            ApiResponse.success(200, "Users retrieved successfully", users)
        );
    }
}

