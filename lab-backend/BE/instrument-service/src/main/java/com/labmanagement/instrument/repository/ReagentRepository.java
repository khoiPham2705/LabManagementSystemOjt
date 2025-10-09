package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.Reagent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ReagentRepository extends MongoRepository<Reagent, String> {

    //Find reagent by name and lot number (used to detect duplicates)
    Optional<Reagent> findByNameAndLotNumber(String name, String lotNumber);

    //Same as above but excludes the current reagent by ID (for update checks)
    Optional<Reagent> findByNameAndLotNumberAndIdNot(String name, String lotNumber, String id);
}
