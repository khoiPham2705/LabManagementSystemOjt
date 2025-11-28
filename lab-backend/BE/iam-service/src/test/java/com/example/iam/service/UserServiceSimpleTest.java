package com.example.iam.service;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.iam.dto.response.UserDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

/**
 * UserService Tests - Basic operations
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;
    
    @Mock
    private RoleRepository roleRepository;
    
    @Mock
    private PrivilegeRepository privilegeRepository;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserService userService;
    
    private User testUser;
    private Role testRole;
    
    @BeforeEach
    void setUp() {
        testRole = new Role();
        testRole.setId("674a1b2c3d4e5f6a7b8c9d0e");
        testRole.setRoleName("User");
        testRole.setRoleCode("USER");
        
        testUser = new User();
        testUser.setId("674a1b2c3d4e5f6a7b8c9d1a");
        testUser.setFullName("John Doe");
        testUser.setEmail("john@example.com");
        testUser.setPasswordHash("$2a$10$hashedPassword");
        testUser.setIdentifyNumber("123456789");
        testUser.setPhoneNumber("0987654321");
        testUser.setGender(User.Gender.MALE);
        testUser.setDateOfBirth(LocalDate.of(1990, 1, 1));
        testUser.setAddress("123 Main St");
        testUser.setRoleId("674a1b2c3d4e5f6a7b8c9d0e");
        testUser.setLoginfailCount(0);
        testUser.setIsLocked(false);
        testUser.setIsActive(true);
        testUser.setIsDeleted(false);
    }
    
    @Test
    @DisplayName("Should get user by ID successfully")
    void shouldGetUserByIdSuccessfully() {
        // Given
        String userId = "674a1b2c3d4e5f6a7b8c9d1a";
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(roleRepository.findById(testUser.getRoleId())).thenReturn(Optional.of(testRole));
        when(privilegeRepository.findAllById(anyList())).thenReturn(java.util.List.of());
        
        // When
        UserDTO result = userService.getUserById(userId);
        
        // Then
        assertNotNull(result);
        assertEquals(userId, result.getId());
        assertEquals("john@example.com", result.getEmail());
        assertEquals("John Doe", result.getFullName());
    }
    
    @Test
    @DisplayName("Should fail to get non-existent user")
    void shouldFailToGetNonExistentUser() {
        // Given
        String userId = "674a1b2c3d4e5f6a7b8c9999";
        
        when(userRepository.findById(userId)).thenReturn(Optional.empty());
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.getUserById(userId);
        });
        
        assertTrue(exception.getStatus() == 404 || exception.getStatus() == 400);
    }
    
    @Test
    @DisplayName("Should change password successfully")
    void shouldChangePasswordSuccessfully() {
        // Given
        String userId = "674a1b2c3d4e5f6a7b8c9d1a";
        String oldPassword = "OldPassword@123";
        String newPassword = "NewPassword@123";
        String confirmPassword = "NewPassword@123";
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(oldPassword, testUser.getPasswordHash())).thenReturn(true);
        when(passwordEncoder.encode(newPassword)).thenReturn("newHashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // When
        userService.changePassword(userId, oldPassword, newPassword, confirmPassword);
        
        // Then
        verify(passwordEncoder).encode(newPassword);
        verify(userRepository).save(testUser);
    }
    
    @Test
    @DisplayName("Should fail to change password with wrong old password")
    void shouldFailToChangePasswordWithWrongOldPassword() {
        // Given
        String userId = "674a1b2c3d4e5f6a7b8c9d1a";
        String oldPassword = "WrongPassword";
        String newPassword = "NewPassword@123";
        String confirmPassword = "NewPassword@123";
        
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(passwordEncoder.matches(oldPassword, testUser.getPasswordHash())).thenReturn(false);
        
        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.changePassword(userId, oldPassword, newPassword, confirmPassword);
        });
        
        assertEquals(400, exception.getStatus());
        assertTrue(exception.getErrors().containsKey("oldPassword"));
    }
}
