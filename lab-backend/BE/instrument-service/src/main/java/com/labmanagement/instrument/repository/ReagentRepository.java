package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.Reagent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReagentRepository extends MongoRepository<Reagent, String> {

    //Find reagent by name and lot number (used to detect duplicates)
    Optional<Reagent> findByNameAndLotNumber(String name, String lotNumber);

    //Same as above but excludes the current reagent by ID (for update checks)
    Optional<Reagent> findByNameAndLotNumberAndIdNot(String name, String lotNumber, String id);

     Optional<Reagent> findByReagentCode(String reagentCode);

    // Get all reagents sorted by createdAt descending (used for re-sequencing codes)
    List<Reagent> findAllByOrderByCreatedAtDesc();
}
