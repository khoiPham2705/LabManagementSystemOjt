package com.example.iam.service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.iam.dto.request.CreateUserRequest;
import com.example.iam.dto.request.UserQueryFilter;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.dto.response.UserDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final PasswordEncoder passwordEncoder;
    private final MongoTemplate mongoTemplate;
    
    /**
     * Create new user with comprehensive validation
     * Accepts raw string inputs and validates all fields, returning all errors at once
     */
    public UserDTO createUser(CreateUserRequest request) {
        Map<String, String> errors = new HashMap<>();
        
        // Validate all fields and collect errors
        validateFullName(request.getFullName(), errors);
        validateEmail(request.getEmail(), errors);
        validatePassword(request.getPassword(), errors);
        validateIdentifyNumber(request.getIdentifyNumber(), errors);
        validatePhoneNumber(request.getPhoneNumber(), errors);
        
        // Validate and parse gender
        User.Gender gender = validateAndParseGender(request.getGender(), errors);
        
        // Validate and parse date of birth
        LocalDate dateOfBirth = validateAndParseDateOfBirth(request.getDateOfBirth(), errors);
        
        validateAddress(request.getAddress(), errors);
        validateRole(request.getRole(), errors);
        
        // If there are validation errors, throw exception with all errors
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        // All fields are validated at this point, safe to create user
        User user = buildUser(request, gender, dateOfBirth);
        User savedUser = saveUser(user);
        
        return mapToDTO(savedUser);
    }
    
    /**
     * Get user by ID
     */
    public UserDTO getUserById(String id) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        return mapToDTO(user);
    }
    
    /**
     * Query users with filters
     */
    public List<UserDTO> queryUsers(UserQueryFilter filter) {
        Query query = new Query();
        
        if (filter.getFullName() != null && !filter.getFullName().isEmpty()) {
            query.addCriteria(Criteria.where("fullName").regex(filter.getFullName(), "i"));
        }
        
        if (filter.getGender() != null && !filter.getGender().isEmpty()) {
            query.addCriteria(Criteria.where("gender").regex("^" + filter.getGender() + "$", "i"));
        }
        
        if (filter.getIdentifyNumber() != null && !filter.getIdentifyNumber().isEmpty()) {
            query.addCriteria(Criteria.where("identifyNumber").is(filter.getIdentifyNumber()));
        }
        
        if (filter.getPhoneNumber() != null && !filter.getPhoneNumber().isEmpty()) {
            query.addCriteria(Criteria.where("phoneNumber").regex(filter.getPhoneNumber()));
        }
        
        if (filter.getAddress() != null && !filter.getAddress().isEmpty()) {
            query.addCriteria(Criteria.where("address").regex(filter.getAddress()));
        }
        
        if (filter.getEmail() != null && !filter.getEmail().isEmpty()) {
            query.addCriteria(Criteria.where("email").regex(filter.getEmail(), "i"));
        }
        
        if (filter.getRole() != null && !filter.getRole().isEmpty()) {
            query.addCriteria(Criteria.where("roleId").is(filter.getRole()));
        }
        
        List<User> users = mongoTemplate.find(query, User.class);
        return users.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    // ========== Validation Methods ==========
    
    private void validateFullName(String fullName, Map<String, String> errors) {
        if (fullName == null || fullName.trim().isEmpty()) {
            errors.put("fullName", "Full name is required");
        } else if (!fullName.matches("^[a-zA-Z\\s]+$")) {
            errors.put("fullName", "Full name can only contain letters and spaces"); 
        }
    }
    
    private void validateEmail(String email, Map<String, String> errors) {
        if (email == null || email.trim().isEmpty()) {
            errors.put("email", "Email is required");
            return;
        }
        
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$";
        if (!email.matches(emailRegex)) {
            errors.put("email", "Invalid email format");
        } else if (userRepository.existsByEmail(email)) {
            errors.put("email", "Email is already in use");
        }
    }
    
    private void validatePassword(String password, Map<String, String> errors) {
        if (password == null || password.isEmpty()) {
            errors.put("password", "Password is required");
            return;
        }
        
        String passwordRegex = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_\\-+={}\\[\\]|\\\\:;\"'<>,.?/~`]).{8,}$";
        if (!password.matches(passwordRegex)) {
            errors.put("password", 
                "Password must be at least 8 characters and include lowercase, uppercase, number, and special character");
        }
    }
    
    private void validateIdentifyNumber(String identifyNumber, Map<String, String> errors) {
        if (identifyNumber == null || identifyNumber.trim().isEmpty()) {
            errors.put("identifyNumber", "Identify number is required");
            return;
        }
        
        if (!identifyNumber.matches("^\\d{9,12}$")) {
            errors.put("identifyNumber", "Identify number must be 9-12 digits");
        } else if (userRepository.existsByIdentifyNumber(identifyNumber)) {
            errors.put("identifyNumber", "Identify number is already in use");
        }
    }
    
    private void validatePhoneNumber(String phoneNumber, Map<String, String> errors) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            errors.put("phoneNumber", "Phone number is required");
            return;
        }
        
        if (!phoneNumber.matches("^(\\+84|0)\\d{9,10}$")) {
            errors.put("phoneNumber", "Invalid Phone number format (+84 or 0 followed by 9-10 digits)");
        } else if (userRepository.existsByPhoneNumber(phoneNumber)) {
            errors.put("phoneNumber", "Phone number is already in use");
        }
    }
    
    /**
     * Validate and parse gender from string
     * Returns null if invalid (error already added to map)
     */
    private User.Gender validateAndParseGender(String genderStr, Map<String, String> errors) {
        if (genderStr == null || genderStr.trim().isEmpty()) {
            errors.put("gender", "Gender is required");
            return null;
        }
        
        try {
            return User.Gender.valueOf(genderStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            errors.put("gender", "Gender must be either MALE or FEMALE");
            return null;
        }
    }
    
    /**
     * Validate and parse date of birth from string
     * Returns null if invalid (error already added to map)
     */
    private LocalDate validateAndParseDateOfBirth(String dateStr, Map<String, String> errors) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            errors.put("dateOfBirth", "Date of birth is required");
            return null;
        }
        
        LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDate.parse(dateStr.trim());
        } catch (Exception e) {
            errors.put("dateOfBirth", "Date of birth must be in YYYY-MM-DD format (e.g., 2000-01-31)");
            return null;
        }
        
        LocalDate now = LocalDate.now();
        LocalDate minDate = LocalDate.of(1900, 1, 1);
        
        if (dateOfBirth.isAfter(now)) {
            errors.put("dateOfBirth", "Date of birth cannot be in the future");
            return null;
        } else if (dateOfBirth.isBefore(minDate)) {
            errors.put("dateOfBirth", "Date of birth must be after January 1, 1900");
            return null;
        } else if (dateOfBirth.isAfter(now.minusYears(1))) {
            errors.put("dateOfBirth", "Person must be at least 1 year old");
            return null;
        }
        
        return dateOfBirth;
    }
    
    private void validateAddress(String address, Map<String, String> errors) {
        if (address == null || address.trim().isEmpty()) {
            errors.put("address", "Address is required");
        } else if (address.length() > 200) {
            errors.put("address", "Address must not exceed 200 characters");
        }
    }
    
    private void validateRole(String roleId, Map<String, String> errors) {
        if (roleId == null || roleId.trim().isEmpty()) {
            errors.put("role", "Role is required");
            return;
        }
        
        try {
            Role role = roleRepository.findById(roleId).orElse(null);
            if (role == null) {
                errors.put("role", "Role not found");
            }
        } catch (IllegalArgumentException e) {
            errors.put("role", "Invalid role ID format");
        }
    }
    
    // ========== Helper Methods ==========
    
    private User buildUser(CreateUserRequest request, User.Gender gender, LocalDate dateOfBirth) {
        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setIdentifyNumber(request.getIdentifyNumber().trim());
        user.setPhoneNumber(request.getPhoneNumber().trim());
        user.setGender(gender);
        user.setDateOfBirth(dateOfBirth);
        user.setAddress(request.getAddress().trim());
        user.setRoleId(request.getRole());
        user.setIsActive(true);
        user.setIsLocked(false);
        user.setLoginfailCount(0);
        return user;
    }
    
    private User saveUser(User user) {
        try {
            return userRepository.save(user);
        } catch (Exception e) {
            // Handle MongoDB duplicate key error (in case of race condition)
            if (e.getMessage() != null && e.getMessage().contains("duplicate key")) {
                Map<String, String> duplicateErrors = new HashMap<>();
                if (e.getMessage().contains("email")) {
                    duplicateErrors.put("email", "Email is already in use");
                }
                if (e.getMessage().contains("identifyNumber")) {
                    duplicateErrors.put("identifyNumber", "Identify number is already in use");
                }
                if (e.getMessage().contains("phoneNumber")) {
                    duplicateErrors.put("phoneNumber", "Phone number is already in use");
                }
                throw new BusinessException(409, "Conflict", duplicateErrors);
            }
            throw e;
        }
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
                    List<Privilege> privileges = privilegeRepository.findAllById(role.getPrivilegeIds());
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
