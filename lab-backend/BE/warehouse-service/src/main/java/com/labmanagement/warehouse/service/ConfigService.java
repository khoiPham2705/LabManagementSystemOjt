package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.dto.ConfigInputDTO;
import com.labmanagement.warehouse.dto.ConfigOutputDTO;
import com.labmanagement.warehouse.interfaces.ConfigInterface;
import com.labmanagement.warehouse.model.Config;
import com.labmanagement.warehouse.repository.ConfigRepository;
import com.labmanagement.warehouse.util.ErrorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConfigService implements ConfigInterface{

    @Autowired
    private ConfigRepository configRepository;

    /**
     * Generates a new sequential configuration code (CON-0001, CON-0002, etc.)
     * based on the current number of documents in the collection.
     * NOTE: This method is non-atomic and susceptible to race conditions.
     * @return The formatted configuration code string.
     */
    private String generateConfigCode() {
        // Calculate the next code index based on current count
        long count = configRepository.count() + 1;
        return String.format("CON-%04d", count);
    }

    // -----------------------------
    // Create new configuration
    // -----------------------------
    public ConfigOutputDTO createConfig(ConfigInputDTO input) {
        if (configRepository.existsByName(input.getName())) {
            throw new IllegalArgumentException("Configuration with this name already exists");
        }

        // FIX: Reverted to using constructor and setters to avoid the undefined builder() method error
        Config config = new Config();
        config.setName(input.getName());
        config.setDescription(input.getDescription());
        config.setConfigCode(generateConfigCode()); // Set the new sequential code
        config.setValue(input.getValue()); 
        Config saved = configRepository.save(config);
        return mapToDTO(saved);
    }

    // -----------------------------
    // Get all configurations
    // -----------------------------
    public List<ConfigOutputDTO> getAllConfigs() {
        // Using findAllByOrderByCreatedAtDesc to ensure consistent ordering,
        // although standard findAll() is often sufficient here.
        return configRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // -----------------------------
    // Get one configuration by ID
    // -----------------------------
    public ConfigOutputDTO getConfigById(String id) {
        ErrorHandler.validateObjectId(id);
        Config config = configRepository.findById(id).orElse(null);
        return config != null ? mapToDTO(config) : null;
    }

    // -----------------------------
    // Get one configuration by Code
    // -----------------------------
    public ConfigOutputDTO getConfigByCode(String code) {
        if (code == null || code.trim().isEmpty()) {
            throw new IllegalArgumentException("Configuration code must not be null or empty.");
        }
        Config config = configRepository.findByConfigCode(code);
        return config != null ? mapToDTO(config) : null;
    }
    
    // -----------------------------
    // Update configuration by ID
    // -----------------------------
    public ConfigOutputDTO updateConfig(String id, ConfigInputDTO input) {
        ErrorHandler.validateObjectId(id);
        Config existing = configRepository.findById(id).orElse(null);
        if (existing == null) return null;

        if (input.getName() != null && !input.getName().equals(existing.getName())) {
            if (configRepository.existsByNameAndIdNot(input.getName(), id)) {
                throw new IllegalArgumentException("Configuration with this name already exists");
            }
            existing.setName(input.getName());
        }

        if (input.getDescription() != null)
            existing.setDescription(input.getDescription());

        if (input.getValue() != null) {
            existing.setValue(input.getValue());
        }
        Config updated = configRepository.save(existing);
        return mapToDTO(updated);
    }

    // -----------------------------
    // Delete configuration by ID
    // -----------------------------
    public boolean deleteConfig(String id) {
        ErrorHandler.validateObjectId(id);
        if (!configRepository.existsById(id)) return false;

        // 1. Delete the configuration
        configRepository.deleteById(id);

        // 2. Renumber configuration codes (NON-ATOMIC, INHERENTLY SLOW OPERATION)
        List<Config> configs = configRepository.findAllByOrderByCreatedAtDesc();
        int index = 1;
        for (Config config : configs) {
            config.setConfigCode(String.format("CON-%04d", index++));
            configRepository.save(config);
        }

        return true;
    }

    // -----------------------------
    // Get multiple configurations by IDs
    // -----------------------------
    public List<ConfigOutputDTO> getConfigsByIds(List<String> ids) {
        List<String> validIds = ids.stream()
                .filter(ErrorHandler::isValidObjectId)
                .collect(Collectors.toList());
        return configRepository.findAllById(validIds)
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
                .build();
    }
}
