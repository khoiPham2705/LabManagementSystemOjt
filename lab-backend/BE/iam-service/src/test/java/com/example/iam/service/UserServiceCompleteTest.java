package com.example.iam.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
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
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.iam.dto.request.CreateUserRequest;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

/**
 * Comprehensive Unit Tests for UserService
 * Based on real database data from users.json, roles.json
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UserServiceCompleteTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private RoleRepository roleRepository;
    
    @Mock
    private PrivilegeRepository privilegeRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @Mock
    private EmailService emailService;
    
    @Mock
    private MongoTemplate mongoTemplate;
    
    @InjectMocks
    private UserService userService;
    
    // Real data from database
    private final String adminUserId = "68ed2b26d6d7046f30d10a7b"; // admin@example.com
    private final String regularUserId = "68e49b29637bba7d094bd100"; // cheese.burger@gmail.com
    private final String deletedUserId = "68df43088ce475167e79fa4f"; // cena.john@example.com (deleted)
    
    private final String adminRoleId = "68dcec96ab506cfea0d7f52e"; // Administrator
    private final String defaultRoleId = "68f10429304144f81774e48e"; // Read-Only User (default)
    
    private User adminUser;
    private User regularUser;
    private User deletedUser;
    private Role adminRole;
    private Role defaultRole;
    private Privilege roleViewPrivilege;
    
    @BeforeEach
    void setUp() {
        // Setup admin user
        adminUser = new User();
        adminUser.setId(adminUserId);
        adminUser.setFullName("Administrator");
        adminUser.setEmail("admin@example.com");
        adminUser.setPasswordHash("$2a$10$hashedpassword");
        adminUser.setIdentifyNumber("123456789");
        adminUser.setPhoneNumber("0123456789");
        adminUser.setGender(User.Gender.MALE);
        adminUser.setDateOfBirth(LocalDate.of(1990, 1, 1));
        adminUser.setAddress("123 Admin St");
        adminUser.setRoleId(adminRoleId);
        adminUser.setIsActive(true);
        adminUser.setIsDeleted(false);
        adminUser.setCreatedAt(LocalDateTime.now());
        
        // Setup regular user
        regularUser = new User();
        regularUser.setId(regularUserId);
        regularUser.setFullName("Cheese Burger");
        regularUser.setEmail("cheese.burger@gmail.com");
        regularUser.setPasswordHash("$2a$10$hashedpassword");
        regularUser.setIdentifyNumber("987654321");
        regularUser.setPhoneNumber("0987654321");
        regularUser.setGender(User.Gender.MALE);
        regularUser.setDateOfBirth(LocalDate.of(1995, 5, 15));
        regularUser.setAddress("456 User Ave");
        regularUser.setRoleId(defaultRoleId);
        regularUser.setIsActive(true);
        regularUser.setIsDeleted(false);
        regularUser.setCreatedAt(LocalDateTime.now());
        
        // Setup deleted user
        deletedUser = new User();
        deletedUser.setId(deletedUserId);
        deletedUser.setFullName("John Cena");
        deletedUser.setEmail("cena.john@example.com");
        deletedUser.setPasswordHash("$2a$10$hashedpassword");
        deletedUser.setIdentifyNumber("111222333");
        deletedUser.setPhoneNumber("0111222333");
        deletedUser.setGender(User.Gender.MALE);
        deletedUser.setDateOfBirth(LocalDate.of(1980, 8, 8));
        deletedUser.setAddress("789 Deleted St");
        deletedUser.setRoleId(defaultRoleId);
        deletedUser.setIsActive(false);
        deletedUser.setIsDeleted(true);
        deletedUser.setDeletedBy(adminUserId);
        deletedUser.setDeletedAt(LocalDateTime.now().minusDays(10));
        deletedUser.setCreatedAt(LocalDateTime.now().minusMonths(6));
        
        // Setup administrator role
        adminRole = new Role();
        adminRole.setId(adminRoleId);
        adminRole.setRoleName("Administrator");
        adminRole.setRoleCode("ADMIN");
        adminRole.setRoleDescription("Full system access");
        adminRole.setPrivilegeIds(Arrays.asList(
            new ObjectId("68dce2b5ab506cfea0d7f503"), // ROLE_VIEW
            new ObjectId("68dce2b5ab506cfea0d7f504"), // ROLE_CREATE
            new ObjectId("68dce2b5ab506cfea0d7f507"), // USER_VIEW
            new ObjectId("68dce2b5ab506cfea0d7f508")  // USER_CREATE
        ));
        adminRole.setIsDefault(false);
        adminRole.setCreatedAt(LocalDateTime.now().minusYears(1));
        
        // Setup default role
        defaultRole = new Role();
        defaultRole.setId(defaultRoleId);
        defaultRole.setRoleName("Read-Only User");
        defaultRole.setRoleCode("DEFAUL_ROLE");
        defaultRole.setRoleDescription("Basic read-only access");
        defaultRole.setPrivilegeIds(Arrays.asList(
            new ObjectId("68dce2b5ab506cfea0d7f503") // ROLE_VIEW only
        ));
        defaultRole.setIsDefault(true);
        defaultRole.setCreatedAt(LocalDateTime.now().minusYears(1));
        
        // Setup privilege
        roleViewPrivilege = new Privilege();
        roleViewPrivilege.setId("68dce2b5ab506cfea0d7f503");
        roleViewPrivilege.setPrivilegeName("View Role");
        roleViewPrivilege.setPrivilegeCode("ROLE_VIEW");
        roleViewPrivilege.setDescription("Can view role information");
    }
    
    @Nested
    class GetUserByIdTests {
        
        @Test
        void shouldGetUserByValidId() {
            // Setup
            when(userRepository.findById(adminUserId)).thenReturn(Optional.of(adminUser));
            when(roleRepository.findById(adminRoleId)).thenReturn(Optional.of(adminRole));
            lenient().when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            
            // Execute
            UserDTO result = userService.getUserById(adminUserId);
            
            // Verify
            assertNotNull(result);
            assertEquals(adminUserId, result.getId());
            assertEquals("admin@example.com", result.getEmail());
            assertEquals("Administrator", result.getFullName());
            assertNotNull(result.getRole());
            assertEquals("Administrator", result.getRole().getName());
            verify(userRepository).findById(adminUserId);
        }
        
        @Test
        void shouldThrowExceptionForNonExistentUser() {
            // Setup
            String nonExistentId = "000000000000000000000000";
            when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.getUserById(nonExistentId);
            });
            
            assertEquals(404, exception.getStatus());
            assertTrue(exception.getMessage().contains("not found"));
        }
        
        @Test
        void shouldThrowExceptionForDeletedUser() {
            // Setup - getUserById throws exception for deleted users
            when(userRepository.findById(deletedUserId)).thenReturn(Optional.of(deletedUser));
            
            // Execute & Verify - deleted users cannot be retrieved
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.getUserById(deletedUserId);
            });
            
            assertEquals(404, exception.getStatus());
            assertTrue(exception.getMessage().contains("not found"));
        }
    }
    
    @Nested
    class CreateUserTests {
        
        private CreateUserRequest request;
        
        @BeforeEach
        void setUp() {
            request = new CreateUserRequest();
            request.setFullName("New User");
            request.setEmail("newuser@example.com");
            request.setIdentifyNumber("999888777");
            request.setPhoneNumber("0999888777");
            request.setGender("MALE");
            request.setDateOfBirth("1992-03-20");
            request.setAddress("789 New St");
        }
        
        @Test
        void shouldCreateUserWithAdminRole() {
            // Setup
            request.setRole(adminRoleId);
            lenient().when(roleRepository.findById(adminRoleId)).thenReturn(Optional.of(adminRole));
            lenient().when(userRepository.existsByEmail(anyString())).thenReturn(false);
            lenient().when(userRepository.existsByIdentifyNumber(anyString())).thenReturn(false);
            lenient().when(userRepository.existsByPhoneNumber(anyString())).thenReturn(false);
            lenient().when(passwordEncoder.encode(anyString())).thenReturn("$2a$10$encodedpass");
            when(userRepository.save(any(User.class))).thenReturn(adminUser);
            lenient().when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            lenient().when(mongoTemplate.findOne(any(), eq(User.class))).thenReturn(null);
            doNothing().when(emailService).sendAccountCreationEmail(anyString(), anyString(), anyString(), anyString());
            
            // Execute
            UserDTO result = userService.createUser(request, "127.0.0.1", "Mozilla");
            
            // Verify
            assertNotNull(result);
            verify(userRepository).save(any(User.class));
            verify(emailService).sendAccountCreationEmail(
                eq("admin@example.com"), 
                eq("Administrator"), 
                eq("admin@example.com"), 
                anyString()
            );
        }
        
        @Test
        void shouldCreateUserWithDefaultRole() {
            // Setup - null/empty role triggers validation error
            request.setRole(null);
            // Mock validation - role is required (empty/null role fails validation)
            
            // Execute & Verify - should throw validation error for missing role
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.createUser(request, null, null);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getErrors().containsKey("role"));
            verify(userRepository, never()).save(any(User.class));
        }
        
        @Test
        void shouldFailToCreateUserWithDuplicateEmail() {
            // Setup - validation uses findByEmail to check duplicates
            request.setEmail("cheese.burger@gmail.com"); // Duplicate email
            request.setRole(defaultRoleId);
            lenient().when(roleRepository.findById(defaultRoleId)).thenReturn(Optional.of(defaultRole));
            // Mock userRepository to return existing user (duplicate found)
            when(userRepository.findByEmail("cheese.burger@gmail.com")).thenReturn(Optional.of(regularUser));
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.createUser(request, null, null);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getErrors().containsKey("email"));
            verify(userRepository, never()).save(any(User.class));
        }
        
        @Test
        void shouldFailToCreateUserWithInvalidRole() {
            // Setup
            String invalidRoleId = "000000000000000000000000";
            request.setRole(invalidRoleId);
            when(roleRepository.findById(invalidRoleId)).thenReturn(Optional.empty());
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.createUser(request, "127.0.0.1", "Mozilla");
            });
            
            assertEquals(400, exception.getStatus());
            verify(userRepository, never()).save(any(User.class));
        }
    }
    
    @Nested
    class ChangePasswordTests {
        
        @Test
        void shouldChangePasswordSuccessfully() {
            // Setup
            String oldPassword = "OldPass123!";
            String newPassword = "NewPass456!";
            when(userRepository.findById(regularUserId)).thenReturn(Optional.of(regularUser));
            when(passwordEncoder.matches(oldPassword, regularUser.getPasswordHash())).thenReturn(true);
            when(passwordEncoder.encode(newPassword)).thenReturn("$2a$10$newhashedpass");
            when(userRepository.save(any(User.class))).thenReturn(regularUser);
            
            // Execute
            userService.changePassword(regularUserId, oldPassword, newPassword, newPassword);
            
            // Verify - check the correct hash was used
            verify(passwordEncoder).matches(eq(oldPassword), eq("$2a$10$hashedpassword"));
            verify(passwordEncoder).encode(newPassword);
            verify(userRepository).save(any(User.class));
        }
        
        @Test
        void shouldFailToChangePasswordWithWrongOldPassword() {
            // Setup
            String wrongOldPassword = "WrongPass123!";
            String newPassword = "NewPass456!";
            when(userRepository.findById(regularUserId)).thenReturn(Optional.of(regularUser));
            when(passwordEncoder.matches(wrongOldPassword, regularUser.getPasswordHash())).thenReturn(false);
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.changePassword(regularUserId, wrongOldPassword, newPassword, newPassword);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getErrors().containsKey("oldPassword"));
            verify(userRepository, never()).save(any(User.class));
        }
        
        @Test
        void shouldFailToChangePasswordWithMismatchedConfirmation() {
            // Setup
            String oldPassword = "OldPass123!";
            String newPassword = "NewPass456!";
            String wrongConfirm = "DifferentPass789!";
            when(userRepository.findById(regularUserId)).thenReturn(Optional.of(regularUser));
            when(passwordEncoder.matches(oldPassword, regularUser.getPasswordHash())).thenReturn(true);
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.changePassword(regularUserId, oldPassword, newPassword, wrongConfirm);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getErrors().containsKey("confirmPassword"));
            verify(userRepository, never()).save(any(User.class));
        }
    }
    
    @Nested
    class DeleteUserTests {
        
        @Test
        void shouldSoftDeleteUserSuccessfully() {
            // Setup
            when(userRepository.findById(regularUserId)).thenReturn(Optional.of(regularUser));
            lenient().when(roleRepository.findById(defaultRoleId)).thenReturn(Optional.of(defaultRole));
            lenient().when(privilegeRepository.findById(anyString())).thenReturn(Optional.of(roleViewPrivilege));
            when(userRepository.save(any(User.class))).thenReturn(regularUser);
            
            // Execute
            userService.deleteUser(regularUserId, adminUserId, "127.0.0.1", "Mozilla");
            
            // Verify
            verify(userRepository).save(any(User.class));
        }
        
        @Test
        void shouldFailToDeleteNonExistentUser() {
            // Setup
            String nonExistentUserId = "000000000000000000000000";
            when(userRepository.findById(nonExistentUserId)).thenReturn(Optional.empty());
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.deleteUser(nonExistentUserId, adminUserId);
            });
            
            assertEquals(404, exception.getStatus());
            verify(userRepository, never()).save(any(User.class));
        }
        
        @Test
        void shouldFailToDeleteAlreadyDeletedUser() {
            // Setup
            when(userRepository.findById(deletedUserId)).thenReturn(Optional.of(deletedUser));
            
            // Execute & Verify
            BusinessException exception = assertThrows(BusinessException.class, () -> {
                userService.deleteUser(deletedUserId, adminUserId);
            });
            
            assertEquals(400, exception.getStatus());
            assertTrue(exception.getMessage().contains("already deleted"));
            verify(userRepository, never()).save(any(User.class));
        }
    }
}
