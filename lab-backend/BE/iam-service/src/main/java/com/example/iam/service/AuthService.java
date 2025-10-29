package com.example.iam.service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.iam.dto.request.LoginRequest;
import com.example.iam.dto.response.LoginResponse;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;
import com.example.iam.security.JwtService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    
    @Value("${security.lock.threshold}")
    private int lockThreshold;
    
    @Value("${security.lock.duration-days}")
    private int lockDurationDays;
    
    @Value("${security.password.max-age-days}")
    private int passwordMaxAgeDays;
    
    @Value("${security.inactivity.lock-days}")
    private int inactivityLockDays;
    
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new BusinessException(401, "Invalid email"));
        
        // Check if user is deleted
        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new BusinessException(403, "This account has been deleted and is no longer accessible");
        }
        
        // Check if locked
        if (Boolean.TRUE.equals(user.getIsLocked())) {
            if (user.getLastLoginFailAt() != null) {
                Duration timeSinceLock = Duration.between(user.getLastLoginFailAt(), LocalDateTime.now());
                if (timeSinceLock.toDays() >= lockDurationDays) {
                    // Auto-unlock after duration
                    user.setIsLocked(false);
                    user.setLoginfailCount(0);
                    user.setLastLoginFailAt(null);
                    userRepository.save(user);
                } else {
                    throw new BusinessException(403, "Account is locked. Please try again after 24 hours.");
                }
            } else {
                throw new BusinessException(403, "Account is locked.");
            }
        }
        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            user.setLoginfailCount(user.getLoginfailCount() + 1);
            user.setLastLoginFailAt(LocalDateTime.now());
            
            if (user.getLoginfailCount() >= lockThreshold) {
                user.setIsLocked(true);
                userRepository.save(user);
                throw new BusinessException(403, "Account is locked due to too many failed login attempts. Try again after 24 hours.");
            }
            
            userRepository.save(user);
            throw new BusinessException(401, "Invalid password");
        }

        // Success: reset counters
        user.setLoginfailCount(0);
        user.setLastLoginFailAt(null);
        user.setIsLocked(false);
        user.setLastLoginAt(LocalDateTime.now());
        userRepository.save(user);
        
        String token = jwtService.generateToken(user, request.getRemember());
        UserDTO userDTO = mapToDTO(user);
        System.out.println("User " + user.getEmail() + " logged in successfully.");
        return new LoginResponse(token, userDTO);
    }

    public UserDTO getMe(String userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        return mapToDTO(user);
    }
    
    private UserDTO mapToDTO(User user) {
        UserDTO dto = new UserDTO();
        dto.setId(user.getId());
        dto.setFullName(user.getFullName());
        dto.setEmail(user.getEmail());
        dto.setIdentifyNumber(user.getIdentifyNumber());
        dto.setPhoneNumber(user.getPhoneNumber());
        dto.setGender(user.getGender());
        dto.setDateOfBirth(user.getDateOfBirth() != null ? user.getDateOfBirth().toString() : null);
        dto.setAddress(user.getAddress());
        dto.setLastLoginAt(user.getLastLoginAt());
        
        // Load role from roleId
        if (user.getRoleId() != null) {
            Role role = roleRepository.findById(user.getRoleId()).orElse(null);
            if (role != null) {
                RoleDTO roleDTO = new RoleDTO();
                roleDTO.setId(role.getId());
                roleDTO.setName(role.getRoleName());
                roleDTO.setCode(role.getRoleCode());
                dto.setRole(roleDTO);
                
                // Load privileges from privilegeIds
                if (role.getPrivilegeIds() != null && !role.getPrivilegeIds().isEmpty()) {
                    // Convert ObjectId to String for repository query
                    List<String> privilegeIdStrings = role.getPrivilegeIds().stream()
                            .map(ObjectId::toHexString)
                            .collect(Collectors.toList());
                    
                    List<Privilege> privileges = privilegeRepository.findAllById(privilegeIdStrings);
                    List<String> privilegeCodes = privileges.stream()
                        .map(Privilege::getPrivilegeCode)
                        .collect(Collectors.toList());
                    dto.setPrivilegeCodes(privilegeCodes);
                }
            }
        }
        
        return dto;
    }
}