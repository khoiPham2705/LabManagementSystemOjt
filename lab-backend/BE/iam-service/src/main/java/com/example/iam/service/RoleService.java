package com.example.iam.service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.bson.types.ObjectId;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.example.iam.dto.request.CreateRoleRequest;
import com.example.iam.dto.request.RoleQueryFilter;
import com.example.iam.dto.request.UpdateRoleRequest;
import com.example.iam.dto.response.PageResponse;
import com.example.iam.dto.response.PrivilegeDTO;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {
    
    // Business Constants
    private static final int DEFAULT_PAGE = 0;
    private static final int DEFAULT_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final String DEFAULT_SORT_BY = "createdAt";
    private static final String SORT_ASC = "asc";
    
    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final MongoTemplate mongoTemplate;
    
    public List<RoleDTO> getAllRoles() {
        return roleRepository.findAll().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    public RoleDTO getRoleById(String id) {
        Role role = validateAndGetRoleById(id);
        return mapToDTO(role);
    }
    
    /**
     * Create a new role with comprehensive validation
     * - Validates all fields and returns all errors at once
     * - Role name and code must be unique
     * - If no privileges provided, default to READ_ONLY
     * @throws BusinessException with validation errors map if validation fails
     */
    public RoleDTO createRole(CreateRoleRequest request) {
        // Collect all validation errors
        Map<String, String> errors = new HashMap<>();
        
        // Validate role name
        validateRoleNameForCreate(request.getRoleName(), errors);
        
        // Validate role code
        validateRoleCodeForCreate(request.getRoleCode(), errors);
        
        // Validate description
        validateDescription(request.getDescription(), errors);
        
        // Validate privileges
        List<String> privilegeIds = validatePrivilegesForCreate(request.getPrivilegeIds(), errors);
        
        // If there are any errors, throw exception with all errors
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        // Convert String IDs to ObjectId for MongoDB
        List<ObjectId> privilegeObjectIds = privilegeIds.stream()
                .map(ObjectId::new)
                .collect(Collectors.toList());
        
        // Create role
        Role role = new Role();
        role.setRoleName(request.getRoleName().trim());
        role.setRoleCode(request.getRoleCode().trim());
        role.setRoleDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        role.setPrivilegeIds(privilegeObjectIds);
        role.setIsDefault(false);
        
        Role savedRole = roleRepository.save(role);
        
        return mapToDTO(savedRole);
    }
    
    /**
     * Update an existing role with validation
     * - Validates all fields and returns all errors at once
     * - Role name and code must be unique (excluding current role)
     * - If no privileges provided, keep existing privileges
     * @throws BusinessException with validation errors map if validation fails
     */
    public RoleDTO updateRole(String roleId, UpdateRoleRequest request) {
        // Validate role exists
        Role existingRole = validateAndGetRoleById(roleId);
        
        // Check if role is default (cannot be modified)
        if (Boolean.TRUE.equals(existingRole.getIsDefault())) {
            throw new BusinessException(403, "Cannot modify default role");
        }
        
        // Collect all validation errors
        Map<String, String> errors = new HashMap<>();
        
        validateRoleNameForUpdate(roleId, request.getRoleName(), errors);
        validateRoleCodeForUpdate(roleId, request.getRoleCode(), errors);
        validateDescriptionForUpdate(request.getDescription(), errors);
        
        List<String> privilegeIds = null;
        if (request.getPrivilegeIds() != null) {
            privilegeIds = validatePrivilegesForUpdate(request.getPrivilegeIds(), errors);
        }
        
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
        
            existingRole.setRoleName(request.getRoleName().trim());
            existingRole.setRoleCode(request.getRoleCode().trim());        
            existingRole.setRoleDescription(request.getDescription().trim());
        
        if (privilegeIds != null) {
            // Convert String IDs to ObjectId for MongoDB
            List<ObjectId> privilegeObjectIds = privilegeIds.stream()
                    .map(ObjectId::new)
                    .collect(Collectors.toList());
            existingRole.setPrivilegeIds(privilegeObjectIds);
        }
        
        Role updatedRole = roleRepository.save(existingRole);
        
        return mapToDTO(updatedRole);
    }
    
    // ==================== VALIDATION METHODS ====================
    
    /**
     * Validate role name for create operation
     */
    private void validateRoleNameForCreate(String roleName, Map<String, String> errors) {
        if (roleName == null || roleName.trim().isEmpty()) {
            errors.put("roleName", "Role name is required");
            return;
        }
        
        if (roleName.trim().length() < 3) {
            errors.put("roleName", "Role name must be at least 3 characters");
            return;
        }
        
        if (roleName.trim().length() > 100) {
            errors.put("roleName", "Role name cannot exceed 100 characters");
            return;
        }
        
        // Check uniqueness
        Optional<Role> existingRole = roleRepository.findByRoleName(roleName.trim());
        if (existingRole.isPresent()) {
            errors.put("roleName", "Role name already exists");
        }
    }
    
    /**
     * Validate role code for create operation
     */
    private void validateRoleCodeForCreate(String roleCode, Map<String, String> errors) {
        if (roleCode == null || roleCode.trim().isEmpty()) {
            errors.put("roleCode", "Role code is required");
            return;
        }
        
        if (roleCode.trim().length() < 3) {
            errors.put("roleCode", "Role code must be at least 3 characters");
            return;
        }
        
        if (roleCode.trim().length() > 50) {
            errors.put("roleCode", "Role code cannot exceed 50 characters");
            return;
        }
        
        // Check pattern (uppercase and underscores only)
        if (!roleCode.trim().matches("^[A-Z_]+$")) {
            errors.put("roleCode", "Role code must contain only uppercase letters and underscores");
            return;
        }
        
        // Check uniqueness
        Optional<Role> existingRole = roleRepository.findByRoleCode(roleCode.trim());
        if (existingRole.isPresent()) {
            errors.put("roleCode", "Role code already exists");
        }
    }
    
    /**
     * Validate description (for create - required)
     */
    private void validateDescription(String description, Map<String, String> errors) {
        if (description == null || description.trim().isEmpty()) {
            errors.put("description", "Description is required");
            return;
        }
        if (description.length() > 500) {
            errors.put("description", "Description cannot exceed 500 characters");
        }
    }
    
    /**
     * Validate description for update (not empty if provided)
     */
    private void validateDescriptionForUpdate(String description, Map<String, String> errors) {
        if (description == null || description.trim().isEmpty()) {
            errors.put("description", "Description cannot be empty");
            return;
        }
        if (description.length() > 500) {
            errors.put("description", "Description cannot exceed 500 characters");
        }
    }
    
    /**
     * Validate role name for update operation (excluding current role)
     */
    private void validateRoleNameForUpdate(String roleId, String roleName, Map<String, String> errors) {
        if (roleName == null || roleName.trim().isEmpty()) {
            errors.put("roleName", "Role name is required");
            return;
        }
        
        if (roleName.trim().length() < 3) {
            errors.put("roleName", "Role name must be at least 3 characters");
            return;
        }
        
        if (roleName.trim().length() > 100) {
            errors.put("roleName", "Role name cannot exceed 100 characters");
            return;
        }
        
        Optional<Role> existingRole = roleRepository.findByRoleName(roleName.trim());
        if (existingRole.isPresent() && !existingRole.get().getId().equals(roleId)) {
            errors.put("roleName", "Role name already exists");
        }
    }
    
    /**
     * Validate role code for update operation (excluding current role)
     */
    private void validateRoleCodeForUpdate(String roleId, String roleCode, Map<String, String> errors) {
        if (roleCode == null || roleCode.trim().isEmpty()) {
            errors.put("roleCode", "Role code is required");
            return;
        }
        
        if (roleCode.trim().length() < 3) {
            errors.put("roleCode", "Role code must be at least 3 characters");
            return;
        }
        
        if (roleCode.trim().length() > 50) {
            errors.put("roleCode", "Role code cannot exceed 50 characters");
            return;
        }
        
        // Check pattern (uppercase and underscores only)
        if (!roleCode.trim().matches("^[A-Z_]+$")) {
            errors.put("roleCode", "Role code must contain only uppercase letters and underscores");
            return;
        }
        
        // Check uniqueness (excluding current role)
        Optional<Role> existingRole = roleRepository.findByRoleCode(roleCode.trim());
        if (existingRole.isPresent() && !existingRole.get().getId().equals(roleId)) {
            errors.put("roleCode", "Role code already exists");
        }
    }
    
    /**
     * Validate privileges for update operation
     * Returns validated privilege IDs (or null to keep existing privileges)
     */
    private List<String> validatePrivilegesForUpdate(List<String> privilegeIds, Map<String, String> errors) {
        if (privilegeIds == null || privilegeIds.isEmpty()) {
            return null;
        }
        
        // Remove duplicates and validate
        List<String> uniquePrivilegeIds = privilegeIds.stream()
                .filter(id -> id != null && !id.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
        
        if (uniquePrivilegeIds.isEmpty()) {
            errors.put("privilegeIds", "At least one valid privilege ID is required");
            return null;
        }
        
        // Validate ObjectId format
        List<String> invalidIds = new ArrayList<>();
        for (String id : uniquePrivilegeIds) {
            if (!ObjectId.isValid(id)) {
                invalidIds.add(id);
            }
        }
        
        if (!invalidIds.isEmpty()) {
            log.warn("Invalid privilege ID format detected: {}", invalidIds);
            errors.put("privilegeIds", "Invalid privilege ID format");
            return null;
        }
        
        // Check if privileges exist in database
        List<Privilege> existingPrivileges = privilegeRepository.findAllById(uniquePrivilegeIds);
        
        if (existingPrivileges.size() != uniquePrivilegeIds.size()) {
            Set<String> foundIds = existingPrivileges.stream()
                    .map(Privilege::getId)
                    .collect(Collectors.toSet());
            List<String> notFoundIds = uniquePrivilegeIds.stream()
                    .filter(id -> !foundIds.contains(id))
                    .collect(Collectors.toList());
            
            log.warn("Privileges not found in database: {}", notFoundIds);
            errors.put("privilegeIds", "Some privileges do not exist");
            return null;
        }
        
        return uniquePrivilegeIds;
    }
    
    /**
     * Validate privileges for create operation
     * Returns validated privilege IDs or all default privileges (isDefault = true)
     */
    private List<String> validatePrivilegesForCreate(List<String> privilegeIds, Map<String, String> errors) {
        List<String> validatedIds = new ArrayList<>();
        
        // If no privileges provided, get all default privileges
        if (privilegeIds == null || privilegeIds.isEmpty()) {
            List<Privilege> defaultPrivileges = privilegeRepository.findByIsDefault(true);
            
            if (defaultPrivileges.isEmpty()) {
                log.error("No default privileges found in system (isDefault = true)");
                errors.put("privilegeIds", "No default privileges found in system");
            } else {
                validatedIds = defaultPrivileges.stream()
                        .map(Privilege::getId)
                        .collect(Collectors.toList());
                log.info("No privileges provided, using {} default privileges: {}", 
                        validatedIds.size(), 
                        defaultPrivileges.stream()
                                .map(Privilege::getPrivilegeCode)
                                .collect(Collectors.joining(", ")));
            }
            return validatedIds;
        }
        
        // Remove duplicates and validate
        List<String> uniquePrivilegeIds = privilegeIds.stream()
                .filter(id -> id != null && !id.trim().isEmpty())
                .distinct()
                .collect(Collectors.toList());
        
        if (uniquePrivilegeIds.isEmpty()) {
            log.warn("All provided privilege IDs are null or empty. Original list size: {}", privilegeIds.size());
            errors.put("privilegeIds", "Invalid privilege IDs");
            return validatedIds;
        }
        
        // Validate all privilege IDs
        List<String> invalidFormatIds = new ArrayList<>();
        List<String> notFoundIds = new ArrayList<>();
        
        for (String privilegeId : uniquePrivilegeIds) {
            String trimmedId = privilegeId.trim();
            
            // Validate ObjectId format
            if (!ObjectId.isValid(trimmedId)) {
                invalidFormatIds.add(trimmedId);
                log.warn("Invalid privilege ID format: {}", trimmedId);
                continue;
            }
            
            // Check if privilege exists
            if (!privilegeRepository.existsById(trimmedId)) {
                notFoundIds.add(trimmedId);
                log.warn("Privilege not found with ID: {}", trimmedId);
                continue;
            }
            
            validatedIds.add(trimmedId);
        }
        
        // Log detailed error information
        if (!invalidFormatIds.isEmpty() || !notFoundIds.isEmpty()) {
            if (!invalidFormatIds.isEmpty()) {
                log.error("Invalid privilege ID format detected. Count: {}, IDs: {}", 
                         invalidFormatIds.size(), String.join(", ", invalidFormatIds));
            }
            
            if (!notFoundIds.isEmpty()) {
                log.error("Privileges not found in database. Count: {}, IDs: {}", 
                         notFoundIds.size(), String.join(", ", notFoundIds));
            }
            
            // Return generic error message to frontend
            errors.put("privilegeIds", "Invalid privilege IDs");
        }
        
        // If all privileges are invalid
        if (validatedIds.isEmpty() && !errors.containsKey("privilegeIds")) {
            log.error("No valid privileges after validation. Total invalid: {}, Invalid format: {}, Not found: {}", 
                     uniquePrivilegeIds.size(), invalidFormatIds.size(), notFoundIds.size());
            errors.put("privilegeIds", "Invalid privilege IDs");
        } else if (!validatedIds.isEmpty()) {
            log.info("Validated {} privilege IDs successfully", validatedIds.size());
        }
        
        return validatedIds;
    }
    
    /**
     * Validate if a role exists by ID
     */
    private Role validateAndGetRoleById(String roleId) {
        if (roleId == null || roleId.trim().isEmpty()) {
            throw new BusinessException(400, "Role ID must be provided");
        }
        if (!ObjectId.isValid(roleId)) {
            throw new BusinessException(400, "Invalid Role ID format");
        }
        return roleRepository.findById(roleId)
                .orElseThrow(() -> new BusinessException(404, "Role not found"));
    }
    
    // ==================== END VALIDATION METHODS ====================
    
    private RoleDTO mapToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setName(role.getRoleName());
        dto.setCode(role.getRoleCode());
        dto.setDescription(role.getRoleDescription());
        dto.setIsDefault(role.getIsDefault());
        dto.setCreatedAt(role.getCreatedAt());
        dto.setUpdatedAt(role.getUpdatedAt());
        
        // Map privileges
        if (role.getPrivilegeIds() != null && !role.getPrivilegeIds().isEmpty()) {
            List<PrivilegeDTO> privileges = role.getPrivilegeIds().stream()
                .map(ObjectId::toHexString) // Convert ObjectId to String
                .map(privilegeId -> privilegeRepository.findById(privilegeId))
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(this::mapPrivilegeToDTO)
                .collect(Collectors.toList());
            dto.setPrivileges(privileges);
        }
        
        return dto;
    }
    
    private PrivilegeDTO mapPrivilegeToDTO(Privilege privilege) {
        PrivilegeDTO dto = new PrivilegeDTO();
        dto.setId(privilege.getId());
        dto.setName(privilege.getPrivilegeName());
        dto.setCode(privilege.getPrivilegeCode());
        dto.setDescription(privilege.getDescription());
        return dto;
    }
    
    /**
     * Query roles with filters, pagination and sorting
     * Supports filtering by role name, code, description, and default status
     */
    public PageResponse<RoleDTO> queryRoles(RoleQueryFilter filter) {
        Query query = buildQueryFromFilter(filter);
        
        // Get total count before pagination
        long totalElements = mongoTemplate.count(query, Role.class);
        
        // Apply sorting and pagination
        applySortingAndPagination(query, filter);
        
        // Execute query
        List<Role> roles = mongoTemplate.find(query, Role.class);
        List<RoleDTO> roleDTOs = roles.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        
        // Build paginated response
        return buildPageResponse(roleDTOs, filter, totalElements);
    }
    
    /**
     * Build MongoDB query from filter criteria
     */
    private Query buildQueryFromFilter(RoleQueryFilter filter) {
        Query query = new Query();
        
        if (filter.getRoleName() != null && !filter.getRoleName().isEmpty()) {
            query.addCriteria(Criteria.where("roleName").regex(filter.getRoleName(), "i"));
        }
        
        if (filter.getRoleCode() != null && !filter.getRoleCode().isEmpty()) {
            query.addCriteria(Criteria.where("roleCode").regex(filter.getRoleCode(), "i"));
        }
        
        if (filter.getDescription() != null && !filter.getDescription().isEmpty()) {
            query.addCriteria(Criteria.where("roleDescription").regex(filter.getDescription(), "i"));
        }
        
        if (filter.getIsDefault() != null) {
            query.addCriteria(Criteria.where("isDefault").is(filter.getIsDefault()));
        }
        
        return query;
    }
    
    /**
     * Apply sorting and pagination to query
     */
    private void applySortingAndPagination(Query query, RoleQueryFilter filter) {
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
    private PageResponse<RoleDTO> buildPageResponse(List<RoleDTO> content, RoleQueryFilter filter, long totalElements) {
        int page = Optional.ofNullable(filter.getPage()).orElse(DEFAULT_PAGE);
        int size = Optional.ofNullable(filter.getSize()).orElse(DEFAULT_SIZE);
        
        if (size > MAX_PAGE_SIZE) {
            size = MAX_PAGE_SIZE;
        }
        
        int totalPages = (int) Math.ceil((double) totalElements / size);
        boolean first = page == 0;
        boolean last = page >= totalPages - 1;
        boolean hasNext = page < totalPages - 1;
        boolean hasPrevious = page > 0;
        
        PageResponse<RoleDTO> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(page);
        response.setSize(size);
        response.setTotalElements(totalElements);
        response.setTotalPages(totalPages);
        response.setFirst(first);
        response.setLast(last);
        response.setHasNext(hasNext);
        response.setHasPrevious(hasPrevious);
        
        return response;
    }
}