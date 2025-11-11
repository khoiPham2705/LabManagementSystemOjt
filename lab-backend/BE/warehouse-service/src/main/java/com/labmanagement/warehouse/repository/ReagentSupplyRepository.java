package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.ReagentSupplyHistory;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

public interface ReagentSupplyRepository extends MongoRepository<ReagentSupplyHistory, String> {

    @Query("{$or: [ {'name': {$regex: ?0, $options: 'i'}}, {'vendorName': {$regex: ?0, $options: 'i'}}, {'unit': {$regex: ?0, $options: 'i'}} ]}")
    Page<ReagentSupplyHistory> findBySearchTerm(
        String searchTerm, 
        Pageable pageable
    );

    Optional<ReagentSupplyHistory> findFirstByLotNumberOrderByReceiptDateDesc(String lotNumber);

    Optional<ReagentSupplyHistory> findByUnitOfMeasureId(String unit);

    Optional<ReagentSupplyHistory> findByPurchaseOrderNumberId(String po);
}
