package com.example.iam.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.iam.dto.response.ApiResponse;
import com.example.iam.dto.response.PrivilegeDTO;
import com.example.iam.service.PrivilegeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/privileges")
@RequiredArgsConstructor
@Tag(name = "Privilege Management", description = "APIs for managing privileges")
@SecurityRequirement(name = "bearer-jwt")
public class PrivilegeController {
    
    private final PrivilegeService privilegeService;
    
    /**
     * Get all privileges
     * Required: Authentication + PRIVILEGE_READ privilege
     */
    @GetMapping
    @PreAuthorize("hasAuthority('PRIVILEGE_VIEW')")
    @Operation(
        summary = "Get all privileges",
        description = """
            Retrieve all privileges in the system.
            - Returns all privileges sorted by name
            - Requires PRIVILEGE_READ privilege
            """)
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Privileges retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    name = "Success Response",
                    value = """
                        {
                          "status": 200,
                          "message": "Privileges retrieved successfully",
                          "data": [
                            {
                              "id": "507f1f77bcf86cd799439011",
                              "name": "View Role",
                              "code": "ROLE_READ",
                              "description": "View all role and role details"
                            },
                            {
                              "id": "507f1f77bcf86cd799439012",
                              "name": "Create Role",
                              "code": "ROLE_CREATE",
                              "description": "Create new role"
                            }
                          ]
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing token",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Unauthorized",
                    value = """
                        {
                          "status": 401,
                          "message": "Unauthorized"
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient privileges",
            content = @Content(
                mediaType = "application/json",
                examples = @ExampleObject(
                    name = "Forbidden",
                    value = """
                        {
                          "status": 403,
                          "message": "Access denied"
                        }
                        """
                )
            )
        )
    })
    public ApiResponse<List<PrivilegeDTO>> getAllPrivileges() {
        List<PrivilegeDTO> privileges = privilegeService.getAllPrivileges();
        return ApiResponse.success(200, "Privileges retrieved successfully", privileges);
    }
    
    /**
     * Get default privileges (isDefault = true)
     * Required: Authentication + PRIVILEGE_READ privilege
     */
    @GetMapping("/defaults")
    @PreAuthorize("hasAuthority('PRIVILEGE_VIEW')")
    @Operation(
        summary = "Get default privileges",
        description = """
            Retrieve all default privileges (isDefault = true).
            - These privileges are automatically assigned to new roles if no privileges are specified
            - Requires PRIVILEGE_VIEW privilege
            """)
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "200",
            description = "Default privileges retrieved successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = ApiResponse.class),
                examples = @ExampleObject(
                    name = "Success Response",
                    value = """
                        {
                          "status": 200,
                          "message": "Default privileges retrieved successfully",
                          "data": [
                            {
                              "id": "68ff455a883f3cda947b68e8",
                              "name": "Read Only",
                              "code": "READ_ONLY",
                              "description": "Default role from system"
                            }
                          ]
                        }
                        """
                )
            )
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "401",
            description = "Unauthorized - Invalid or missing token"
        ),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient privileges"
        )
    })
    public ApiResponse<List<PrivilegeDTO>> getDefaultPrivileges() {
        List<PrivilegeDTO> privileges = privilegeService.getDefaultPrivileges();
        return ApiResponse.success(200, "Default privileges retrieved successfully", privileges);
    }
}
