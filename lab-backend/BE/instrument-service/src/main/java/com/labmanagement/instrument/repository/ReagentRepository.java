package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.Reagent;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.Query;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReagentRepository extends MongoRepository<Reagent, String> {

    // Count only non-deleted reagents (used for generating the next sequential code)
    long countByIsDeletedFalse();

    // Find reagent by name and lot number, ensuring it's not soft-deleted
    Optional<Reagent> findByNameAndLotNumberAndIsDeletedFalse(String name, String lotNumber);

    // Same as above but excludes the current reagent by ID for update checks, ensuring it's not soft-deleted
    Optional<Reagent> findByNameAndLotNumberAndIdNotAndIsDeletedFalse(String name, String lotNumber, String id);

    // Find by reagent code, ensuring it's not soft-deleted
    Optional<Reagent> findByReagentCodeAndIsDeletedFalse(String reagentCode);
    
    // Find by ID, specifically checking the deleted status
    Optional<Reagent> findByIdAndIsDeletedFalse(String id);

    // Get all non-deleted reagents sorted by createdAt descending
    List<Reagent> findByIsDeletedFalseOrderByCreatedAtDesc();

        @Query("{ 'isDeleted': false, '$or': [ " +
           "{ 'name': { $regex: ?0, $options: 'i' } }, " +
           "{ 'reagentCode': { $regex: ?0, $options: 'i' } }, " +
           "{ 'catalogNumber': { $regex: ?0, $options: 'i' } }, " +
           "{ 'lotNumber': { $regex: ?0, $options: 'i' } }, " +
           "{ 'manufacturer': { $regex: ?0, $options: 'i' } } ] }")

    Page<Reagent> searchActiveReagents(String searchTerm, Pageable pageable);

    Page<Reagent> findByIsDeletedFalse(Pageable pageable);
    
    // Finding multiple non-deleted reagents by IDs
    List<Reagent> findAllByIdInAndIsDeletedFalse(List<String> ids);
}
