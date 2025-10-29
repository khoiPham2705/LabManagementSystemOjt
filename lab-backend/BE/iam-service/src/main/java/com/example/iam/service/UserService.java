package com.example.iam.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.iam.dto.request.CreateUserRequest;
import com.example.iam.dto.request.UpdateUserRequest;
import com.example.iam.dto.request.UserQueryFilter;
import com.example.iam.dto.response.PageResponse;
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
import lombok.extern.slf4j.Slf4j;

/**
 * User management service
 * Handles user CRUD operations with comprehensive validation
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {
    
    // Validation Constants
    private static final String NAME_PATTERN = "^[a-zA-Z\\s]+$";
    private static final String EMAIL_PATTERN = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$";
    private static final String PASSWORD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_\\-+={}\\[\\]|\\\\:;\"'<>,.?/~`]).{8,}$";
    private static final String IDENTIFY_NUMBER_PATTERN = "^\\d{9,12}$";
    private static final String PHONE_NUMBER_PATTERN = "^(\\+84|0)\\d{9,10}$";
    
    // Validation Messages
    private static final String FULLNAME_REQUIRED = "Full name is required";
    private static final String FULLNAME_INVALID = "Full name can only contain letters and spaces";
    private static final String EMAIL_REQUIRED = "Email is required";
    private static final String EMAIL_INVALID = "Invalid email format";
    private static final String EMAIL_IN_USE = "Email is already in use";
    private static final String PASSWORD_REQUIRED = "Password is required";
    private static final String PASSWORD_INVALID = "Password must be at least 8 characters and include lowercase, uppercase, number, and special character";
    private static final String IDENTIFY_REQUIRED = "Identify number is required";
    private static final String IDENTIFY_INVALID = "Identify number must be 9-12 digits";
    private static final String IDENTIFY_IN_USE = "Identify number is already in use";
    private static final String PHONE_REQUIRED = "Phone number is required";
    private static final String PHONE_INVALID = "Invalid Phone number format (+84 or 0 followed by 9-10 digits)";
    private static final String PHONE_IN_USE = "Phone number is already in use";
    private static final String GENDER_REQUIRED = "Gender is required";
    private static final String GENDER_INVALID = "Gender must be either MALE or FEMALE";
    private static final String DOB_REQUIRED = "Date of birth is required";
    private static final String DOB_FORMAT = "Date of birth must be in YYYY-MM-DD format (e.g., 2000-01-31)";
    private static final String DOB_FUTURE = "Date of birth cannot be in the future";
    private static final String DOB_TOO_OLD = "Date of birth must be after January 1, 1900";
    private static final String DOB_TOO_YOUNG = "Person must be at least 1 year old";
    private static final String ADDRESS_REQUIRED = "Address is required";
    private static final String ADDRESS_TOO_LONG = "Address must not exceed 200 characters";
    private static final String ROLE_REQUIRED = "Role is required";
    private static final String ROLE_INVALID = "Invalid role ID format";
    private static final String ROLE_NOT_FOUND = "Role not found";
    
    // Business Constants
    private static final int MIN_YEAR = 1900;
    private static final int MIN_AGE_YEARS = 1;
    private static final int MAX_ADDRESS_LENGTH = 200;
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String SORT_ASC = "asc";
    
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
     * Returns error if user is deleted
     */
    public UserDTO getUserById(String id) {
        // Validate ObjectId format
        if (!ObjectId.isValid(id)) {
            throw new BusinessException(400, "Invalid user ID format");
        }
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Check if user is deleted
        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new BusinessException(404, "User not found");
        }
        
        return mapToDTO(user);
    }
    
    /**
     * Update user with comprehensive validation
     * Validates all fields and returns all errors at once
     */
    public UserDTO updateUser(String userId, UpdateUserRequest request) {
        // Validate ObjectId format
        if (!ObjectId.isValid(userId)) {
            throw new BusinessException(400, "Invalid user ID format");
        }
        
        // Check if user exists
        User existingUser = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        Map<String, String> errors = new HashMap<>();
        
        // Validate all fields and collect errors
        validateFullName(request.getFullName(), errors);
        validateEmailForUpdate(request.getEmail(), userId, errors);
        validatePhoneNumberForUpdate(request.getPhoneNumber(), userId, errors);
        
        // Validate and parse gender
        User.Gender gender = validateAndParseGender(request.getGender(), errors);
        
        // Validate and parse date of birth
        LocalDate dateOfBirth = validateAndParseDateOfBirth(request.getDateOfBirth(), errors);
        
        validateAddress(request.getAddress(), errors);
        validateRole(request.getRoleId(), errors);
        
        // If there are validation errors, throw exception with all errors
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        // All fields are validated at this point, safe to update user
        existingUser.setFullName(request.getFullName().trim());
        existingUser.setEmail(request.getEmail().trim().toLowerCase());
        existingUser.setPhoneNumber(request.getPhoneNumber().trim());
        existingUser.setGender(gender);
        existingUser.setDateOfBirth(dateOfBirth);
        existingUser.setAddress(request.getAddress().trim());
        existingUser.setRoleId(request.getRoleId());
        
        User updatedUser = updateUserInDb(existingUser);
        
        return mapToDTO(updatedUser);
    }
    
    /**
     * Soft delete user
     * Marks user as deleted and tracks who deleted it
     * 
     * @param userId ID of user to delete
     * @param deletedBy ID of user performing the deletion
     */
    public void deleteUser(String userId, String deletedBy) {
        // Validate ObjectId format
        if (!ObjectId.isValid(userId)) {
            throw new BusinessException(400, "Invalid user ID format");
        }
        
        // Check if user exists
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Check if user is already deleted
        if (Boolean.TRUE.equals(user.getIsDeleted())) {
            throw new BusinessException(400, "User is already deleted");
        }
        
        // Soft delete: mark as deleted
        user.setIsDeleted(true);
        user.setDeletedBy(deletedBy);
        user.setDeletedAt(LocalDateTime.now());
        
        userRepository.save(user);
    }
    
    /**
     * Change user password
     * Validates old password, checks new password requirements, and updates password
     * 
     * @param userId ID of user changing password
     * @param oldPassword Current password for verification
     * @param newPassword New password to set
     * @param confirmPassword Confirmation of new password
     */
    public void changePassword(String userId, String oldPassword, String newPassword, String confirmPassword) {
        Map<String, String> errors = new HashMap<>();
        
        // Validate user exists
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException(404, "User not found"));
        
        // Validate old password is not null/empty
        if (oldPassword == null || oldPassword.trim().isEmpty()) {
            errors.put("oldPassword", "Old password is required");
        }
        
        // Validate new password is not null/empty
        if (newPassword == null || newPassword.trim().isEmpty()) {
            errors.put("newPassword", PASSWORD_REQUIRED);
        }
        
        // Validate confirm password is not null/empty
        if (confirmPassword == null || confirmPassword.trim().isEmpty()) {
            errors.put("confirmPassword", "Confirm password is required");
        }
        
        // Validate old password is correct (only if old password is provided)
        if (oldPassword != null && !oldPassword.trim().isEmpty()) {
            if (!passwordEncoder.matches(oldPassword, user.getPasswordHash())) {
                errors.put("oldPassword", "The provided old password is incorrect");
            }
        }
        
        // Validate confirm password matches (only if both are provided)
        if (newPassword != null && confirmPassword != null && !confirmPassword.equals(newPassword)) {
            errors.put("confirmPassword", "Must match newPassword");
        }
        
        // Validate new password is different from old (only if both are provided)
        if (oldPassword != null && newPassword != null && newPassword.equals(oldPassword)) {
            errors.put("newPassword", "The new password cannot be the same as the old one");
        }
        
        // Validate new password format/complexity (only if provided)
        if (newPassword != null && !newPassword.trim().isEmpty() && !newPassword.matches(PASSWORD_PATTERN)) {
            errors.put("newPassword", PASSWORD_INVALID);
        }
        
        // If there are validation errors, throw exception
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        // Update password
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        user.setPasswordChangedAt(LocalDateTime.now());
        userRepository.save(user);
        
        log.info("Password changed successfully for user ID: {} at {}", userId, LocalDateTime.now());
    }
    
    /**
     * Query users with filters, pagination and sorting
     */
    public PageResponse<UserDTO> queryUsers(UserQueryFilter filter) {
        Query query = buildQueryFromFilter(filter);
        
        // Get total count before pagination
        long totalElements = mongoTemplate.count(query, User.class);
        
        // Apply sorting and pagination
        applySortingAndPagination(query, filter);
        
        // Execute query
        List<User> users = mongoTemplate.find(query, User.class);
        List<UserDTO> userDTOs = users.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        
        // Build paginated response
        return buildPageResponse(userDTOs, filter, totalElements);
    }
    
    /**
     * Build MongoDB query from filter criteria
     * Automatically excludes deleted users
     */
    private Query buildQueryFromFilter(UserQueryFilter filter) {
        Query query = new Query();
        
        // Exclude deleted users
        query.addCriteria(Criteria.where("isDeleted").ne(true));
        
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
        
        return query;
    }
    
    /**
     * Apply sorting and pagination to query
     */
    private void applySortingAndPagination(Query query, UserQueryFilter filter) {
        // Apply sorting
        Sort.Direction direction = SORT_ASC.equalsIgnoreCase(filter.getSortDirection()) 
            ? Sort.Direction.ASC 
            : Sort.Direction.DESC;
        
        String sortBy = (filter.getSortBy() != null && !filter.getSortBy().isEmpty()) 
            ? filter.getSortBy() 
            : DEFAULT_SORT_BY;
        
        query.with(Sort.by(direction, sortBy));
        
        // Apply pagination
        int page = Optional.ofNullable(filter.getPage()).orElse(DEFAULT_PAGE);
        int size = Optional.ofNullable(filter.getSize()).orElse(DEFAULT_SIZE);
        
        // Limit size to max
        if (size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }
        
        Pageable pageable = PageRequest.of(page, size);
        query.with(pageable);
    }
    
    /**
     * Build paginated response
     */
    private PageResponse<UserDTO> buildPageResponse(List<UserDTO> content, UserQueryFilter filter, long totalElements) {
        int page = Optional.ofNullable(filter.getPage()).orElse(DEFAULT_PAGE);
        int size = Optional.ofNullable(filter.getSize()).orElse(DEFAULT_SIZE);
        
        if (size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }
        
        int totalPages = (int) Math.ceil((double) totalElements / size);
        
        PageResponse<UserDTO> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(page);
        response.setSize(size);
        response.setTotalElements(totalElements);
        response.setTotalPages(totalPages);
        response.setFirst(page == 0);
        response.setLast(page >= totalPages - 1);
        response.setHasNext(page < totalPages - 1);
        response.setHasPrevious(page > 0);
        
        return response;
    }
    
    // ========== Validation Methods ==========
    
    /**
     * Public validation method for reuse in other services (e.g., AuthService)
     * Validates all user fields for registration/creation
     */
    public void validateUserFields(
            String fullName,
            String email,
            String password,
            String identifyNumber,
            String phoneNumber,
            String gender,
            LocalDate dateOfBirth,
            String address) {
        
        Map<String, String> errors = new HashMap<>();
        
        validateFullName(fullName, errors);
        validateEmail(email, errors);
        validatePassword(password, errors);
        validateIdentifyNumber(identifyNumber, errors);
        validatePhoneNumber(phoneNumber, errors);
        validateAndParseGender(gender, errors);
        validateAndParseDateOfBirth(dateOfBirth, errors);
        validateAddress(address, errors);
        
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
    }
    
    private void validateFullName(String fullName, Map<String, String> errors) {
        if (fullName == null || fullName.trim().isEmpty()) {
            errors.put("fullName", FULLNAME_REQUIRED);
        } else if (!fullName.matches(NAME_PATTERN)) {
            errors.put("fullName", FULLNAME_INVALID); 
        }
    }
    
    private void validateEmail(String email, Map<String, String> errors) {
        if (email == null || email.trim().isEmpty()) {
            errors.put("email", EMAIL_REQUIRED);
            return;
        }
        
        if (!email.matches(EMAIL_PATTERN)) {
            errors.put("email", EMAIL_INVALID);
        } else if (userRepository.existsByEmail(email)) {
            errors.put("email", EMAIL_IN_USE);
        }
    }
    
    /**
     * Validate email for update (checks for duplicates excluding current user)
     */
    private void validateEmailForUpdate(String email, String userId, Map<String, String> errors) {
        if (email == null || email.trim().isEmpty()) {
            errors.put("email", EMAIL_REQUIRED);
            return;
        }
        
        if (!email.matches(EMAIL_PATTERN)) {
            errors.put("email", EMAIL_INVALID);
        } else {
            // Check if email is already in use by another user
            userRepository.findByEmail(email).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(userId)) {
                    errors.put("email", EMAIL_IN_USE);
                }
            });
        }
    }
    
    private void validatePassword(String password, Map<String, String> errors) {
        if (password == null || password.isEmpty()) {
            errors.put("password", PASSWORD_REQUIRED);
            return;
        }
        
        if (!password.matches(PASSWORD_PATTERN)) {
            errors.put("password", PASSWORD_INVALID);
        }
    }
    
    private void validateIdentifyNumber(String identifyNumber, Map<String, String> errors) {
        if (identifyNumber == null || identifyNumber.trim().isEmpty()) {
            errors.put("identifyNumber", IDENTIFY_REQUIRED);
            return;
        }
        
        if (!identifyNumber.matches(IDENTIFY_NUMBER_PATTERN)) {
            errors.put("identifyNumber", IDENTIFY_INVALID);
        } else if (userRepository.existsByIdentifyNumber(identifyNumber)) {
            errors.put("identifyNumber", IDENTIFY_IN_USE);
        }
    }
    
    private void validatePhoneNumber(String phoneNumber, Map<String, String> errors) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            errors.put("phoneNumber", PHONE_REQUIRED);
            return;
        }
        
        if (!phoneNumber.matches(PHONE_NUMBER_PATTERN)) {
            errors.put("phoneNumber", PHONE_INVALID);
        } else if (userRepository.existsByPhoneNumber(phoneNumber)) {
            errors.put("phoneNumber", PHONE_IN_USE);
        }
    }
    
    /**
     * Validate phone number for update (checks for duplicates excluding current user)
     */
    private void validatePhoneNumberForUpdate(String phoneNumber, String userId, Map<String, String> errors) {
        if (phoneNumber == null || phoneNumber.trim().isEmpty()) {
            errors.put("phoneNumber", PHONE_REQUIRED);
            return;
        }
        
        if (!phoneNumber.matches(PHONE_NUMBER_PATTERN)) {
            errors.put("phoneNumber", PHONE_INVALID);
        } else {
            // Check if phone number is already in use by another user
            userRepository.findByPhoneNumber(phoneNumber).ifPresent(existingUser -> {
                if (!existingUser.getId().equals(userId)) {
                    errors.put("phoneNumber", PHONE_IN_USE);
                }
            });
        }
    }
    
    /**
     * Validate and parse gender from string
     * Returns null if invalid (error already added to map)
     */
    private User.Gender validateAndParseGender(String genderStr, Map<String, String> errors) {
        if (genderStr == null || genderStr.trim().isEmpty()) {
            errors.put("gender", GENDER_REQUIRED);
            return null;
        }
        
        try {
            return User.Gender.valueOf(genderStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            errors.put("gender", GENDER_INVALID);
            return null;
        }
    }
    
    /**
     * Validate and parse date of birth from string
     * Returns null if invalid (error already added to map)
     */
    private LocalDate validateAndParseDateOfBirth(String dateStr, Map<String, String> errors) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            errors.put("dateOfBirth", DOB_REQUIRED);
            return null;
        }
        
        LocalDate dateOfBirth;
        try {
            dateOfBirth = LocalDate.parse(dateStr.trim());
        } catch (Exception e) {
            errors.put("dateOfBirth", DOB_FORMAT);
            return null;
        }
        
        LocalDate now = LocalDate.now();
        LocalDate minDate = LocalDate.of(MIN_YEAR, 1, 1);
        
        if (dateOfBirth.isAfter(now)) {
            errors.put("dateOfBirth", DOB_FUTURE);
            return null;
        } else if (dateOfBirth.isBefore(minDate)) {
            errors.put("dateOfBirth", DOB_TOO_OLD);
            return null;
        } else if (dateOfBirth.isAfter(now.minusYears(MIN_AGE_YEARS))) {
            errors.put("dateOfBirth", DOB_TOO_YOUNG);
            return null;
        }
        
        return dateOfBirth;
    }
    
    /**
     * Overload for LocalDate validation (when already parsed)
     */
    private void validateAndParseDateOfBirth(LocalDate dateOfBirth, Map<String, String> errors) {
        if (dateOfBirth == null) {
            errors.put("dateOfBirth", DOB_REQUIRED);
            return;
        }
        
        LocalDate now = LocalDate.now();
        LocalDate minDate = LocalDate.of(MIN_YEAR, 1, 1);
        
        if (dateOfBirth.isAfter(now)) {
            errors.put("dateOfBirth", DOB_FUTURE);
        } else if (dateOfBirth.isBefore(minDate)) {
            errors.put("dateOfBirth", DOB_TOO_OLD);
        } else if (dateOfBirth.isAfter(now.minusYears(MIN_AGE_YEARS))) {
            errors.put("dateOfBirth", DOB_TOO_YOUNG);
        }
    }
    
    private void validateAddress(String address, Map<String, String> errors) {
        if (address == null || address.trim().isEmpty()) {
            errors.put("address", ADDRESS_REQUIRED);
        } else if (address.length() > MAX_ADDRESS_LENGTH) {
            errors.put("address", ADDRESS_TOO_LONG);
        }
    }
    
    private void validateRole(String roleId, Map<String, String> errors) {
        if (roleId == null || roleId.trim().isEmpty()) {
            errors.put("role", ROLE_REQUIRED);
            return;
        }
        
        if (!ObjectId.isValid(roleId)) {
            errors.put("role", ROLE_INVALID);
            return;
        }
        
        Role role = roleRepository.findById(roleId).orElse(null);
        if (role == null) {
            errors.put("role", ROLE_NOT_FOUND);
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
    
    /**
     * Update user in database with duplicate key error handling
     */
    private User updateUserInDb(User user) {
        try {
            return userRepository.save(user);
        } catch (Exception e) {
            // Handle MongoDB duplicate key error (in case of race condition)
            if (e.getMessage() != null && e.getMessage().contains("duplicate key")) {
                Map<String, String> duplicateErrors = new HashMap<>();
                if (e.getMessage().contains("email")) {
                    duplicateErrors.put("email", "Email is already in use");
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
