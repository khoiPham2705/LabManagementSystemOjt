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

    // -----------------------------
    // Create new configuration
    // -----------------------------
    public ConfigOutputDTO createConfig(ConfigInputDTO input) {
        if (configRepository.existsByName(input.getName())) {
            throw new IllegalArgumentException("Configuration with this name already exists");
        }

        Config config = new Config();
        config.setName(input.getName());
        config.setDescription(input.getDescription());

        Config saved = configRepository.save(config);
        return mapToDTO(saved);
    }

    // -----------------------------
    // Get all configurations
    // -----------------------------
    public List<ConfigOutputDTO> getAllConfigs() {
        return configRepository.findAll()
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

        Config updated = configRepository.save(existing);
        return mapToDTO(updated);
    }

    // -----------------------------
    // Delete configuration by ID
    // -----------------------------
    public boolean deleteConfig(String id) {
        ErrorHandler.validateObjectId(id);
        if (!configRepository.existsById(id)) return false;
        configRepository.deleteById(id);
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
                .name(config.getName())
                .description(config.getDescription())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
    }
}
