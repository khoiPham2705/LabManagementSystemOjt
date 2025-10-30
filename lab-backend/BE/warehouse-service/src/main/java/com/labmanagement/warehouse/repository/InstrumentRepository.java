package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.Instrument;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional; 

public interface InstrumentRepository extends MongoRepository<Instrument, String> {

    Optional<Instrument> findByNameAndIsDeletedFalse(String name);

    Optional<Instrument> findByNameAndIdNotAndIsDeletedFalse(String name, String id);

    Optional<Instrument> findByIdAndIsDeletedFalse(String id);

    Optional<Instrument> findByInstrumentCodeAndIsDeletedFalse(String instrumentCode);

    List<Instrument> findAllByIsDeletedFalseOrderByCreatedAtDesc();
    
    @Query("{ 'isDeleted': false, '$or': [ { 'name': { $regex: ?0, $options: 'i' } }, { 'instrumentCode': { $regex: ?0, $options: 'i' } } ] }")
    Page<Instrument> searchActiveInstruments(String searchTerm, Pageable pageable);

    Page<Instrument> findByIsDeletedFalse(Pageable pageable);
}
