package com.example.iam.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;

import com.example.iam.dto.request.CreateRoleRequest;
import com.example.iam.dto.request.UpdateRoleRequest;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

/**
 * Comprehensive Unit Tests for RoleService
 * Based on real database data from roles.json, privileges.json
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class RoleServiceCompleteTest {

    @Mock
    private RoleRepository roleRepository;
    
    @Mock
    private PrivilegeRepository privilegeRepository;
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private AuditLogService auditLogService;
    
    @Mock
    private MongoTemplate mongoTemplate;
    
    @InjectMocks
    private RoleService roleService;
    
    // Real data from database
    private final String adminRoleId = "68dcec96ab506cfea0d7f52e"; // Administrator
    private final String defaultRoleId = "68f10429304144f81774e48e"; // Read-Only User (default)
    private final String labManagerRoleId = "68f10429304144f81774e48b"; // Laboratory Manager
    private final String serviceRoleId = "68f10429304144f81774e48c"; // Service Engineer
    
    // Real privilege IDs from database
    private final String roleViewPrivilegeId = "68dce2b5ab506cfea0d7f503"; // ROLE_VIEW
    private final String roleCreatePrivilegeId = "68dce2b5ab506cfea0d7f504"; // ROLE_CREATE
    private final String roleUpdatePrivilegeId = "68dce2b5ab506cfea0d7f505"; // ROLE_UPDATE
    private final String roleDeletePrivilegeId = "68dce2b5ab506cfea0d7f506"; // ROLE_DELETE
    private final String userViewPrivilegeId = "68dce2b5ab506cfea0d7f507"; // USER_VIEW
    private final String userCreatePrivilegeId = "68dce2b5ab506cfea0d7f508"; // USER_CREATE
    
    private final String adminId = "68ed2b26d6d7046f30d10a7b";
    private final String adminEmail = "admin@example.com";
    
    private Role adminRole;
    private Role defaultRole;
    private Role labManagerRole;
    private Role serviceRole;
    private Privilege roleViewPrivilege;
    private Privilege roleCreatePrivilege;
    private Privilege userViewPrivilege;
    
    @BeforeEach
    void setUp() {
        // Setup admin role (Administrator)
        adminRole = new Role();
        adminRole.setId(adminRoleId);
        adminRole.setRoleName("Administrator");
        adminRole.setRoleCode("ADMIN");
        adminRole.setRoleDescription("Full system access with all privileges");
        adminRole.setPrivilegeIds(Arrays.asList(
            new ObjectId(roleViewPrivilegeId),
            new ObjectId(roleCreatePrivilegeId),
            new ObjectId(roleUpdatePrivilegeId),
            new ObjectId(roleDeletePrivilegeId)
        ));
        adminRole.setIsDefault(false);
        adminRole.setCreatedAt(LocalDateTime.now().minusYears(1));
        
        // Setup default role (Read-Only User)
        defaultRole = new Role();
        defaultRole.setId(defaultRoleId);
        defaultRole.setRoleName("Read-Only User");
        defaultRole.setRoleCode("DEFAUL_ROLE");
        defaultRole.setRoleDescription("Basic read-only access for new users");
        defaultRole.setPrivilegeIds(Arrays.asList(
            new ObjectId(roleViewPrivilegeId) // Only ROLE_VIEW
        ));
        defaultRole.setIsDefault(true);
        defaultRole.setCreatedAt(LocalDateTime.now().minusYears(1));
        
        // Setup lab manager role
        labManagerRole = new Role();
        labManagerRole.setId(labManagerRoleId);
        labManagerRole.setRoleName("Laboratory Manager");
        labManagerRole.setRoleCode("LAB_MANAGER");
        labManagerRole.setRoleDescription("Manages laboratory operations");
        labManagerRole.setPrivilegeIds(Arrays.asList(
            new ObjectId(roleViewPrivilegeId),
            new ObjectId(userViewPrivilegeId),
            new ObjectId(userCreatePrivilegeId)
        ));
        labManagerRole.setIsDefault(false);
        labManagerRole.setCreatedAt(LocalDateTime.now().minusMonths(6));
        
        // Setup service engineer role
        serviceRole = new Role();
        serviceRole.setId(serviceRoleId);
        serviceRole.setRoleName("Service Engineer");
        serviceRole.setRoleCode("SERVICE");
        serviceRole.setRoleDescription("Maintains and repairs lab equipment");
        serviceRole.setPrivilegeIds(Arrays.asList(
            new ObjectId(roleViewPrivilegeId)
        ));
        serviceRole.setIsDefault(false);
        serviceRole.setCreatedAt(LocalDateTime.now().minusMonths(3));
        
        // Setup privileges
        roleViewPrivilege = new Privilege();
        roleViewPrivilege.setId(roleViewPrivilegeId);
        roleViewPrivilege.setPrivilegeName("View Role");
        roleViewPrivilege.setPrivilegeCode("ROLE_VIEW");
        roleViewPrivilege.setDescription("Can view role information");
        
        roleCreatePrivilege = new Privilege();
        roleCreatePrivilege.setId(roleCreatePrivilegeId);
        roleCreatePrivilege.setPrivilegeName("Create Role");
        roleCreatePrivilege.setPrivilegeCode("ROLE_CREATE");
        roleCreatePrivilege.setDescription("Can create new roles");
        
        userViewPrivilege = new Privilege();
        userViewPrivilege.setId(userViewPrivilegeId);
        userViewPrivilege.setPrivilegeName("View User");
        userViewPrivilege.setPrivilegeCode("USER_VIEW");
        userViewPrivilege.setDescription("Can view user information");
    }
    
    @Nested
    class GetRoleByIdTests {
        
        @Test
        void shouldGetAdministratorRole() {
            // Setup
            when(roleRepository.findById(adminRoleId)).thenReturn(Optional.of(adminRole));
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            
            // Execute
            RoleDTO result = roleService.getRoleById(adminRoleId);
            
            // Verify
            assertNotNull(result);
            assertEquals(adminRoleId, result.getId());
            assertEquals("Administrator", result.getName());
            assertEquals("ADMIN", result.getCode());
            assertFalse(result.getIsDefault());
            assertEquals(4, result.getPrivileges().size());
            verify(roleRepository).findById(adminRoleId);
        }
        
        @Test
        void shouldGetDefaultRole() {
            // Setup
            when(roleRepository.findById(defaultRoleId)).thenReturn(Optional.of(defaultRole));
            when(privilegeRepository.findById(roleViewPrivilegeId)).thenReturn(Optional.of(roleViewPrivilege));
            
            // Execute
            RoleDTO result = roleService.getRoleById(defaultRoleId);
            
            // Verify
            assertNotNull(result);
            assertEquals(defaultRoleId, result.getId());
            assertEquals("Read-Only User", result.getName());
            assertEquals("DEFAUL_ROLE", result.getCode());
            assertTrue(result.getIsDefault());
            assertEquals(1, result.getPrivileges().size());
            assertEquals("ROLE_VIEW", result.getPrivileges().get(0).getCode());
        }
        
        @Test
        void shouldThrowExceptionForNonExistentRole() {
            // Setup
            String nonExistentId = "000000000000000000000000";
            when(roleRepository.findById(nonExistentId)).thenReturn(Optional.empty());
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.getRoleById(nonExistentId);
            });
            
            assertEquals(404, exception.getStatus());
            assertTrue(exception.getMessage().contains("not found"));
        }
    }
    
    @Nested
    class CreateRoleTests {
        
        private CreateRoleRequest request;
        
        @BeforeEach
        void setUp() {
            request = new CreateRoleRequest();
            request.setRoleName("New Test Role");
            request.setRoleCode("TEST_ROLE");
            request.setDescription("Test role description");
        }
        
        @Test
        void shouldCreateRoleSuccessfully() {
            // Setup - minimum 1 privilege required
            request.setPrivilegeIds(Arrays.asList(roleViewPrivilegeId));
            // Mock privilege existence validation
            when(privilegeRepository.existsById(roleViewPrivilegeId)).thenReturn(true);
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(roleRepository.save(any(Role.class))).thenReturn(serviceRole);
            lenient().when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            doNothing().when(auditLogService).logRoleCreated(anyString(), anyString(), anyString(), anyString(), anyString(), any());
            
            // Execute
            RoleDTO result = roleService.createRole(request, adminId, adminEmail);
            
            // Verify
            assertNotNull(result);
            verify(roleRepository).save(any(Role.class));
            verify(auditLogService).logRoleCreated(anyString(), anyString(), anyString(), anyString(), anyString(), any());
        }
        
        @Test
        void shouldFailToCreateRoleWithoutPrivileges() {
            // Setup - empty privilege list
            request.setPrivilegeIds(Arrays.asList());
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.createRole(request, adminId, adminEmail);
            });
            
            assertEquals(400, exception.getStatus());
            verify(roleRepository, never()).save(any(Role.class));
        }
        
        @Test
        void shouldFailToCreateRoleWithDuplicateName() {
            // Setup
            request.setPrivilegeIds(Arrays.asList(roleViewPrivilegeId));
            lenient().when(privilegeRepository.findById(roleViewPrivilegeId)).thenReturn(Optional.of(roleViewPrivilege));
            lenient().when(mongoTemplate.count(any(), eq(Privilege.class))).thenReturn(1L);
            when(roleRepository.findByRoleName("New Test Role")).thenReturn(Optional.of(adminRole));
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.createRole(request, adminId, adminEmail);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("already exists") || exception.getErrors().containsKey("roleName"));
            verify(roleRepository, never()).save(any(Role.class));
        }
        
        @Test
        void shouldFailToCreateRoleWithDuplicateCode() {
            // Setup
            request.setPrivilegeIds(Arrays.asList(roleViewPrivilegeId));
            lenient().when(privilegeRepository.findById(roleViewPrivilegeId)).thenReturn(Optional.of(roleViewPrivilege));
            lenient().when(mongoTemplate.count(any(), eq(Privilege.class))).thenReturn(1L);
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode("TEST_ROLE")).thenReturn(Optional.of(adminRole));
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.createRole(request, adminId, adminEmail);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("already exists") || exception.getErrors().containsKey("roleCode"));
            verify(roleRepository, never()).save(any(Role.class));
        }
        
        @Test
        void shouldFailToCreateRoleWithNonExistentPrivilege() {
            // Setup
            String nonExistentPrivilegeId = "000000000000000000000000";
            request.setPrivilegeIds(Arrays.asList(nonExistentPrivilegeId));
            lenient().when(mongoTemplate.count(any(), eq(Privilege.class))).thenReturn(0L);
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.createRole(request, adminId, adminEmail);
            });
            
            assertEquals(400, exception.getStatus());
            verify(roleRepository, never()).save(any(Role.class));
        }
    }
    
    @Nested
    class UpdateRoleTests {
        
        private UpdateRoleRequest request;
        
        @BeforeEach
        void setUp() {
            request = new UpdateRoleRequest();
            request.setRoleName("Updated Lab Manager");
            request.setRoleCode("ROLE_LAB_MANAGER");
            request.setDescription("Updated description");
            request.setPrivilegeIds(Arrays.asList(roleViewPrivilegeId, userViewPrivilegeId));
        }
        
        @Test
        void shouldUpdateRoleNameAndDescription() {
            // Setup
            when(roleRepository.findById(labManagerRoleId)).thenReturn(Optional.of(labManagerRole));
            // Mock privilege existence for the 2 privileges in request (roleView, userView)
            when(privilegeRepository.existsById(roleViewPrivilegeId)).thenReturn(true);
            when(privilegeRepository.existsById(userViewPrivilegeId)).thenReturn(true);
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(roleRepository.save(any(Role.class))).thenReturn(labManagerRole);
            lenient().when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            doNothing().when(auditLogService).logRoleUpdated(anyString(), anyString(), anyString(), anyString(), any(), any());
            
            // Execute
            RoleDTO result = roleService.updateRole(labManagerRoleId, request, adminId, adminEmail);
            
            // Verify
            assertNotNull(result);
            verify(roleRepository).save(any(Role.class));
            verify(auditLogService).logRoleUpdated(anyString(), anyString(), anyString(), anyString(), any(), any());
        }
        
        @Test
        void shouldUpdateRolePrivileges() {
            // Setup - change privileges
            request.setPrivilegeIds(Arrays.asList(roleViewPrivilegeId, roleCreatePrivilegeId, userViewPrivilegeId));
            when(roleRepository.findById(labManagerRoleId)).thenReturn(Optional.of(labManagerRole));
            // Mock privilege existence for all 3 privileges
            when(privilegeRepository.existsById(roleViewPrivilegeId)).thenReturn(true);
            when(privilegeRepository.existsById(roleCreatePrivilegeId)).thenReturn(true);
            when(privilegeRepository.existsById(userViewPrivilegeId)).thenReturn(true);
            when(roleRepository.findByRoleName(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findByRoleCode(anyString())).thenReturn(Optional.empty());
            when(roleRepository.save(any(Role.class))).thenReturn(labManagerRole);
            lenient().when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            doNothing().when(auditLogService).logRoleUpdated(anyString(), anyString(), anyString(), anyString(), any(), any());
            
            // Execute
            RoleDTO result = roleService.updateRole(labManagerRoleId, request, adminId, adminEmail);
            
            // Verify
            assertNotNull(result);
            verify(roleRepository).save(any(Role.class));
        }
        
        @Test
        void shouldFailToUpdateNonExistentRole() {
            // Setup
            String nonExistentRoleId = "000000000000000000000000";
            when(roleRepository.findById(nonExistentRoleId)).thenReturn(Optional.empty());
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.updateRole(nonExistentRoleId, request, adminId, adminEmail);
            });
            
            assertEquals(404, exception.getStatus());
            verify(roleRepository, never()).save(any(Role.class));
        }
    }
    
    @Nested
    class DeleteRoleTests {
        
        @Test
        void shouldDeleteNonDefaultRole() {
            // Setup
            when(roleRepository.findById(labManagerRoleId)).thenReturn(Optional.of(labManagerRole));
            when(mongoTemplate.count(any(Query.class), eq(User.class))).thenReturn(0L);
            doNothing().when(roleRepository).deleteById(labManagerRoleId);
            doNothing().when(auditLogService).logRoleDeleted(anyString(), anyString(), anyString(), anyString(), any());
            
            // Execute
            roleService.deleteRole(labManagerRoleId, adminId, adminEmail);
            
            // Verify
            verify(roleRepository).deleteById(labManagerRoleId);
            verify(auditLogService).logRoleDeleted(anyString(), anyString(), anyString(), anyString(), any());
        }
        
        @Test
        void shouldFailToDeleteDefaultRole() {
            // Setup
            when(roleRepository.findById(defaultRoleId)).thenReturn(Optional.of(defaultRole));
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.deleteRole(defaultRoleId, adminId, adminEmail);
            });
            
            assertEquals(403, exception.getStatus());
            assertTrue(exception.getMessage().contains("Cannot delete default role"));
            verify(roleRepository, never()).deleteById(any());
            verify(auditLogService, never()).logRoleDeleted(anyString(), anyString(), anyString(), anyString(), any());
        }
        
        @Test
        void shouldFailToDeleteRoleAssignedToUsers() {
            // Setup - role is assigned to 5 users
            when(roleRepository.findById(labManagerRoleId)).thenReturn(Optional.of(labManagerRole));
            when(mongoTemplate.count(any(Query.class), eq(User.class))).thenReturn(5L);
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                roleService.deleteRole(labManagerRoleId, adminId, adminEmail);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("5 user"));
            verify(roleRepository, never()).deleteById(any());
        }
    }
    
    @Nested
    class SetDefaultRoleTests {
        
        @Test
        void shouldSetNewDefaultRole() {
            // Setup
            Query query = new Query(Criteria.where("isDefault").is(true));
            when(mongoTemplate.findOne(query, Role.class)).thenReturn(defaultRole);
            when(roleRepository.findById(labManagerRoleId)).thenReturn(Optional.of(labManagerRole));
            when(roleRepository.save(any(Role.class))).thenReturn(labManagerRole);
            doNothing().when(auditLogService).logDefaultRoleChanged(anyString(), anyString(), anyString(), anyString(), anyString());
            
            // Execute
            RoleDTO result = roleService.setDefaultRole(labManagerRoleId, true, adminId, adminEmail);
            
            // Verify
            assertNotNull(result);
            verify(roleRepository, times(2)).save(any(Role.class)); // Unset old + set new
            verify(auditLogService).logDefaultRoleChanged(anyString(), anyString(), anyString(), anyString(), anyString());
        }
        
        @Test
        void shouldFailToSetNonExistentRoleAsDefault() {
            // Setup
            String nonExistentRoleId = "000000000000000000000000";
            when(roleRepository.findById(nonExistentRoleId)).thenReturn(Optional.empty());
            
            // Execute & Verify
            assertThrows(BusinessException.class, () -> {
                roleService.setDefaultRole(nonExistentRoleId, true, adminId, adminEmail);
            });
        }
    }
    
    @Nested
    class GetAllRolesTests {
        
        @Test
        void shouldGetAllRoles() {
            // Setup
            List<Role> allRoles = Arrays.asList(adminRole, defaultRole, labManagerRole, serviceRole);
            when(roleRepository.findAll()).thenReturn(allRoles);
            when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            
            // Execute
            List<RoleDTO> results = roleService.getAllRoles();
            
            // Verify
            assertNotNull(results);
            assertEquals(4, results.size());
            verify(roleRepository).findAll();
            
            // Verify all role types are present
            assertTrue(results.stream().anyMatch(r -> "ADMIN".equals(r.getCode())));
            assertTrue(results.stream().anyMatch(r -> "DEFAUL_ROLE".equals(r.getCode())));
            assertTrue(results.stream().anyMatch(r -> "LAB_MANAGER".equals(r.getCode())));
            assertTrue(results.stream().anyMatch(r -> "SERVICE".equals(r.getCode())));
            
            // Verify default role is marked correctly
            assertTrue(results.stream()
                .filter(r -> "DEFAUL_ROLE".equals(r.getCode()))
                .findFirst()
                .get()
                .getIsDefault());
        }
    }
}
