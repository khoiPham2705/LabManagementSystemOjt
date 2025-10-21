package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.Instrument;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional; 

public interface InstrumentRepository extends MongoRepository<Instrument, String> {

    Optional<Instrument> findByNameAndDeletedIsFalse(String name);

    Optional<Instrument> findByNameAndIdNotAndDeletedIsFalse(String name, String id);

    Optional<Instrument> findByIdAndDeletedIsFalse(String id);

    Optional<Instrument> findByInstrumentCodeAndDeletedIsFalse(String instrumentCode);

    List<Instrument> findAllByDeletedIsFalseOrderByCreatedAtDesc();
}
