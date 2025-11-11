package com.labmanagement.warehouse.repository;
import com.labmanagement.warehouse.model.*;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PurchaseOrderRepository extends MongoRepository<PurchaseOrder, String>{
    List<PurchaseOrder> findAll();
}
