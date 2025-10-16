package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.Instrument;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

public interface InstrumentRepository extends MongoRepository<Instrument, String> {

    // Find by name
    Instrument findByName(String name);

    // Find by name excluding a specific ID (for update duplicates check)
    Instrument findByNameAndIdNot(String name, String id);

    // Get all instruments sorted by createdAt descending
    List<Instrument> findAllByOrderByCreatedAtDesc();
    Instrument findByInstrumentCode(String instrumentCode);
}
