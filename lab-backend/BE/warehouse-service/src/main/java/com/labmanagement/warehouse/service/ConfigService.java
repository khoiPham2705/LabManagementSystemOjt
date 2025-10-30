package com.labmanagement.warehouse.service;

// import com.labmanagement.warehouse.client.IamClient;
import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.dto.ConfigUpdateInputDTO;
import com.labmanagement.warehouse.dto.UserOutputDTO;
import com.labmanagement.warehouse.interfaces.ConfigInterface;
import com.labmanagement.warehouse.model.Config;
import com.labmanagement.warehouse.repository.ConfigRepository;
import com.labmanagement.warehouse.util.ErrorHandler;
import com.labmanagement.warehouse.util.InstrumentValidationException;

// import org.springframework.security.core.context.SecurityContextHolder;
// import org.springframework.security.core.Authentication;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import com.labmanagement.warehouse.util.ConfigValidationException;

import java.util.HashMap;
import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.Optional;

@Service
public class ConfigService implements ConfigInterface{

private static final String NAME_REQUIRED_ERROR = "Config name is required.";
private static final String DESCRIPTION_REQUIRED_ERROR = "Config description is required.";
private static final String VALUE_REQUIRED_ERROR = "Config value is required.";
private static final String NAME_DUPLICATE_ERROR = "Config name's already existed.";
private static final String USER_REQUIRED_ERROR = "Authenticated user ID is required";
private static final String DEFAULT_SORT_BY = "createdAt";
private static final String DEFAULT_SORT_DIRECTION = "desc";



@Autowired
private ConfigRepository configRepository;

// @Autowired
// private IamClient iamClient;



//         private UserOutputDTO fetchUserDetails(String userId) {
//     if (StringUtils.hasText(userId)) {
//         try {
//             return iamClient.getUserById(userId); 
//         } catch (RuntimeException e) {
//             System.err.println("Could not fetch user details for ID: " + userId + ". Error: " + e.getMessage());
//         }
//     }
//     return null;
// }
//     private String getAuthenticatedUser() {
//         Authentication auth = SecurityContextHolder.getContext().getAuthentication();
//         if (auth != null && auth.isAuthenticated()) {
//             return auth.getPrincipal().toString();
//         }
//         return null;
//     }

        private ConfigOutputDTO mapToDTO(Config config) {
    // UserOutputDTO createdByDetails = fetchUserDetails(config.getCreatedBy());
    // UserOutputDTO updatedByDetails = fetchUserDetails(config.getUpdatedBy());
    String createdByDetails = "null";
    String updatedByDetails = "null";
        return ConfigOutputDTO.builder()
                .id(config.getId())
                .configCode(config.getConfigCode())
                .name(config.getName())
                .description(config.getDescription())
                .value(config.getValue())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .createdBy(createdByDetails)
                .updatedBy(updatedByDetails)
                .build();
    }

    private void validateConfigCreation(ConfigInputDTO data, Map<String,String> errors){
   if(!StringUtils.hasText(data.getName())){
errors.put("name", NAME_REQUIRED_ERROR);

   }
   if(!StringUtils.hasText(data.getDescription())){
    errors.put("description", DESCRIPTION_REQUIRED_ERROR);
   }
   if(!StringUtils.hasText(data.getValue())){
    errors.put("value", VALUE_REQUIRED_ERROR);
   }
           String name = data.getName().trim();
           Optional<Config> duplicate = configRepository.findByNameAndIsDeletedFalse(name);
        if(duplicate.isPresent()){
            errors.put("name", NAME_DUPLICATE_ERROR);
        }
    }

    


    private String generateConfigCode() {
        long count = configRepository.count() + 1;
        return String.format("CON-%04d", count);
    }

    // -----------------------------
    // Create new configuration
    // -----------------------------
    @Transactional
    public ConfigOutputDTO createConfig(ConfigInputDTO input) {
      Map<String,String> errors = new HashMap<>();
        
        validateConfigCreation(input, errors);


        // String userId = getAuthenticatedUser();
        // if (!StringUtils.hasText(userId)) {
        //     throw new InstrumentValidationException("Validation failed", Map.of("createdBy", USER_REQUIRED_ERROR));
        // }

        String description = input.getDescription().trim();
        String value = input.getValue().trim();

        if (!errors.isEmpty()) {
        throw new ConfigValidationException("Validation failed", errors);
      }

String userId = "null";
        Config newConfig = Config.builder()
        .name(input.getName())
        .description(description)
        .value(value)
        .isDeleted(false)
        .configCode(generateConfigCode())
        .createdBy(userId)
        .updatedBy(userId)
        .build();
        Config saved = configRepository.save(newConfig);
        return mapToDTO(saved);
    }

    // -----------------------------
    // Get all configurations (Non-deleted only)
    // -----------------------------
    public Page<ConfigOutputDTO> getAllConfigs() {
    return searchAndSortConfigs(null, DEFAULT_SORT_BY, DEFAULT_SORT_DIRECTION, 0, 10);
    }

    public Page<ConfigOutputDTO> searchAndSortConfigs(String searchTerm, String sortBy, String sortDirection, int page, int size) {
    
    // --- 1. Configure Sorting ---
    String sortField = StringUtils.hasText(sortBy) ? sortBy : DEFAULT_SORT_BY;
    Sort.Direction direction = DEFAULT_SORT_DIRECTION.equalsIgnoreCase(sortDirection) ? Sort.Direction.DESC : Sort.Direction.ASC;
    Sort sort = Sort.by(direction, sortField);

    var pageable = org.springframework.data.domain.PageRequest.of(page, size, sort);

    Page<Config> configPage;

    if (StringUtils.hasText(searchTerm)) {
        String searchParam = searchTerm.trim();
        configPage = configRepository.searchActiveConfig(searchParam, pageable);
    } else {
        configPage = configRepository.findByIsDeletedFalse(pageable);
    }

    // --- 3. Convert to DTO and Return ---
    return configPage.map(this::mapToDTO);
}

    // -----------------------------
    // Get one configuration by ID (Non-deleted only)
    // -----------------------------
    public ConfigOutputDTO getConfigById(String id) {
        ErrorHandler.validateObjectId(id);
        // Finds by ID and ensures it is not deleted (Requires findByIdAndIsDeletedFalse in Repository)
        Config config = configRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Configuration not found with ID: " + id));

        return mapToDTO(config);
    }

    // -----------------------------
    // Get one configuration by Code (Non-deleted only)
    // -----------------------------
    public ConfigOutputDTO getConfigByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Configuration code must not be null or empty.");
        }
        // Finds by code and ensures it is not deleted (Requires findByConfigCodeAndIsDeletedFalse in Repository)
        Config config = configRepository.findByConfigCodeAndIsDeletedFalse(code);

        if (config == null) {
            throw new IllegalArgumentException("Configuration not found with Code: " + code);
        }

        return mapToDTO(config);
    }

    // -----------------------------
    // Update configuration by ID (Non-deleted only)
    // -----------------------------
    @Transactional
    public ConfigOutputDTO updateConfig(String id, ConfigUpdateInputDTO input) {
        ErrorHandler.validateObjectId(id);

        // Fetch non-deleted entity to update
        Config existing = configRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Configuration not found with ID: " + id));
        Map<String,String> errors = new HashMap<>();

        String originalName = existing.getName();
        // String userId = getAuthenticatedUser(); 
        // if (!StringUtils.hasText(userId)) {
        //     throw new ConfigValidationException("Validation failed", Map.of("updatedBy", USER_REQUIRED_ERROR));
        // }

        String newName = input.getName();
        String newDescription = input.getDescription();
        String newValue = input.getValue();
            boolean noFieldsProvided =
    (newName == null || newName.trim().isEmpty()) &&
    (newDescription == null || newDescription.trim().isEmpty()) &&
    (newValue == null || newValue.trim().isEmpty());

    if (noFieldsProvided) {
        throw new ConfigValidationException("Validation failed", Map.of("general", "Nothing to update"));
    }


        
if (StringUtils.hasText(newName)) {
    existing.setName(newName.trim());
}

if (StringUtils.hasText(newDescription)) {
    existing.setDescription(newDescription.trim());
}

if (StringUtils.hasText(newValue)) {
    existing.setValue(newValue.trim());
}
 String currentName = existing.getName();
 boolean nameChanged = !Optional.ofNullable(originalName).orElse("").equals(Optional.ofNullable(currentName).orElse(""));
 
 if(nameChanged && !errors.containsKey("name")){
Optional<Config> duplicate = configRepository.findByNameAndIdNotAndIsDeletedFalse(currentName,id);
if(duplicate.isPresent()){
    errors.put("name", NAME_DUPLICATE_ERROR);
}
 }
 if(!errors.isEmpty()){
    throw new ConfigValidationException("Validation failed", errors);
 }
        // existing.setUpdatedBy(userId);
        Config updated = configRepository.save(existing);
        return mapToDTO(updated);
    }


    // -----------------------------
    // Delete configuration by ID (Soft Delete)
    // -----------------------------
    @Transactional
    public boolean deleteConfig(String id) {
        ErrorHandler.validateObjectId(id);

        // Fetch the entity (deleted or non-deleted) by ID
        Config existing = configRepository.findById(id).orElse(null);

        if (existing == null || existing.isDeleted()) { // Check if already deleted or doesn't exist
            return false;
        }

        // Perform Soft Delete
        existing.setDeleted(true); 
        configRepository.save(existing); 

        return true;
    }

    // -----------------------------
    // Get multiple configurations by IDs (Non-deleted only)
    // -----------------------------
    public List<ConfigOutputDTO> getConfigsByIds(List<String> ids) {
        List<String> validIds = ids.stream()
                .filter(ErrorHandler::isValidObjectId)
                .collect(Collectors.toList());
        
        // Finds by list of IDs and ensures they are not deleted (Requires findAllByIdInAndIsDeletedFalse in Repository)
        return configRepository.findAllByIdInAndIsDeletedFalse(validIds)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }


}
