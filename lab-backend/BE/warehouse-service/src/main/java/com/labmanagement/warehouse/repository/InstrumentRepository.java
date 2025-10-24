package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.Instrument;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;
import java.util.Optional; 

public interface InstrumentRepository extends MongoRepository<Instrument, String> {

    Optional<Instrument> findByNameAndIsDeletedFalse(String name);

    Optional<Instrument> findByNameAndIdNotAndIsDeletedFalse(String name, String id);

    Optional<Instrument> findByIdAndIsDeletedFalse(String id);

    Optional<Instrument> findByInstrumentCodeAndIsDeletedFalse(String instrumentCode);

    List<Instrument> findAllByIsDeletedFalseOrderByCreatedAtDesc();
}
