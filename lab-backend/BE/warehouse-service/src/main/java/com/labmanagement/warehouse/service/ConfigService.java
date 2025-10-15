package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.interfaces.ConfigInterface;
import com.labmanagement.warehouse.model.Config;
import com.labmanagement.warehouse.repository.ConfigRepository;
import com.labmanagement.warehouse.util.ErrorHandler;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConfigService implements ConfigInterface{

    // Dependencies using Constructor Injection (best practice)
    private final ConfigRepository configRepository;
    // Removed dependency on SequenceGeneratorService

    public ConfigService(ConfigRepository configRepository) {
        this.configRepository = configRepository;
    }

    /**
     * Generates a new sequential configuration code (CON-0001, CON-0002, etc.)
     * based on the total number of documents in the collection (including soft-deleted ones).
     *
     * WARNING: This method is NON-ATOMIC and HIGHLY SUSCEPTIBLE to race conditions.
     * In a high-concurrency environment, two requests can read the same count and generate
     * a duplicate 'configCode', leading to a database error or data integrity failure.
     * The recommended approach for a robust application is to use a dedicated Atomic Sequence Generator Service.
     *
     * @return The formatted configuration code string (e.g., CON-0001).
     */
    private String generateConfigCode() {
        // Uses the total count (including soft-deleted records) to generate the next number.
        // This ensures the code is unique and gaps are preserved.
        long count = configRepository.count() + 1;
        
        // The code will naturally expand past CON-9999
        return String.format("CON-%04d", count);
    }

    // -----------------------------
    // Create new configuration
    // -----------------------------
    @Transactional
    public ConfigOutputDTO createConfig(ConfigInputDTO input) {
        if (input.getName() == null || input.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Config name cannot be empty.");
        }
        
        // Checks for existing non-deleted config by name (Requires existsByNameAndIsDeletedFalse in Repository)
        if (configRepository.existsByNameAndIsDeletedFalse(input.getName())) { 
            throw new IllegalArgumentException("Configuration with this name already exists");
        }
        
        if (input.getDescription() == null || input.getDescription().trim().isEmpty()) {
            throw new IllegalArgumentException("Config description cannot be empty.");
        }
        if (input.getValue() == null || input.getValue().trim().isEmpty()) {
            throw new IllegalArgumentException("Config value cannot be empty.");
        }

        Config config = new Config();
        config.setName(input.getName());
        config.setDescription(input.getDescription());
        config.setConfigCode(generateConfigCode()); // Non-atomic code generation
        config.setValue(input.getValue());
        config.setDeleted(false); // New configs are not deleted

        Config saved = configRepository.save(config);
        return mapToDTO(saved);
    }

    // -----------------------------
    // Get all configurations (Non-deleted only)
    // -----------------------------
    public List<ConfigOutputDTO> getAllConfigs() {
        // Only finds non-deleted configurations (Requires findAllByIsDeletedFalseOrderByCreatedAtDesc in Repository)
        return configRepository.findAllByIsDeletedFalseOrderByCreatedAtDesc() 
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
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
    public ConfigOutputDTO updateConfig(String id, ConfigInputDTO input) {
        ErrorHandler.validateObjectId(id);

        // Fetch non-deleted entity to update (Requires findByIdAndIsDeletedFalse in Repository)
        Config existing = configRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new IllegalArgumentException("Configuration not found with ID: " + id));

        String newName = input.getName();
        String newDescription = input.getDescription();
        String newValue = input.getValue();

        if (newName == null || newName.trim().isEmpty()) {
            throw new IllegalArgumentException("Config name cannot be empty.");
        }
        if (newDescription == null || newDescription.trim().isEmpty()) {
            throw new IllegalArgumentException("Config description cannot be empty.");
        }
        if (newValue == null || newValue.trim().isEmpty()) {
            throw new IllegalArgumentException("Config value cannot be empty.");
        }

        if (!newName.equals(existing.getName())) {
            // Checks for name conflicts with other non-deleted configs
            if (configRepository.existsByNameAndIsDeletedFalseAndIdNot(newName, id)) {
                throw new IllegalArgumentException("Configuration with this name already exists");
            }
            existing.setName(newName);
        }

        existing.setDescription(newDescription);
        existing.setValue(newValue);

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

    // -----------------------------
    // Mapper
    // -----------------------------
    private ConfigOutputDTO mapToDTO(Config config) {
        return ConfigOutputDTO.builder()
                .id(config.getId())
                .configCode(config.getConfigCode())
                .name(config.getName())
                .description(config.getDescription())
                .value(config.getValue())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                // isDeleted field is intentionally omitted from the DTO
                .build();
    }
}
