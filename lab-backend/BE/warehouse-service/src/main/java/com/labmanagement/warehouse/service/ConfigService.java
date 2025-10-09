package com.labmanagement.warehouse.service;

import com.labmanagement.warehouse.model.Config;
import com.labmanagement.warehouse.repository.ConfigRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ConfigService {

    @Autowired
    private ConfigRepository configRepository;

    // -----------------------------
    // Create new configuration
    // -----------------------------
    public Config createConfig(Config data) throws Exception {
        if (configRepository.existsByName(data.getName())) {
            throw new Exception("A configuration with the same name already exists");
        }
        return configRepository.save(data);
    }

    // -----------------------------
    // Get all configurations
    // -----------------------------
    public List<Config> getAllConfigs() {
        return configRepository.findAll();
    }

    // -----------------------------
    // Get one configuration by ID
    // -----------------------------
    public Config getConfigById(String id) {
        return configRepository.findById(id).orElse(null);
    }

    // -----------------------------
    // Update configuration by ID
    // -----------------------------
    public Config updateConfig(String id, Config data) throws Exception {
        Config existing = configRepository.findById(id).orElse(null);
        if (existing == null) return null;

        if (data.getName() != null && !data.getName().equals(existing.getName())) {
            if (configRepository.existsByNameAndIdNot(data.getName(), id)) {
                throw new Exception("A configuration with the same name already exists");
            }
        }

        existing.setName(data.getName());
        existing.setDescription(data.getDescription());
        return configRepository.save(existing);
    }

    // -----------------------------
    // Delete configuration by ID
    // -----------------------------
    public boolean deleteConfig(String id) {
        if (!configRepository.existsById(id)) return false;
        configRepository.deleteById(id);
        return true;
    }

    // -----------------------------
    // Get multiple configurations by IDs
    // -----------------------------
    public List<Config> getConfigsByIds(List<String> ids) {
        List<String> validIds = ids.stream()
                .filter(ObjectId::isValid)
                .collect(Collectors.toList());
        return configRepository.findAllById(validIds);
    }
}
