package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.ReagentSupplyHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository

public interface ReagentSupplyRepository extends MongoRepository<ReagentSupplyHistory, String> {

    Optional<ReagentSupplyHistory> findByPurchaseOrderNumber(String po);

    List<ReagentSupplyHistory> findByNameContainingIgnoreCaseAndVendorNameContainingIgnoreCaseAndUnitOfMeasureContainingIgnoreCaseAndReceiptDateBetween(
        String reagentName,
        String vendorName,
        String unitOfMeasure,
        Date startDate,
        Date endDate
    );

}
