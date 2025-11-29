package com.example.iam.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.iam.dto.request.CreateRoleRequest;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

/**
 * RoleService Tests - Basic operations
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("RoleService Tests")
class RoleServiceSimpleTest {

    @Mock
    private RoleRepository roleRepository;
    
    @Mock
    private PrivilegeRepository privilegeRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private AuditLogService auditLogService;
    
    @InjectMocks
    private RoleService roleService;
    
    private Role testRole;
    private Privilege testPrivilege;
    
    @BeforeEach
    void setUp() {
        testPrivilege = new Privilege();
        testPrivilege.setId("674a1b2c3d4e5f6a7b8c9d0f");
        testPrivilege.setPrivilegeName("View Users");
        testPrivilege.setPrivilegeCode("USER_VIEW");
        
        testRole = new Role();
        testRole.setId("674a1b2c3d4e5f6a7b8c9d0e");
        testRole.setRoleName("Admin");
        testRole.setRoleCode("ADMIN");
        testRole.setPrivilegeIds(List.of(new ObjectId("674a1b2c3d4e5f6a7b8c9d0f")));
        testRole.setIsDefault(false);
    }
    
    @Test
    @DisplayName("Should create role successfully with minimum 1 privilege")
    void shouldCreateRoleSuccessfully() {
        // Given
        CreateRoleRequest request = new CreateRoleRequest();
        request.setRoleName("Manager");
        request.setRoleCode("MANAGER");
        List<String> privIds = List.of("674a1b2c3d4e5f6a7b8c9d0f");
        request.setPrivilegeIds(privIds);
        
        when(roleRepository.findByRoleName(request.getRoleName())).thenReturn(Optional.empty());
        when(roleRepository.findByRoleCode(request.getRoleCode())).thenReturn(Optional.empty());
        when(privilegeRepository.findAllById(anyList())).thenReturn(List.of(testPrivilege));
        when(roleRepository.save(any(Role.class))).thenAnswer(invocation -> {
            Role role = invocation.getArgument(0);
            role.setId("674a1b2c3d4e5f6a7b8c9d11");
            return role;
        });
        doNothing().when(auditLogService).logRoleCreated(any(), any(), any(), any(), any(), any());
        
        // When
        RoleDTO result = roleService.createRole(request, "674a1b2c3d4e5f6a7b8c9999", "admin@example.com");
        
        // Then
        assertNotNull(result);
        assertEquals("Manager", result.getName());
        assertEquals("MANAGER", result.getCode());
        assertEquals(1, result.getPrivileges().size());
        
        verify(roleRepository).save(any(Role.class));
    }
    
    @Test
    @DisplayName("Should fail to create role without privileges")
    void shouldFailToCreateRoleWithoutPrivileges() {
        // Given
        CreateRoleRequest request = new CreateRoleRequest();
        request.setRoleName("Manager");
        request.setRoleCode("MANAGER");
        request.setPrivilegeIds(List.of()); // Empty
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            roleService.createRole(request, "674a1b2c3d4e5f6a7b8c9999", "admin@example.com");
        });
        
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getErrors().containsKey("privilegeIds"));
    }
    
    @Test
    @DisplayName("Should get role by ID successfully")
    void shouldGetRoleByIdSuccessfully() {
        // Given
        String roleId = "674a1b2c3d4e5f6a7b8c9d0e";
        
        when(roleRepository.findById(roleId)).thenReturn(Optional.of(testRole));
        when(privilegeRepository.findAllById(anyList())).thenReturn(List.of(testPrivilege));
        
        // When
        RoleDTO result = roleService.getRoleById(roleId);
        
        // Then
        assertNotNull(result);
        assertEquals(roleId, result.getId());
        verify(privilegeRepository).findAllById(anyList());
    }
    
    @Test
    @DisplayName("Should fail to get non-existent role")
    void shouldFailToGetNonExistentRole() {
        // Given
        String roleId = "674a1b2c3d4e5f6a7b8c9888";
        
        when(roleRepository.findById(roleId)).thenReturn(Optional.empty());
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            roleService.getRoleById(roleId);
        });
        
        assertEquals(404, exception.getStatus());
    }
}
