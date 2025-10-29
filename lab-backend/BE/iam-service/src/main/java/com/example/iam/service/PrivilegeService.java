package com.example.iam.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.iam.dto.response.PrivilegeDTO;
import com.example.iam.model.Privilege;
import com.example.iam.repository.PrivilegeRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class PrivilegeService {
    
    private final PrivilegeRepository privilegeRepository;
    
    /**
     * Get all privileges in the system
     * @return List of all privileges sorted by name
     */
    public List<PrivilegeDTO> getAllPrivileges() {
        log.debug("Fetching all privileges from database");
        
        List<Privilege> privileges = privilegeRepository.findAll();
        
        log.info("Retrieved {} privileges", privileges.size());
        
        return privileges.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Get all default privileges (isDefault = true)
     * @return List of default privileges
     */
    public List<PrivilegeDTO> getDefaultPrivileges() {
        log.debug("Fetching default privileges (isDefault = true)");
        
        List<Privilege> defaultPrivileges = privilegeRepository.findByIsDefault(true);
        
        log.info("Retrieved {} default privileges", defaultPrivileges.size());
        
        return defaultPrivileges.stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    
    /**
     * Map Privilege entity to DTO
     */
    private PrivilegeDTO mapToDTO(Privilege privilege) {
        PrivilegeDTO dto = new PrivilegeDTO();
        dto.setId(privilege.getId());
        dto.setName(privilege.getPrivilegeName());
        dto.setCode(privilege.getPrivilegeCode());
        dto.setDescription(privilege.getDescription());
        return dto;
    }
}
