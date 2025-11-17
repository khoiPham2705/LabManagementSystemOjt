package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface ReagentUsageRepository extends MongoRepository<ReagentUsageHistory, String> {
    @Query("{$or: [ {'reagentName': {$regex: ?0, $options: 'i'}}, {'unitOfMeasure': {$regex: ?0, $options: 'i'}}, {'resultCode': {$regex: ?0, $options: 'i'}}, {'orderCode': {$regex: ?0, $options: 'i'}}, {'reagentLot': {$regex: ?0, $options: 'i'}} ]}")
    Page<ReagentUsageHistory> findBySearchTerm(
        String searchTerm, 
        Pageable pageable
    );
Optional<ReagentUsageHistory> findFirstByReagentLotOrderByCreateDateDesc(String reagentLot);
Page<ReagentUsageHistory> findByIsDeletedFalse(Pageable pageable);
Optional<ReagentUsageHistory> findByIdAndIsDeletedFalse(String id);

}