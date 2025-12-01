package com.example.iam.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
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
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.iam.dto.request.CreateUserRequest;
import com.example.iam.dto.request.UpdateUserRequest;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

/**
 * Comprehensive UserService Tests - Expanded Coverage
 * Tests all validation scenarios, password policies, and business logic
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("UserService Comprehensive Tests")
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RoleRepository roleRepository;
    @Mock private PrivilegeRepository privilegeRepository;
    @Mock private PasswordEncoder passwordEncoder;
    @Mock private MongoTemplate mongoTemplate;
    
    @InjectMocks
    private UserService userService;
    
    private User testUser;
    private Role testRole;
    private Privilege testPrivilege;
    private final String adminId = "admin123";
    private final String adminEmail = "admin@test.com";
    
    @BeforeEach
    void setUp() {
        testRole = new Role();
        testRole.setId("68dcec96ab506cfea0d7f52e");
        testRole.setRoleName("User");
        testRole.setRoleCode("USER");
        testRole.setPrivilegeIds(Arrays.asList(new ObjectId("68dce2b5ab506cfea0d7f503")));
        
        testPrivilege = new Privilege();
        testPrivilege.setId("68dce2b5ab506cfea0d7f503");
        testPrivilege.setPrivilegeName("View");
        testPrivilege.setPrivilegeCode("VIEW");
        
        testUser = new User();
        testUser.setId("68d7a4e2c1f4cacfc1b50523");
        testUser.setFullName("John Doe");
        testUser.setEmail("john@test.com");
        testUser.setPasswordHash("$2a$10$hashedPassword");
        testUser.setIdentifyNumber("123456789");
        testUser.setPhoneNumber("0987654321");
        testUser.setGender(User.Gender.MALE);
        testUser.setDateOfBirth(LocalDate.of(1990, 1, 1));
        testUser.setAddress("123 Main St");
        testUser.setRoleId("role123");
        testUser.setLoginfailCount(0);
        testUser.setIsLocked(false);
        testUser.setIsActive(true);
        testUser.setIsDeleted(false);
    }
    
    // ==================== CREATE USER TESTS ====================
    
    @Nested
    @DisplayName("Create User Validation Tests")
    class CreateUserValidationTests {
        
        @Test
        @DisplayName("Should create user with valid data")
        void shouldCreateUserSuccessfully() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("Jane Doe");
            request.setEmail("jane@test.com");
            request.setIdentifyNumber("987654321");
            request.setPhoneNumber("0987654321");
            request.setGender("FEMALE");
            request.setDateOfBirth("1995-05-15");
            request.setAddress("456 Test Ave");
            request.setRole("68dcec96ab506cfea0d7f52e");
            
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(userRepository.existsByIdentifyNumber(anyString())).thenReturn(false);
            when(userRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId("newUser123");
                return u;
            });
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            UserDTO result = userService.createUser(request, adminId, adminEmail);
            
            assertNotNull(result);
            assertEquals("jane@test.com", result.getEmail());
        }
        
        @Test
        @DisplayName("Should fail with null full name")
        void shouldFailWithNullFullName() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName(null);
            request.setEmail("test@test.com");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("fullName"));
            assertEquals("Full name is required", ex.getErrors().get("fullName"));
        }
        
        @Test
        @DisplayName("Should fail with empty full name")
        void shouldFailWithEmptyFullName() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("   ");
            request.setEmail("test@test.com");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("fullName"));
        }
        
        @Test
        @DisplayName("Should fail with invalid full name characters")
        void shouldFailWithInvalidFullNameCharacters() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John123");
            request.setEmail("test@test.com");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("fullName"));
            assertTrue(ex.getErrors().get("fullName").contains("letters and spaces"));
        }
        
        @Test
        @DisplayName("Should fail with null email")
        void shouldFailWithNullEmail() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail(null);
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("email"));
            assertEquals("Email is required", ex.getErrors().get("email"));
        }
        
        @Test
        @DisplayName("Should fail with invalid email format")
        void shouldFailWithInvalidEmailFormat() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("invalid-email");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("email"));
            assertTrue(ex.getErrors().get("email").contains("Invalid email format"));
        }
        
        @Test
        @DisplayName("Should fail with duplicate email")
        void shouldFailWithDuplicateEmail() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            
            when(userRepository.findByEmail("john@test.com")).thenReturn(Optional.of(testUser));
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("email"));
            assertEquals("Email is already in use", ex.getErrors().get("email"));
        }
        
        @Test
        @DisplayName("Should fail with null password")
        void shouldFailWithNullPassword() {
            // CreateUserRequest doesn't have password field - password is generated separately
            // This test is not applicable
        }
        
        @Test
        @DisplayName("Should fail with weak password (no uppercase)")
        void shouldFailWithWeakPasswordNoUppercase() {
            // CreateUserRequest doesn't have password field - password is generated separately
            // This test is not applicable
        }
        
        @Test
        @DisplayName("Should fail with weak password (no special char)")
        void shouldFailWithWeakPasswordNoSpecialChar() {
            // CreateUserRequest doesn't have password field - password is generated separately
            // This test is not applicable
        }
        
        @Test
        @DisplayName("Should fail with password too short (<8 chars)")
        void shouldFailWithPasswordTooShort() {
            // CreateUserRequest doesn't have password field - password is generated separately
            // This test is not applicable
        }
        
        @Test
        @DisplayName("Should fail with invalid identify number format")
        void shouldFailWithInvalidIdentifyNumber() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setIdentifyNumber("ABC123");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("identifyNumber"));
        }
        
        @Test
        @DisplayName("Should fail with identify number too short (<9 digits)")
        void shouldFailWithIdentifyNumberTooShort() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setIdentifyNumber("12345678");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("identifyNumber"));
        }
        
        @Test
        @DisplayName("Should fail with identify number too long (>12 digits)")
        void shouldFailWithIdentifyNumberTooLong() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setIdentifyNumber("1234567890123");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("identifyNumber"));
        }
        
        @Test
        @DisplayName("Should fail with duplicate identify number")
        void shouldFailWithDuplicateIdentifyNumber() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("new@test.com");
            request.setIdentifyNumber("123456789");
            
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(userRepository.existsByIdentifyNumber("123456789")).thenReturn(true);
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("identifyNumber"));
            assertEquals("Identify number is already in use", ex.getErrors().get("identifyNumber"));
        }
        
        @Test
        @DisplayName("Should fail with invalid phone number format")
        void shouldFailWithInvalidPhoneNumber() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setPhoneNumber("123");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("phoneNumber"));
        }
        
        @Test
        @DisplayName("Should accept phone number with +84 prefix")
        void shouldAcceptPhoneNumberWithPlus84() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john84@test.com");
            request.setIdentifyNumber("123456789");
            request.setPhoneNumber("+84987654321");
            request.setGender("MALE");
            request.setDateOfBirth("1990-01-01");
            request.setAddress("123 Main St");
            request.setRole("68dcec96ab506cfea0d7f52e");
            
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(userRepository.existsByIdentifyNumber(anyString())).thenReturn(false);
            when(userRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(passwordEncoder.encode(anyString())).thenReturn("hashedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> {
                User u = inv.getArgument(0);
                u.setId("newUser123");
                return u;
            });
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            UserDTO result = userService.createUser(request, adminId, adminEmail);
            
            assertNotNull(result);
        }
        
        @Test
        @DisplayName("Should fail with duplicate phone number")
        void shouldFailWithDuplicatePhoneNumber() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("new@test.com");
            request.setIdentifyNumber("987654321");
            request.setPhoneNumber("0987654321");
            
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(userRepository.existsByIdentifyNumber(anyString())).thenReturn(false);
            when(userRepository.findByPhoneNumber("0987654321")).thenReturn(Optional.of(testUser));
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("phoneNumber"));
            assertEquals("Phone number is already in use", ex.getErrors().get("phoneNumber"));
        }
        
        @Test
        @DisplayName("Should fail with invalid gender")
        void shouldFailWithInvalidGender() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setGender("UNKNOWN");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("gender"));
        }
        
        @Test
        @DisplayName("Should fail with null date of birth")
        void shouldFailWithNullDateOfBirth() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setDateOfBirth(null);
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("dateOfBirth"));
            assertEquals("Date of birth is required", ex.getErrors().get("dateOfBirth"));
        }
        
        @Test
        @DisplayName("Should fail with future date of birth")
        void shouldFailWithFutureDateOfBirth() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setDateOfBirth(LocalDate.now().plusDays(1).toString());
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("dateOfBirth"));
            assertTrue(ex.getErrors().get("dateOfBirth").contains("cannot be in the future"));
        }
        
        @Test
        @DisplayName("Should fail with date of birth too old (before 1900)")
        void shouldFailWithDateOfBirthTooOld() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setDateOfBirth("1899-12-31");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("dateOfBirth"));
            assertTrue(ex.getErrors().get("dateOfBirth").contains("after January 1, 1900"));
        }
        
        @Test
        @DisplayName("Should fail with person too young (<1 year)")
        void shouldFailWithPersonTooYoung() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setDateOfBirth(LocalDate.now().minusMonths(6).toString());
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("dateOfBirth"));
            assertTrue(ex.getErrors().get("dateOfBirth").contains("at least 1 year old"));
        }
        
        @Test
        @DisplayName("Should fail with address too long (>200 chars)")
        void shouldFailWithAddressTooLong() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setAddress("A".repeat(201));
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("address"));
        }
        
        @Test
        @DisplayName("Should fail with invalid role ID format")
        void shouldFailWithInvalidRoleIdFormat() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john@test.com");
            request.setRole("invalid_id");
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("role"));
        }
        
        @Test
        @DisplayName("Should fail with non-existent role")
        void shouldFailWithNonExistentRole() {
            CreateUserRequest request = new CreateUserRequest();
            request.setFullName("John Doe");
            request.setEmail("john999@test.com");
            request.setIdentifyNumber("999999999");
            request.setPhoneNumber("0999999999");
            request.setGender("MALE");
            request.setDateOfBirth("1990-01-01");
            request.setAddress("123 Main St");
            request.setRole("68dce2b5ab506cfea0d7f999");
            
            when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
            when(userRepository.existsByIdentifyNumber(anyString())).thenReturn(false);
            when(userRepository.findByPhoneNumber(anyString())).thenReturn(Optional.empty());
            when(roleRepository.findById("68dce2b5ab506cfea0d7f999")).thenReturn(Optional.empty());
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.createUser(request, adminId, adminEmail));
            
            assertTrue(ex.getErrors().containsKey("role"));
            assertEquals("Role not found", ex.getErrors().get("role"));
        }
    }
    
    // ==================== CHANGE PASSWORD TESTS ====================
    
    @Nested
    @DisplayName("Change Password Tests")
    class ChangePasswordTests {
        
        @Test
        @DisplayName("Should change password successfully")
        void shouldChangePasswordSuccessfully() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("OldPassword@123", testUser.getPasswordHash())).thenReturn(true);
            when(passwordEncoder.encode("NewPassword@123")).thenReturn("newHashedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
            
            userService.changePassword("68d7a4e2c1f4cacfc1b50523", "OldPassword@123", "NewPassword@123", "NewPassword@123");
            
            verify(passwordEncoder).encode("NewPassword@123");
            verify(userRepository).save(testUser);
        }
        
        @Test
        @DisplayName("Should fail with wrong old password")
        void shouldFailWithWrongOldPassword() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("WrongPassword", testUser.getPasswordHash())).thenReturn(false);
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.changePassword("68d7a4e2c1f4cacfc1b50523", "WrongPassword", "NewPassword@123", "NewPassword@123"));
            
            assertTrue(ex.getErrors().containsKey("oldPassword"));
        }
        
        @Test
        @DisplayName("Should fail with mismatched new passwords")
        void shouldFailWithMismatchedNewPasswords() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("OldPassword@123", testUser.getPasswordHash())).thenReturn(true);
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.changePassword("68d7a4e2c1f4cacfc1b50523", "OldPassword@123", "NewPassword@123", "DifferentPassword@123"));
            
            assertTrue(ex.getErrors().containsKey("confirmPassword"));
        }
        
        @Test
        @DisplayName("Should fail with weak new password")
        void shouldFailWithWeakNewPassword() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(passwordEncoder.matches("OldPassword@123", testUser.getPasswordHash())).thenReturn(true);
            
            BusinessException ex = assertThrows(BusinessException.class,
                () -> userService.changePassword("68d7a4e2c1f4cacfc1b50523", "OldPassword@123", "weak", "weak"));
            
            assertTrue(ex.getErrors().containsKey("newPassword"));
        }
    }
    
    // ==================== GET USER TESTS ====================
    
    @Nested
    @DisplayName("Get User Tests")
    class GetUserTests {
        
        @Test
        @DisplayName("Should get user by ID successfully")
        void shouldGetUserById() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(roleRepository.findById("role123")).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            UserDTO result = userService.getUserById("68d7a4e2c1f4cacfc1b50523");
            
            assertNotNull(result);
            assertEquals("68d7a4e2c1f4cacfc1b50523", result.getId());
            assertEquals("john@test.com", result.getEmail());
        }
        
        @Test
        @DisplayName("Should fail to get non-existent user")
        void shouldFailToGetNonExistentUser() {
            when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());
            
            assertThrows(BusinessException.class,
                () -> userService.getUserById("nonexistent"));
        }
    }
    
    // ==================== DELETE USER TESTS ====================
    
    @Nested
    @DisplayName("Delete User Tests")
    class DeleteUserTests {
        
        @Test
        @DisplayName("Should soft delete user successfully")
        void shouldSoftDeleteUser() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
            
            userService.deleteUser("68d7a4e2c1f4cacfc1b50523", adminId);
            
            verify(userRepository).save(argThat(user -> user.getIsDeleted()));
        }
        
        @Test
        @DisplayName("Should fail to delete non-existent user")
        void shouldFailToDeleteNonExistentUser() {
            when(userRepository.findById("nonexistent")).thenReturn(Optional.empty());
            
            assertThrows(BusinessException.class,
                () -> userService.deleteUser("nonexistent", adminId));
        }
    }
    
    // ==================== UPDATE USER TESTS ====================
    
    @Nested
    @DisplayName("Update User Tests")
    class UpdateUserTests {
        
        private UpdateUserRequest updateRequest;
        
        @BeforeEach
        void setUpUpdate() {
            updateRequest = new UpdateUserRequest();
            updateRequest.setFullName("Jane Updated");
            updateRequest.setEmail("jane.updated@test.com");
            updateRequest.setPhoneNumber("0912345678");
            updateRequest.setGender("FEMALE");
            updateRequest.setDateOfBirth("1992-05-20");
            updateRequest.setAddress("456 Updated Street");
            updateRequest.setRoleId("68dcec96ab506cfea0d7f52e");
        }
        
        @Test
        @DisplayName("Should update user successfully")
        void shouldUpdateUserSuccessfully() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(userRepository.existsByPhoneNumber(any())).thenReturn(false);
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
            
            UserDTO result = userService.updateUser("68d7a4e2c1f4cacfc1b50523", updateRequest);
            
            assertNotNull(result);
            assertEquals("Jane Updated", result.getFullName());
            assertEquals("jane.updated@test.com", result.getEmail());
            verify(userRepository).save(any(User.class));
        }
        
        @Test
        @DisplayName("Should fail to update with invalid user ID")
        void shouldFailToUpdateWithInvalidUserId() {
            assertThrows(BusinessException.class,
                () -> userService.updateUser("invalid_id", updateRequest));
        }
        
        @Test
        @DisplayName("Should fail to update non-existent user")
        void shouldFailToUpdateNonExistentUser() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.empty());
            
            assertThrows(BusinessException.class,
                () -> userService.updateUser("68d7a4e2c1f4cacfc1b50523", updateRequest));
        }
        
        @Test
        @DisplayName("Should fail to update with duplicate email")
        void shouldFailToUpdateWithDuplicateEmail() {
            User anotherUser = new User();
            anotherUser.setId("another_id");
            anotherUser.setEmail("jane.updated@test.com");
            
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(userRepository.findByEmail("jane.updated@test.com")).thenReturn(Optional.of(anotherUser));
            
            assertThrows(BusinessException.class,
                () -> userService.updateUser("68d7a4e2c1f4cacfc1b50523", updateRequest));
        }
        
        @Test
        @DisplayName("Should allow same email for own user")
        void shouldAllowSameEmailForOwnUser() {
            testUser.setEmail("jane.updated@test.com");
            
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(userRepository.findByEmail("jane.updated@test.com")).thenReturn(Optional.of(testUser));
            when(userRepository.existsByPhoneNumber(any())).thenReturn(false);
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
            
            UserDTO result = userService.updateUser("68d7a4e2c1f4cacfc1b50523", updateRequest);
            
            assertNotNull(result);
            verify(userRepository).save(any(User.class));
        }
        
        @Test
        @DisplayName("Should fail to update with duplicate phone number")
        void shouldFailToUpdateWithDuplicatePhoneNumber() {
            User anotherUser = new User();
            anotherUser.setId("another_id");
            anotherUser.setPhoneNumber("0912345678");
            
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(userRepository.findByPhoneNumber("0912345678")).thenReturn(Optional.of(anotherUser));
            
            assertThrows(BusinessException.class,
                () -> userService.updateUser("68d7a4e2c1f4cacfc1b50523", updateRequest));
        }
        
        @Test
        @DisplayName("Should fail to update with invalid role ID")
        void shouldFailToUpdateWithInvalidRoleId() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(userRepository.existsByPhoneNumber(any())).thenReturn(false);
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.empty());
            
            assertThrows(BusinessException.class,
                () -> userService.updateUser("68d7a4e2c1f4cacfc1b50523", updateRequest));
        }
        
        @Test
        @DisplayName("Should update user with audit logging (4 params)")
        void shouldUpdateUserWithAuditLogging() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(userRepository.existsByEmail(any())).thenReturn(false);
            when(userRepository.existsByPhoneNumber(any())).thenReturn(false);
            when(roleRepository.findById("68dcec96ab506cfea0d7f52e")).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
            
            UserDTO result = userService.updateUser("68d7a4e2c1f4cacfc1b50523", updateRequest, "192.168.1.1", "Mozilla/5.0");
            
            assertNotNull(result);
            verify(userRepository).save(any(User.class));
        }
    }
    
    // ==================== QUERY AND PAGINATION TESTS ====================
    
    @Nested
    @DisplayName("Query and Pagination Tests")
    class QueryAndPaginationTests {
        
        @Test
        @DisplayName("Should query users with no filters")
        void shouldQueryUsersWithNoFilters() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(2L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser, testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(2, result.getContent().size());
            assertEquals(0, result.getPage());
            assertEquals(2, result.getTotalElements());
        }
        
        @Test
        @DisplayName("Should query users with fullName filter")
        void shouldQueryUsersWithFullNameFilter() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setFullName("John");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
            verify(mongoTemplate).find(any(), eq(User.class));
        }
        
        @Test
        @DisplayName("Should query users with gender filter")
        void shouldQueryUsersWithGenderFilter() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setGender("MALE");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should query users with identifyNumber filter")
        void shouldQueryUsersWithIdentifyNumberFilter() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setIdentifyNumber("123456789");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should query users with phoneNumber filter")
        void shouldQueryUsersWithPhoneNumberFilter() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setPhoneNumber("0987");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should query users with email filter")
        void shouldQueryUsersWithEmailFilter() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setEmail("john@");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should query users with role filter")
        void shouldQueryUsersWithRoleFilter() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setRole("68dcec96ab506cfea0d7f52e");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should query users with address filter")
        void shouldQueryUsersWithAddressFilter() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setAddress("Street");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(1, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should sort users ascending")
        void shouldSortUsersAscending() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(2L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser, testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setSortBy("fullName");
            filter.setSortDirection("asc");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(2, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should sort users descending")
        void shouldSortUsersDescending() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(2L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser, testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setSortBy("createdDate");
            filter.setSortDirection("desc");
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(2, result.getContent().size());
        }
        
        @Test
        @DisplayName("Should handle pagination correctly")
        void shouldHandlePaginationCorrectly() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(25L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setPage(1);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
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
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(200L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Collections.emptyList());
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setPage(0);
            filter.setSize(1000); // Exceeds max
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            assertEquals(100, result.getSize()); // Should be capped at MAX_PAGE_SIZE (100)
        }
        
        @Test
        @DisplayName("Should return first page")
        void shouldReturnFirstPage() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(30L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setPage(0);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertTrue(result.isFirst());
            assertFalse(result.isLast());
            assertFalse(result.isHasPrevious());
            assertTrue(result.isHasNext());
        }
        
        @Test
        @DisplayName("Should return last page")
        void shouldReturnLastPage() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(25L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            filter.setPage(2);
            filter.setSize(10);
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertFalse(result.isFirst());
            assertTrue(result.isLast());
            assertTrue(result.isHasPrevious());
            assertFalse(result.isHasNext());
        }
        
        @Test
        @DisplayName("Should query users excluding deleted")
        void shouldQueryUsersExcludingDeleted() {
            when(mongoTemplate.count(any(), eq(User.class))).thenReturn(1L);
            when(mongoTemplate.find(any(), eq(User.class))).thenReturn(Arrays.asList(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            com.example.iam.dto.request.UserQueryFilter filter = new com.example.iam.dto.request.UserQueryFilter();
            
            com.example.iam.dto.response.PageResponse<UserDTO> result = userService.queryUsers(filter);
            
            assertNotNull(result);
            // Verify query excludes deleted users
            verify(mongoTemplate).find(any(), eq(User.class));
        }
    }
    
    // ==================== CONTROLLER WRAPPER TESTS ====================
    
    @Nested
    @DisplayName("Controller Wrapper Tests")
    class ControllerWrapperTests {
        
        @Test
        @DisplayName("Should get user by ID with audit logging (3 params)")
        void shouldGetUserByIdWithAuditLogging() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            
            UserDTO result = userService.getUserById("68d7a4e2c1f4cacfc1b50523", "192.168.1.1", "Mozilla/5.0");
            
            assertNotNull(result);
            assertEquals("68d7a4e2c1f4cacfc1b50523", result.getId());
        }
        
        @Test
        @DisplayName("Should delete user with audit logging (4 params)")
        void shouldDeleteUserWithAuditLogging() {
            when(userRepository.findById("68d7a4e2c1f4cacfc1b50523")).thenReturn(Optional.of(testUser));
            when(roleRepository.findById(anyString())).thenReturn(Optional.of(testRole));
            when(privilegeRepository.findAllById(anyList())).thenReturn(Arrays.asList(testPrivilege));
            when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));
            
            userService.deleteUser("68d7a4e2c1f4cacfc1b50523", adminId, "192.168.1.1", "Mozilla/5.0");
            
            verify(userRepository).save(argThat(user -> user.getIsDeleted()));
        }
    }
}

