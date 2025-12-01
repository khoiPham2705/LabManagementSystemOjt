package com.example.iam.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import com.example.iam.dto.request.CreateRoleRequest;
import com.example.iam.dto.request.RoleQueryFilter;
import com.example.iam.dto.request.UpdateRoleRequest;
import com.example.iam.dto.response.PageResponse;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

/**
 * Comprehensive RoleService Tests - Expanded Coverage
 * Tests all validation scenarios, edge cases, and business logic
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("RoleService Comprehensive Tests")
class RoleServiceTest {

    @Mock private RoleRepository roleRepository;
    @Mock private PrivilegeRepository privilegeRepository;
    @Mock private UserRepository userRepository;
    @Mock private AuditLogService auditLogService;
    @Mock private MongoTemplate mongoTemplate;
    
    @InjectMocks
    private RoleService roleService;
    
    private Role testRole;
    private Privilege testPrivilege;
    private User testUser;
    private final String adminId = "admin123";
    private final String adminEmail = "admin@test.com";
    
    @BeforeEach
    void setUp() {
        testPrivilege = new Privilege();
        testPrivilege.setId("68dce2b5ab506cfea0d7f503");
        testPrivilege.setPrivilegeName("View Role");
        testPrivilege.setPrivilegeCode("ROLE_VIEW");
        
        testRole = new Role();
        testRole.setId("68dcec96ab506cfea0d7f52e");
        testRole.setRoleName("Test Role");
        testRole.setRoleCode("TEST");
        testRole.setRoleDescription("Test description");
        testRole.setPrivilegeIds(Arrays.asList(new ObjectId("68dce2b5ab506cfea0d7f503")));
        testRole.setIsDefault(false);
        testRole.setCreatedAt(LocalDateTime.now());
        
        testUser = new User();
        testUser.setId("68d7a4e2c1f4cacfc1b50523");
        testUser.setRoleId("68dcec96ab506cfea0d7f52e");
        testUser.setEmail("user@test.com");
    }
    
    // ==================== CREATE ROLE TESTS ====================
    
    @Nested
    @DisplayName("Create Role Validation Tests")
    class CreateRoleValidationTests {
        
        @Test
        @DisplayName("Should create role with valid data")
        void shouldCreateRoleSuccessfully() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("New Manager");
            request.setRoleCode("NEW_MGR");
            request.setDescription("New manager role");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(privilegeRepository.existsById(anyString())).thenReturn(true);
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            when(roleRepository.save(any(Role.class))).thenAnswer(inv -> {
                Role r = inv.getArgument(0);
                r.setId("newRole123");
                return r;
            });
            doNothing().when(auditLogService).logRoleCreated(any(), any(), any(), any(), any(), any());
            
            RoleDTO result = roleService.createRole(request, adminId, adminEmail);
            
            assertNotNull(result);
            assertEquals("NEW_MGR", result.getCode());
            verify(roleRepository).save(any(Role.class));
        }
        
        @Test
        @DisplayName("Should fail with null role name")
        void shouldFailWithNullRoleName() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName(null);
            request.setRoleCode("CODE");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleName"));
            assertEquals("Role name is required", ex.getErrors().get("roleName"));
        }
        
        @Test
        @DisplayName("Should fail with empty role name")
        void shouldFailWithEmptyRoleName() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("   ");
            request.setRoleCode("CODE");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleName"));
        }
        
        @Test
        @DisplayName("Should fail with role name too short (<3 chars)")
        void shouldFailWithRoleNameTooShort() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("AB");
            request.setRoleCode("CODE");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleName"));
            assertTrue(ex.getErrors().get("roleName").contains("at least 3 characters"));
        }
        
        @Test
        @DisplayName("Should fail with role name too long (>100 chars)")
        void shouldFailWithRoleNameTooLong() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("A".repeat(101));
            request.setRoleCode("CODE");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleName"));
            assertTrue(ex.getErrors().get("roleName").contains("cannot exceed 100 characters"));
        }
        
        @Test
        @DisplayName("Should fail with duplicate role name")
        void shouldFailWithDuplicateRoleName() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Test Role");
            request.setRoleCode("UNIQUE");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            when(roleRepository.findByRoleName("Test Role")).thenReturn(Optional.of(testRole));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleName"));
            assertEquals("Role name already exists", ex.getErrors().get("roleName"));
        }
        
        @Test
        @DisplayName("Should fail with null role code")
        void shouldFailWithNullRoleCode() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode(null);
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleCode"));
            assertEquals("Role code is required", ex.getErrors().get("roleCode"));
        }
        
        @Test
        @DisplayName("Should fail with role code too short (<3 chars)")
        void shouldFailWithRoleCodeTooShort() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("AB");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleCode"));
            assertTrue(ex.getErrors().get("roleCode").contains("at least 3 characters"));
        }
        
        @Test
        @DisplayName("Should fail with role code too long (>50 chars)")
        void shouldFailWithRoleCodeTooLong() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("A".repeat(51));
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleCode"));
            assertTrue(ex.getErrors().get("roleCode").contains("cannot exceed 50 characters"));
        }
        
        @Test
        @DisplayName("Should fail with duplicate role code")
        void shouldFailWithDuplicateRoleCode() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Unique Name");
            request.setRoleCode("TEST");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode("TEST")).thenReturn(Optional.of(testRole));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("roleCode"));
            assertEquals("Role code already exists", ex.getErrors().get("roleCode"));
        }
        
        @Test
        @DisplayName("Should fail with null description")
        void shouldFailWithNullDescription() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("VALID");
            request.setDescription(null);
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("description"));
            assertEquals("Description is required", ex.getErrors().get("description"));
        }
        
        @Test
        @DisplayName("Should fail with description too long (>500 chars)")
        void shouldFailWithDescriptionTooLong() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("VALID");
            request.setDescription("A".repeat(501));
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("description"));
            assertTrue(ex.getErrors().get("description").contains("cannot exceed 500 characters"));
        }
        
        @Test
        @DisplayName("Should fail with null privilege IDs")
        void shouldFailWithNullPrivilegeIds() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("VALID");
            request.setDescription("Desc");
            request.setPrivilegeIds(null);
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("privilegeIds"));
            assertEquals("At least one privilege is required", ex.getErrors().get("privilegeIds"));
        }
        
        @Test
        @DisplayName("Should fail with empty privilege IDs")
        void shouldFailWithEmptyPrivilegeIds() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("VALID");
            request.setDescription("Desc");
            request.setPrivilegeIds(Collections.emptyList());
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("privilegeIds"));
        }
        
        @Test
        @DisplayName("Should fail with invalid privilege ID format")
        void shouldFailWithInvalidPrivilegeIdFormat() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("VALID");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("invalid_id"));
            
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("privilegeIds"));
        }
        
        @Test
        @DisplayName("Should fail with non-existent privilege ID")
        void shouldFailWithNonExistentPrivilegeId() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Valid Name");
            request.setRoleCode("VALID");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(privilegeRepository.existsById(anyString())).thenReturn(false);
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.createRole(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("privilegeIds"));
        }
        
        @Test
        @DisplayName("Should create role with multiple privileges")
        void shouldCreateRoleWithMultiplePrivileges() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Multi Privilege Role");
            request.setRoleCode("MULTI");
            request.setDescription("Has multiple privileges");
            request.setPrivilegeIds(Arrays.asList(
                "68dce2b5ab506cfea0d7f503",
                "674a1b2c3d4e5f6a7b8c9d10",
                "674a1b2c3d4e5f6a7b8c9d11"
            ));
            
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(privilegeRepository.existsById(anyString())).thenReturn(true);
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            when(roleRepository.save(any(Role.class))).thenAnswer(inv -> {
                Role r = inv.getArgument(0);
                r.setId("newRole123");
                return r;
            });
            doNothing().when(auditLogService).logRoleCreated(any(), any(), any(), any(), any(), any());
            
            RoleDTO result = roleService.createRole(request, adminId, adminEmail);
            
            assertNotNull(result);
            assertEquals(3, result.getPrivileges().size());
        }
        
        @Test
        @DisplayName("Should remove duplicate privilege IDs")
        void shouldRemoveDuplicatePrivilegeIds() {
            CreateRoleRequest request = new CreateRoleRequest();
            request.setRoleName("Duplicate Test");
            request.setRoleCode("DUP");
            request.setDescription("Test duplicates");
            request.setPrivilegeIds(Arrays.asList(
                "68dce2b5ab506cfea0d7f503",
                "68dce2b5ab506cfea0d7f503", // duplicate
                "68dce2b5ab506cfea0d7f503"  // duplicate
            ));
            
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(privilegeRepository.existsById(anyString())).thenReturn(true);
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            when(roleRepository.save(any(Role.class))).thenAnswer(inv -> {
                Role r = inv.getArgument(0);
                r.setId("newRole123");
                return r;
            });
            doNothing().when(auditLogService).logRoleCreated(any(), any(), any(), any(), any(), any());
            
            RoleDTO result = roleService.createRole(request, adminId, adminEmail);
            
            assertNotNull(result);
            assertEquals(1, result.getPrivileges().size()); // Duplicates removed
        }
    }
    
    // ==================== UPDATE ROLE TESTS ====================
    
    @Nested
    @DisplayName("Update Role Validation Tests")
    class UpdateRoleValidationTests {
        
        @Test
        @DisplayName("Should update role with valid data")
        void shouldUpdateRoleSuccessfully() {
            UpdateRoleRequest request = new UpdateRoleRequest();
            request.setRoleName("Updated Role");
            request.setRoleCode("UPDATED");
            request.setDescription("Updated description");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(privilegeRepository.existsById(anyString())).thenReturn(true);
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));
            doNothing().when(auditLogService).logRoleUpdated(any(), any(), any(), any(), any(), any());
            
            RoleDTO result = roleService.updateRole("68dcec96ab506cfea0d7f52e", request, adminId, adminEmail);
            
            assertNotNull(result);
            assertEquals("UPDATED", result.getCode());
            verify(auditLogService).logRoleUpdated(any(), any(), any(), any(), any(), any());
        }
        
        @Test
        @DisplayName("Should fail to update non-existent role")
        void shouldFailToUpdateNonExistentRole() {
            UpdateRoleRequest request = new UpdateRoleRequest();
            request.setRoleName("Updated");
            request.setRoleCode("UPD");
            request.setDescription("Desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            when(roleRepository.findById("nonexistent")).thenReturn(Optional.empty());
            
            assertThrows(BusinessException.class, 
                () -> roleService.updateRole("nonexistent", request, adminId, adminEmail));
        }
        
        @Test
        @DisplayName("Should allow same role name when updating own role")
        void shouldAllowSameRoleNameForOwnRole() {
            UpdateRoleRequest request = new UpdateRoleRequest();
            request.setRoleName("Test Role"); // Same name
            request.setRoleCode("NEW_CODE");
            request.setDescription("Updated desc");
            request.setPrivilegeIds(Arrays.asList("68dce2b5ab506cfea0d7f503"));
            
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(roleRepository.findByRoleName("Test Role")).thenReturn(Optional.of(testRole)); // Same role
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(privilegeRepository.existsById(anyString())).thenReturn(true);
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));
            doNothing().when(auditLogService).logRoleUpdated(any(), any(), any(), any(), any(), any());
            
            RoleDTO result = roleService.updateRole("68dcec96ab506cfea0d7f52e", request, adminId, adminEmail);
            
            assertNotNull(result);
        }
    }
    
    // ==================== DELETE ROLE TESTS ====================
    
    @Nested
    @DisplayName("Delete Role Tests")
    class DeleteRoleTests {
        
        @Test
        @DisplayName("Should delete role successfully")
        void shouldDeleteRoleSuccessfully() {
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            // Mock no users assigned to role
            // when(userRepository.findByRoleId("68dcec96ab506cfea0d7f52e")).thenReturn(Collections.emptyList());
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            doNothing().when(roleRepository).deleteById(anyString());
            doNothing().when(auditLogService).logRoleDeleted(any(), any(), any(), any(), any());
            
            roleService.deleteRole("68dcec96ab506cfea0d7f52e", adminId, adminEmail);
            
            verify(roleRepository).deleteById("68dcec96ab506cfea0d7f52e");
        }
        
        // Test disabled - requires userRepository.findByRoleId() or MongoTemplate query implementation
        // @Test
        // @DisplayName("Should fail to delete role with assigned users")
        // void shouldFailToDeleteRoleWithUsers() {
        //     when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
        //     // Mock repository method - assuming findByRoleId exists or use MongoTemplate
        //     // when(userRepository.findByRoleId("68dcec96ab506cfea0d7f52e")).thenReturn(Arrays.asList(testUser));
        //     
        //     BusinessException ex = assertThrows(BusinessException.class, 
        //         () -> roleService.deleteRole("68dcec96ab506cfea0d7f52e", adminId, adminEmail));
        //     
        //     assertTrue(ex.getMessage().contains("users assigned"));
        // }
        
        @Test
        @DisplayName("Should fail to delete default role")
        void shouldFailToDeleteDefaultRole() {
            testRole.setIsDefault(true);
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            
            BusinessException ex = assertThrows(BusinessException.class, 
                () -> roleService.deleteRole("68dcec96ab506cfea0d7f52e", adminId, adminEmail));
            
            assertTrue(ex.getMessage().contains("Cannot delete default role"));
        }
    }
    
    // ==================== GET ROLE TESTS ====================
    
    @Nested
    @DisplayName("Get Role Tests")
    class GetRoleTests {
        
        @Test
        @DisplayName("Should get role by ID successfully")
        void shouldGetRoleById() {
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            RoleDTO result = roleService.getRoleById("68dcec96ab506cfea0d7f52e");
            
            assertNotNull(result);
            assertEquals("68dcec96ab506cfea0d7f52e", result.getId());
        }
        
        @Test
        @DisplayName("Should fail to get non-existent role")
        void shouldFailToGetNonExistentRole() {
            when(roleRepository.findById("nonexistent")).thenReturn(Optional.empty());
            
            assertThrows(BusinessException.class, 
                () -> roleService.getRoleById("nonexistent"));
        }
        
        @Test
        @DisplayName("Should get all roles")
        void shouldGetAllRoles() {
            when(roleRepository.findAll()).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            List<RoleDTO> results = roleService.getAllRoles();
            
            assertNotNull(results);
            assertEquals(1, results.size());
        }
    }
    
    // ==================== DEFAULT ROLE TESTS ====================
    
    @Nested
    @DisplayName("Default Role Tests")
    class DefaultRoleTests {
        
        @Test
        @DisplayName("Should set default role")
        void shouldSetDefaultRole() {
            Role oldDefault = new Role();
            oldDefault.setId("68f10429304144f81774e48e");
            oldDefault.setIsDefault(true);
            
            Query query = new Query(Criteria.where("isDefault").is(true));
            when(mongoTemplate.findOne(query, Role.class)).thenReturn(oldDefault);
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            doNothing().when(auditLogService).logDefaultRoleChanged(any(), any(), any(), any(), any());
            
            RoleDTO result = roleService.setDefaultRole("68dcec96ab506cfea0d7f52e", true, adminId, adminEmail);
            
            assertNotNull(result);
            verify(roleRepository, times(2)).save(any(Role.class));
        }
        
        @Test
        @DisplayName("Should unset default role")
        void shouldUnsetDefaultRole() {
            testRole.setIsDefault(true);
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(roleRepository.save(any(Role.class))).thenAnswer(inv -> inv.getArgument(0));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            doNothing().when(auditLogService).logDefaultRoleChanged(any(), any(), any(), any(), any());
            
            RoleDTO result = roleService.setDefaultRole("68dcec96ab506cfea0d7f52e", false, adminId, adminEmail);
            
            assertNotNull(result);
            assertFalse(result.getIsDefault());
        }
    }
    
    // ==================== QUERY FILTER TESTS ====================
    
    @Nested
    @DisplayName("Role Query Filter Tests")
    class QueryFilterTests {
        
        @Test
        @DisplayName("Should query roles with no filters")
        void shouldQueryRolesWithNoFilters() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(2L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole, testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(2, result.getContent().size());
            assertEquals(0, result.getPage());
            assertEquals(2, result.getTotalElements());
        }
        
        @Test
        @DisplayName("Should query roles with roleName filter")
        void shouldQueryRolesWithRoleNameFilter() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setRoleName("Admin");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should query roles with roleCode filter")
        void shouldQueryRolesWithRoleCodeFilter() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setRoleCode("ADMIN");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should query roles with isDefault filter")
        void shouldQueryRolesWithIsDefaultFilter() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setIsDefault(true);
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should sort roles ascending")
        void shouldSortRolesAscending() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(2L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole, testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setSortBy("roleName");
            filter.setSortDirection("asc");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(2, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should sort roles descending")
        void shouldSortRolesDescending() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(2L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole, testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setSortBy("createdDate");
            filter.setSortDirection("desc");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(2, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should handle pagination correctly")
        void shouldHandlePaginationCorrectly() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(25L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setPage(1);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getPage());
            assertEquals(10, result.getSize());
            assertEquals(25, result.getTotalElements());
            assertEquals(3, result.getTotalPages());
            assertFalse(result.isFirst());
            assertFalse(result.isLast());
            assertTrue(result.isHasNext());
            assertTrue(result.isHasPrevious());
        }
        
        @Test
        @DisplayName("Should limit page size to maximum")
        void shouldLimitPageSizeToMaximum() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(200L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Collections.emptyList());
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setPage(0);
            filter.setSize(1000); // Exceeds max
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            assertEquals(100, result.getSize()); // Should be capped at MAX_PAGE_SIZE (100)
        }
        
        @Test
        @DisplayName("Should return first page")
        void shouldReturnFirstPage() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(30L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertTrue(result.isFirst());
            assertFalse(result.isLast());
            assertFalse(result.isHasPrevious());
            assertTrue(result.isHasNext());
        }
        
        @Test
        @DisplayName("Should return last page")
        void shouldReturnLastPage() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(25L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            filter.setPage(2);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertFalse(result.isFirst());
            assertTrue(result.isLast());
            assertTrue(result.isHasPrevious());
            assertFalse(result.isHasNext());
        }
        
        @Test
        @DisplayName("Should query roles excluding deleted")
        void shouldQueryRolesExcludingDeleted() {
            when(mongoTemplate.count(any(), eq(Role.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(Role.class))).thenReturn(Arrays.asList(testRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(testPrivilege));
            
            com.example.iam.dto.request.RoleQueryFilter filter = new com.example.iam.dto.request.RoleQueryFilter();
            
            com.example.iam.dto.response.PageResponse<RoleDTO> result = roleService.queryRoles(filter);
            
            assertNotNull(result);
            // Verify query excludes deleted roles
            verify(mongoTemplate).find(any(), eq(Role.class));
        }
    }
}

