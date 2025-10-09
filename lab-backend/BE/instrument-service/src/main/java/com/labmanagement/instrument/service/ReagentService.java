package com.labmanagement.instrument.service;

import com.labmanagement.instrument.model.Reagent;
import com.labmanagement.instrument.repository.ReagentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;

import java.util.List;
import java.util.Optional;

@Service
public class ReagentService {

    @Autowired
    private ReagentRepository reagentRepository;

    /**
     * Create new reagent
     */
    public Reagent createReagent(Reagent data) {
        // Check duplicate (same name + lotNumber)
        Optional<Reagent> duplicate = reagentRepository.findByNameAndLotNumber(data.getName(), data.getLotNumber());
        if (duplicate.isPresent()) {
            throw new DuplicateKeyException("A reagent with the same name and lot number already exists");
        }
        return reagentRepository.save(data);
    }

    /**
     * Get all reagents
     */
    public List<Reagent> getAllReagents() {
        return reagentRepository.findAll();
    }

    /**
     * Get one reagent by ID
     */
    public Reagent getReagentById(String id) {
        return reagentRepository.findById(id).orElse(null);
    }

    /**
     * Update reagent by ID
     */
    public Reagent updateReagent(String id, Reagent data) {
        Optional<Reagent> optionalReagent = reagentRepository.findById(id);
        if (optionalReagent.isEmpty()) return null;

        Reagent reagent = optionalReagent.get();
        boolean isNameChanged = data.getName() != null && !data.getName().equals(reagent.getName());
        boolean isLotChanged = data.getLotNumber() != null && !data.getLotNumber().equals(reagent.getLotNumber());

        if (isNameChanged || isLotChanged) {
            Optional<Reagent> duplicate = reagentRepository.findByNameAndLotNumberAndIdNot(
                    data.getName() != null ? data.getName() : reagent.getName(),
                    data.getLotNumber() != null ? data.getLotNumber() : reagent.getLotNumber(),
                    id
            );
            if (duplicate.isPresent()) {
                throw new DuplicateKeyException("A reagent with the same name and lot number already exists");
            }
        }

        // Update allowed fields
        reagent.setName(data.getName() != null ? data.getName() : reagent.getName());
        reagent.setDescription(data.getDescription() != null ? data.getDescription() : reagent.getDescription());
        reagent.setCatalogNumber(data.getCatalogNumber() != null ? data.getCatalogNumber() : reagent.getCatalogNumber());
        reagent.setManufacturer(data.getManufacturer() != null ? data.getManufacturer() : reagent.getManufacturer());
        reagent.setLotNumber(data.getLotNumber() != null ? data.getLotNumber() : reagent.getLotNumber());
        reagent.setExpirationDate(data.getExpirationDate() != null ? data.getExpirationDate() : reagent.getExpirationDate());

        return reagentRepository.save(reagent);
    }

    /**
     * Delete reagent by ID
     */
    public boolean deleteReagent(String id) {
        if (!reagentRepository.existsById(id)) return false;
        reagentRepository.deleteById(id);
        return true;
    }

    /**
     * Get multiple reagents by IDs
     */
    public List<Reagent> getReagentsByIds(List<String> ids) {
        return reagentRepository.findAllById(ids);
    }
}
