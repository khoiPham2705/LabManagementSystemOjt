package com.example.iam.service;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.iam.dto.response.PrivilegeDTO;
import com.example.iam.model.Privilege;
import com.example.iam.repository.PrivilegeRepository;

/**
 * PrivilegeService Unit Tests
 * Tests for getAllPrivileges() and getDefaultPrivileges()
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PrivilegeService Tests")
class PrivilegeServiceTest {

    @Mock
    private PrivilegeRepository privilegeRepository;
    
    @InjectMocks
    private PrivilegeService privilegeService;
    
    private Privilege roleViewPrivilege;
    private Privilege roleCreatePrivilege;
    private Privilege userViewPrivilege;
    
    @BeforeEach
    void setUp() {
        // Setup privileges
        roleViewPrivilege = new Privilege();
        roleViewPrivilege.setId("68dce2b5ab506cfea0d7f503");
        roleViewPrivilege.setPrivilegeName("View Role");
        roleViewPrivilege.setPrivilegeCode("ROLE_VIEW");
        roleViewPrivilege.setDescription("Can view role information");
        roleViewPrivilege.setIsDefault(true);
        
        roleCreatePrivilege = new Privilege();
        roleCreatePrivilege.setId("68dce2b5ab506cfea0d7f504");
        roleCreatePrivilege.setPrivilegeName("Create Role");
        roleCreatePrivilege.setPrivilegeCode("ROLE_CREATE");
        roleCreatePrivilege.setDescription("Can create new roles");
        roleCreatePrivilege.setIsDefault(false);
        
        userViewPrivilege = new Privilege();
        userViewPrivilege.setId("68dce2b5ab506cfea0d7f507");
        userViewPrivilege.setPrivilegeName("View User");
        userViewPrivilege.setPrivilegeCode("USER_VIEW");
        userViewPrivilege.setDescription("Can view user information");
        userViewPrivilege.setIsDefault(true);
    }
    
    @Test
    @DisplayName("Should get all privileges successfully")
    void shouldGetAllPrivilegesSuccessfully() {
        // Given
        List<Privilege> allPrivileges = Arrays.asList(
            roleViewPrivilege, 
            roleCreatePrivilege, 
            userViewPrivilege
        );
        when(privilegeRepository.findAll()).thenReturn(allPrivileges);
        
        // When
        List<PrivilegeDTO> result = privilegeService.getAllPrivileges();
        
        // Then
        assertNotNull(result);
        assertEquals(3, result.size());
        
        // Verify first privilege
        PrivilegeDTO first = result.get(0);
        assertEquals("68dce2b5ab506cfea0d7f503", first.getId());
        assertEquals("View Role", first.getName());
        assertEquals("ROLE_VIEW", first.getCode());
        assertEquals("Can view role information", first.getDescription());
        
        verify(privilegeRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Should return empty list when no privileges exist")
    void shouldReturnEmptyListWhenNoPrivileges() {
        // Given
        when(privilegeRepository.findAll()).thenReturn(List.of());
        
        // When
        List<PrivilegeDTO> result = privilegeService.getAllPrivileges();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(privilegeRepository, times(1)).findAll();
    }
    
    @Test
    @DisplayName("Should get default privileges only")
    void shouldGetDefaultPrivilegesOnly() {
        // Given
        List<Privilege> defaultPrivileges = Arrays.asList(
            roleViewPrivilege,  // isDefault = true
            userViewPrivilege   // isDefault = true
        );
        when(privilegeRepository.findByIsDefault(true)).thenReturn(defaultPrivileges);
        
        // When
        List<PrivilegeDTO> result = privilegeService.getDefaultPrivileges();
        
        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        
        // All results should have isDefault = true (verify via test data)
        assertTrue(result.stream().allMatch(p -> 
            p.getId().equals("68dce2b5ab506cfea0d7f503") || 
            p.getId().equals("68dce2b5ab506cfea0d7f507")
        ));
        
        verify(privilegeRepository, times(1)).findByIsDefault(true);
    }
    
    @Test
    @DisplayName("Should return empty list when no default privileges exist")
    void shouldReturnEmptyListWhenNoDefaultPrivileges() {
        // Given
        when(privilegeRepository.findByIsDefault(true)).thenReturn(List.of());
        
        // When
        List<PrivilegeDTO> result = privilegeService.getDefaultPrivileges();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(privilegeRepository, times(1)).findByIsDefault(true);
    }
    
    @Test
    @DisplayName("Should map privilege to DTO correctly")
    void shouldMapPrivilegeToDTOCorrectly() {
        // Given
        List<Privilege> privileges = List.of(roleCreatePrivilege);
        when(privilegeRepository.findAll()).thenReturn(privileges);
        
        // When
        List<PrivilegeDTO> result = privilegeService.getAllPrivileges();
        
        // Then
        assertNotNull(result);
        assertEquals(1, result.size());
        
        PrivilegeDTO dto = result.get(0);
        assertEquals(roleCreatePrivilege.getId(), dto.getId());
        assertEquals(roleCreatePrivilege.getPrivilegeName(), dto.getName());
        assertEquals(roleCreatePrivilege.getPrivilegeCode(), dto.getCode());
        assertEquals(roleCreatePrivilege.getDescription(), dto.getDescription());
    }
}
