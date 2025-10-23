package com.example.iam.controller;

import com.example.iam.dto.request.RoleQueryFilter;
import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.PageResponse;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.service.RoleService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "APIs for managing roles")
@SecurityRequirement(name = "bearer-jwt")
public class RoleController {
    
    private final RoleService roleService;
    
    /**
     * Get roles with filtering, pagination and sorting
     * Required: Authentication + ROLE_VIEW privilege
     */
    @GetMapping
    @PreAuthorize("hasAuthority('ROLE_VIEW')")
    @Operation(
        summary = "Get roles with filtering and pagination",
        description = "Retrieve roles with optional filtering, pagination and sorting. Requires ROLE_VIEW privilege.",
        parameters = {
            @Parameter(name = "roleName", description = "Filter by role name (partial match)", example = "Manager"),
            @Parameter(name = "roleCode", description = "Filter by role code (partial match)", example = "ROLE_ADMIN"),
            @Parameter(name = "description", description = "Filter by description (partial match)", example = "system administrator"),
            @Parameter(name = "isDefault", description = "Filter by default status", example = "true"),
            @Parameter(name = "page", description = "Page number (0-indexed)", example = "0"),
            @Parameter(name = "size", description = "Number of items per page", example = "10"),
            @Parameter(name = "sortBy", description = "Field to sort by", example = "roleName"),
            @Parameter(name = "sortDirection", description = "Sort direction (asc/desc)", example = "desc")
        }
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Roles retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "Roles retrieved successfully",
                          "data": {
                            "content": [
                              {
                                "id": "507f1f77bcf86cd799439011",
                                "name": "ROLE_ADMIN",
                                "code": "ROLE_ADMIN",
                                "description": "System administrator with full privileges",
                                "isDefault": true,
                                "privileges": [
                                  {
                                    "id": "507f1f77bcf86cd799439012",
                                    "name": "User View",
                                    "code": "USER_VIEW",
                                    "description": "View user information"
                                  },
                                  {
                                    "id": "507f1f77bcf86cd799439013",
                                    "name": "Role View",
                                    "code": "ROLE_VIEW",
                                    "description": "View role information"
                                  }
                                ],
                                "createdAt": "2023-09-15T10:30:00",
                                "updatedAt": "2023-09-15T10:30:00"
                              }
                            ],
                            "page": 0,
                            "size": 10,
                            "totalElements": 5,
                            "totalPages": 1,
                            "first": true,
                            "last": true,
                            "hasNext": false,
                            "hasPrevious": false
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - ROLE_VIEW privilege required"
        )
    })
    public ResponseEntity<ApiResponse<PageResponse<RoleDTO>>> getRoles(
            @Parameter(hidden = true) RoleQueryFilter filter) {
        PageResponse<RoleDTO> roles = roleService.queryRoles(filter);
        return ResponseEntity.ok(ApiResponse.success(200, "Roles retrieved successfully", roles));
    }
    
    /**
     * Get role by ID
     * Required: Authentication + ROLE_VIEW privilege
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_VIEW')")
    @Operation(
        summary = "Get role by ID",
        description = "Retrieve a specific role by its ID. Requires ROLE_VIEW privilege."
    )
    public ResponseEntity<ApiResponse<RoleDTO>> getRoleById(@PathVariable String id) {
        RoleDTO role = roleService.getRoleById(id);
        return ResponseEntity.ok(ApiResponse.success(200, "Role retrieved successfully", role));
    }
}