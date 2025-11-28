package com.example.iam.service;

import java.util.ArrayList;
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
import com.example.iam.model.User;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;
import com.example.iam.repository.UserRepository;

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
    
    // Action enum for validation
    private enum Action {
        CREATE, UPDATE
    }
    
    private final RoleRepository roleRepository;
    private final PrivilegeRepository privilegeRepository;
    private final MongoTemplate mongoTemplate;
    private final UserRepository userRepository;
    private final AuditLogService auditLogService;
    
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
     * - Minimum 1 privilege required
     * @param request Create role request
     * @param userId Current user ID performing the action (for audit log)
     * @param userEmail Current user email (for audit log)
     * @throws BusinessException with validation errors map if validation fails
     */
    public RoleDTO createRole(CreateRoleRequest request, String userId, String userEmail) {
        // Collect all validation errors
        Map<String, String> errors = new HashMap<>();
        
        validateRoleName(Action.CREATE, request.getRoleName(), null, errors);
        validateRoleCode(Action.CREATE, request.getRoleCode(), null, errors);
        validateDescription(Action.CREATE, request.getDescription(), errors);
        
        List<String> privilegeIds = validatePrivilegesForCreate(request.getPrivilegeIds(), errors);
        
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        // Convert String IDs to ObjectId for MongoDB
        List<ObjectId> privilegeObjectIds = privilegeIds.stream()
                .map(ObjectId::new)
                .collect(Collectors.toList());
        
        Role role = new Role();
        role.setRoleName(request.getRoleName().trim());
        role.setRoleCode(request.getRoleCode().trim().toUpperCase());
        role.setRoleDescription(request.getDescription() != null ? request.getDescription().trim() : null);
        role.setPrivilegeIds(privilegeObjectIds);
        role.setIsDefault(false);
        
        Role savedRole = roleRepository.save(role);
        RoleDTO roleDTO = mapToDTO(savedRole);
        
        // Log role creation
        auditLogService.logRoleCreated(userId, userEmail, savedRole.getId(), savedRole.getRoleName(), savedRole.getRoleCode(), roleDTO);
        
        return roleDTO;
    }
    
    /**
     * Update an existing role with validation
     * - Validates all fields and returns all errors at once
     * - Role name and code must be unique (excluding current role)
     * - All fields are required (no partial update)
     * - Minimum 1 privilege required
     * @param roleId Role ID to update
     * @param request Update role request
     * @param userId Current user ID performing the action (for audit log)
     * @param userEmail Current user email (for audit log)
     * @throws BusinessException with validation errors map if validation fails
     */
    public RoleDTO updateRole(String roleId, UpdateRoleRequest request, String userId, String userEmail) {

        Role existingRole = validateAndGetRoleById(roleId);
        
        // Capture before state for audit log
        RoleDTO beforeData = mapToDTO(existingRole);
        
        Map<String, String> errors = new HashMap<>();
        
        validateRoleName(Action.UPDATE, request.getRoleName(), roleId, errors);
        validateRoleCode(Action.UPDATE, request.getRoleCode(), roleId, errors);
        validateDescription(Action.UPDATE, request.getDescription(), errors);
        
        List<String> privilegeIds = validatePrivilegesForCreate(request.getPrivilegeIds(), errors);
        
        if (!errors.isEmpty()) {
            throw new BusinessException(400, "Validation failed", errors);
        }
        
        existingRole.setRoleName(request.getRoleName().trim());
        existingRole.setRoleCode(request.getRoleCode().trim().toUpperCase());        
        existingRole.setRoleDescription(request.getDescription().trim());
        
        List<ObjectId> privilegeObjectIds = privilegeIds.stream()
                .map(ObjectId::new)
                .collect(Collectors.toList());
        existingRole.setPrivilegeIds(privilegeObjectIds);
        
        Role updatedRole = roleRepository.save(existingRole);
        RoleDTO afterData = mapToDTO(updatedRole);
        
        // Log role update with before/after data
        auditLogService.logRoleUpdated(userId, userEmail, roleId, updatedRole.getRoleName(), beforeData, afterData);
        
        return afterData;
    }
    
    // ==================== VALIDATION METHODS ====================
    
    /**
     * Validate role name (unified for create and update)
     * @param action CREATE or UPDATE
     * @param roleName role name to validate
     * @param currentRoleId current role ID (for update, null for create)
     * @param errors error map
     */
    private void validateRoleName(Action action, String roleName, String currentRoleId, Map<String, String> errors) {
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
            // For update, exclude current role from uniqueness check
            if (action == Action.UPDATE && existingRole.get().getId().equals(currentRoleId)) {
                return; // Same role, no conflict
            }
            errors.put("roleName", "Role name already exists");
        }
    }
    
    /**
     * Validate role code (unified for create and update)
     * @param action CREATE or UPDATE
     * @param roleCode role code to validate
     * @param currentRoleId current role ID (for update, null for create)
     * @param errors error map
     */
    private void validateRoleCode(Action action, String roleCode, String currentRoleId, Map<String, String> errors) {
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
        roleCode = roleCode.toUpperCase();
        
        // Check uniqueness
        Optional<Role> existingRole = roleRepository.findByRoleCode(roleCode.trim());
        if (existingRole.isPresent()) {
            // For update, exclude current role from uniqueness check
            if (action == Action.UPDATE && existingRole.get().getId().equals(currentRoleId)) {
                return; // Same role, no conflict
            }
            errors.put("roleCode", "Role code already exists");
        }
    }
    
    /**
     * Validate description (unified for create and update)
     * @param action CREATE or UPDATE
     * @param description description to validate
     * @param errors error map
     */
    private void validateDescription(Action action, String description, Map<String, String> errors) {
        if (description == null || description.trim().isEmpty()) {
            errors.put("description", "Description is required");
            return;
        }
        
        if (description.length() > 500) {
            errors.put("description", "Description cannot exceed 500 characters");
        }
    }
    
    
    /**
     * Validate privileges for create/update operation
     * Returns validated privilege IDs - minimum 1 privilege required
     */
    private List<String> validatePrivilegesForCreate(List<String> privilegeIds, Map<String, String> errors) {
        List<String> validatedIds = new ArrayList<>();
        
        // Privilege IDs are required (minimum 1)
        if (privilegeIds == null || privilegeIds.isEmpty()) {
            errors.put("privilegeIds", "At least one privilege is required");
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
    
    /**
     * Set role as default role
     * If setting a role as default, unset the current default role first
     * @param roleId Role ID to set as default
     * @param isDefault true to set as default, false to unset
     * @param userId Current user ID performing the action (for audit log)
     * @param userEmail Current user email (for audit log)
     * @return Updated role DTO
     */
    public RoleDTO setDefaultRole(String roleId, Boolean isDefault, String userId, String userEmail) {
        Role role = validateAndGetRoleById(roleId);
        
        // If setting as default
        if (Boolean.TRUE.equals(isDefault)) {
            // Find current default role and unset it
            Query query = new Query(Criteria.where("isDefault").is(true));
            Role currentDefaultRole = mongoTemplate.findOne(query, Role.class);
            
            String oldDefaultRoleId = null;
            if (currentDefaultRole != null && !currentDefaultRole.getId().equals(roleId)) {
                oldDefaultRoleId = currentDefaultRole.getId();
                currentDefaultRole.setIsDefault(false);
                roleRepository.save(currentDefaultRole);
                log.info("Unset default role: {} (ID: {})", currentDefaultRole.getRoleName(), currentDefaultRole.getId());
            }
            
            role.setIsDefault(true);
            Role updatedRole = roleRepository.save(role);
            log.info("Set default role: {} (ID: {})", role.getRoleName(), role.getId());
            
            // Log the default role change
            auditLogService.logDefaultRoleChanged(userId, userEmail, oldDefaultRoleId, roleId, role.getRoleName());
            
            return mapToDTO(updatedRole);
        } else {
            // If unsetting default
            if (Boolean.TRUE.equals(role.getIsDefault())) {
                role.setIsDefault(false);
                Role updatedRole = roleRepository.save(role);
                log.info("Unset default role: {} (ID: {})", role.getRoleName(), role.getId());
                return mapToDTO(updatedRole);
            }
            return mapToDTO(role);
        }
    }
    
    /**
     * Delete a role
     * Can only delete if no users are assigned to this role
     * Cannot delete default role
     * @param roleId Role ID to delete
     * @param userId Current user ID performing the action (for audit log)
     * @param userEmail Current user email (for audit log)
     */
    public void deleteRole(String roleId, String userId, String userEmail) {
        Role role = validateAndGetRoleById(roleId);
        
        // Check if role is default
        if (Boolean.TRUE.equals(role.getIsDefault())) {
            throw new BusinessException(403, "Cannot delete default role");
        }
        
        // Check if any users have this role
        Query query = new Query(Criteria.where("roleId").is(roleId));
        long userCount = mongoTemplate.count(query, User.class);
        
        if (userCount > 0) {
            throw new BusinessException(400, "Cannot delete role. " + userCount + " user(s) are currently assigned to this role.");
        }
        
        // Log before deletion
        RoleDTO roleDTO = mapToDTO(role);
        auditLogService.logRoleDeleted(userId, userEmail, roleId, role.getRoleName(), roleDTO);
        
        // Delete role
        roleRepository.deleteById(roleId);
        log.info("Deleted role: {} (ID: {})", role.getRoleName(), roleId);
    }
    
    // ==================== MAPPER METHODS ====================
    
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