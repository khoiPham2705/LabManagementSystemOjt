package com.example.iam.service;

import com.example.iam.dto.response.PrivilegeDTO;
import com.example.iam.dto.response.RoleDTO;
import com.example.iam.exception.BusinessException;
import com.example.iam.model.Role;
import com.example.iam.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {
    
    private RoleRepository roleRepository;
    
    public List<RoleDTO> getAllRoles() {
        return roleRepository.findAll().stream()
            .map(this::mapToDTO)
            .collect(Collectors.toList());
    }
    
    public RoleDTO getRoleById(String id) {
        Role role = roleRepository.findById(id)
            .orElseThrow(() -> new BusinessException(404, "Role not found"));
        return mapToDTO(role);
    }
    
    private RoleDTO mapToDTO(Role role) {
        RoleDTO dto = new RoleDTO();
        dto.setId(role.getId());
        dto.setName(role.getRoleName());
        dto.setCode(role.getRoleCode());
        return dto;
    }
}