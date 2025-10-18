package com.labmanagement.warehouse.repository;

import com.labmanagement.warehouse.model.ReagentSupplyHistory;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;

@Repository

public interface ReagentSupplyRepository extends MongoRepository<ReagentSupplyHistory, String> {


    List<ReagentSupplyHistory> findByReagentIdAndVendorNameAndReceiptDateBetween(
        String ReagentId,
        String vendorName,
        Date startDate,
        Date endDate
    );

}
