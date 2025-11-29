package com.example.iam.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.iam.dto.request.CreateRoleRequest;
import com.example.iam.dto.request.RoleQueryFilter;
import com.example.iam.dto.request.SetDefaultRoleRequest;
import com.example.iam.dto.request.UpdateRoleRequest;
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
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Role Management", description = "APIs for managing roles")
@SecurityRequirement(name = "bearer-jwt")
public class RoleController {
    
    private final RoleService roleService;
    private final com.example.iam.service.UserService userService;
    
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
    
    /**
     * Create a new role
     * Required: Authentication + ROLE_CREATE privilege
     */
    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_CREATE')")
    @Operation(
        summary = "Create a new role",
        description = """
            Create a new role with unique name and code.
            - Role name and code must be unique
            - Each role can have multiple privileges
            - If no privileges are provided, all default privileges (isDefault = true) will be assigned automatically
            - Requires ROLE_CREATE privilege
            """,
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Role creation request",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CreateRoleRequest.class),
                examples = @ExampleObject(
                    name = "Create Lab Manager Role",
                    value = """
                        {
                          "roleName": "Lab Manager",
                          "roleCode": "ROLE_LAB_MANAGER",
                          "description": "Responsible for managing lab users and monitoring operations",
                          "privilegeIds": [
                            "507f1f77bcf86cd799439012",
                            "507f1f77bcf86cd799439013"
                          ]
                        }
                        """
                )
            )
        )
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "201",
            description = "Role created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 201,
                          "message": "Role created successfully",
                          "data": {
                            "id": "670c9c12a983f3cda947b68e",
                            "name": "Lab Manager",
                            "code": "ROLE_LAB_MANAGER",
                            "description": "Responsible for managing lab users and monitoring operations",
                            "isDefault": false,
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
                            "createdAt": "2025-10-27T10:30:00",
                            "updatedAt": "2025-10-27T10:30:00"
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Invalid input - validation failed with detailed error messages",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 400,
                          "message": "Validation failed",
                          "data": {
                            "roleName": "Role name already exists",
                            "roleCode": "Role code must contain only uppercase letters and underscores",
                            "description": "Description cannot exceed 500 characters",
                            "privilegeIds": "Invalid privilege IDs"
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - ROLE_CREATE privilege required"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Privilege not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 404,
                          "message": "Privilege not found with ID: 507f1f77bcf86cd799439012",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate role name or code",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 409,
                          "message": "Role code already exists",
                          "data": null
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<RoleDTO>> createRole(
            @Valid @RequestBody CreateRoleRequest request,
            Authentication authentication) {
        String userId = authentication.getName();
        String userEmail = userService.getUserById(userId).getEmail();
        
        RoleDTO createdRole = roleService.createRole(request, userId, userEmail);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(201, "Role created successfully", createdRole));
    }
    
    /**
     * Update an existing role
     * Required: Authentication + ROLE_UPDATE privilege
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_UPDATE')")
    @Operation(
        summary = "Update an existing role",
        description = """
            Update role information. All fields are required.
            - Role name and code must remain unique
            - Default roles (isDefault = true) cannot be modified
            - All privileges must be provided (replaces existing privileges)
            - Requires ROLE_UPDATE privilege
            """,
        requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Role update request (all fields required)",
            required = true,
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = UpdateRoleRequest.class),
                examples = @ExampleObject(
                    name = "Update Lab Manager Role",
                    value = """
                        {
                          "roleName": "Senior Laboratory Manager",
                          "roleCode": "ROLE_LAB_MANAGER",
                          "description": "Senior manager with full access to laboratory operations",
                          "privilegeIds": [
                            "507f1f77bcf86cd799439012",
                            "507f1f77bcf86cd799439013",
                            "507f1f77bcf86cd799439014"
                          ]
                        }
                        """
                )
            )
        )
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Role updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 200,
                          "message": "Role updated successfully",
                          "data": {
                            "id": "507f1f77bcf86cd799439011",
                            "roleName": "Senior Laboratory Manager",
                            "roleCode": "ROLE_LAB_MANAGER",
                            "description": "Senior manager with full access to laboratory operations",
                            "isDefault": false,
                            "privileges": [
                              {
                                "id": "507f1f77bcf86cd799439012",
                                "privilegeName": "User View",
                                "privilegeCode": "USER_VIEW",
                                "privilegeDescription": "View user information"
                              },
                              {
                                "id": "507f1f77bcf86cd799439013",
                                "privilegeName": "Role View",
                                "privilegeCode": "ROLE_VIEW",
                                "privilegeDescription": "View role information"
                              }
                            ],
                            "createdAt": "2025-10-15T10:30:00",
                            "updatedAt": "2025-10-28T14:25:00"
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
                    value = """
                        {
                          "status": 400,
                          "message": "Validation failed",
                          "data": {
                            "roleName": "Role name must be at least 3 characters",
                            "roleCode": "Role code must contain only uppercase letters and underscores",
                            "privilegeIds": "Invalid privilege ID format"
                          }
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Cannot modify default role",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 403,
                          "message": "Cannot modify default role",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Role not found",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 404,
                          "message": "Role not found",
                          "data": null
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "409",
            description = "Duplicate role name or code",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    value = """
                        {
                          "status": 409,
                          "message": "Role name already exists",
                          "data": null
                        }
                        """
                )
            )
        )
    })
    public ResponseEntity<ApiResponse<RoleDTO>> updateRole(
            @PathVariable String id,
            @Valid @RequestBody UpdateRoleRequest request,
            Authentication authentication) {
        String userId = authentication.getName();
        String userEmail = userService.getUserById(userId).getEmail();
        
        RoleDTO updatedRole = roleService.updateRole(id, request, userId, userEmail);
        return ResponseEntity.ok(ApiResponse.success(200, "Role updated successfully", updatedRole));
    }
    
    /**
     * Set role as default
     * Required: Authentication + ROLE_UPDATE privilege
     */
    @PutMapping("/{id}/default")
    @PreAuthorize("hasAuthority('ROLE_UPDATE')")
    @Operation(
        summary = "Set role as default",
        description = "Set a role as the default role. If setting as default, the current default role will be unset automatically. Requires ROLE_UPDATE privilege."
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Default role updated successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Access denied - ROLE_UPDATE privilege required"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Role not found"
        )
    })
    public ResponseEntity<ApiResponse<RoleDTO>> setDefaultRole(
            @PathVariable String id,
            @Valid @RequestBody SetDefaultRoleRequest request,
            Authentication authentication) {
        String userId = authentication.getName();
        String userEmail = userService.getUserById(userId).getEmail();
        
        RoleDTO updatedRole = roleService.setDefaultRole(id, request.getIsDefault(), userId, userEmail);
        return ResponseEntity.ok(ApiResponse.success(200, "Default role updated successfully", updatedRole));
    }
    
    /**
     * Delete a role
     * Required: Authentication + ROLE_DELETE privilege
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_DELETE')")
    @Operation(
        summary = "Delete a role",
        description = """
            Delete a role by ID.
            - Cannot delete if users are assigned to this role
            - Cannot delete default role
            - Requires ROLE_DELETE privilege
            """
    )
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Role deleted successfully"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "400",
            description = "Cannot delete role - users are assigned to this role"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Cannot delete default role or access denied"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "404",
            description = "Role not found"
        )
    })
    public ResponseEntity<ApiResponse<Void>> deleteRole(
            @PathVariable String id,
            Authentication authentication) {
        String userId = authentication.getName();
        String userEmail = userService.getUserById(userId).getEmail();
        
        roleService.deleteRole(id, userId, userEmail);
        return ResponseEntity.ok(ApiResponse.success(200, "Role deleted successfully", null));
    }
}
