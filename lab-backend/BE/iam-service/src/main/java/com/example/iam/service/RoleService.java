package com.example.iam.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import com.example.iam.dto.request.RoleQueryFilter;
import com.example.iam.dto.response.PageResponse;
import com.example.iam.dto.response.PrivilegeDTO;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Privilege;
import com.example.iam.model.Role;
import com.example.iam.repository.PrivilegeRepository;
import com.example.iam.repository.RoleRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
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
        if (id == null || id.isEmpty()) {
            throw new BusinessException(400, "Role ID must be provided");
        }
        String regex= "^[a-fA-F0-9]{24}$";
        if (!id.matches(regex)) {
            throw new BusinessException(400, "Invalid Role ID format");
        }
        Role role = roleRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "Role not found"));
        return mapToDTO(role);
    }
    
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