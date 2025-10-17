package com.example.iam.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.iam.dto.request.CreateUserRequest;
import com.example.iam.dto.request.UserQueryFilter;
import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.service.UserService;

import lombok.RequiredArgsConstructor;

/**
 * User management controller
 * Handles all user-related operations (CRUD)
 */
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    /**
     * Create new user
     * Required: Authentication + USER_CREATE privilege
     */
    @PostMapping
    @PreAuthorize("hasAuthority('USER_CREATE')")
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
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable String id) {
        UserDTO user = userService.getUserById(id);
        return ResponseEntity.ok(ApiResponse.success(200, "User retrieved successfully", user));
    }
    
    /**
     * Query users with filters
     * Required: Authentication + USER_VIEW privilege
     */
    @GetMapping("/query")
    @PreAuthorize("hasAuthority('USER_VIEW')")
    public ResponseEntity<ApiResponse<List<UserDTO>>> queryUsers(
            @RequestParam(required = false) String fullName,
            @RequestParam(required = false) String gender,
            @RequestParam(required = false) String identifyNumber,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String address,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String role
    ) {
        UserQueryFilter filter = new UserQueryFilter();
        filter.setFullName(fullName);
        filter.setGender(gender);
        filter.setIdentifyNumber(identifyNumber);
        filter.setPhoneNumber(phoneNumber);
        filter.setAddress(address);
        filter.setEmail(email);
        filter.setRole(role);
        
        List<UserDTO> users = userService.queryUsers(filter);
        return ResponseEntity.ok(
            ApiResponse.success(200, "Users retrieved successfully", users)
        );
    }
}

