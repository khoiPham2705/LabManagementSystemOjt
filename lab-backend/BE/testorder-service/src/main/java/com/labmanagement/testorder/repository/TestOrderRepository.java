package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.TestOrder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import java.util.Date;

@Repository
public interface TestOrderRepository extends MongoRepository<TestOrder, String> {

    Optional<TestOrder> findTopByOrderByOrderCodeDesc();
    
    Page<TestOrder> findByIsDeletedFalse(Pageable pageable);
    
    Optional<TestOrder> findByIdAndIsDeletedFalse(String id);
    
    Optional<TestOrder> findByOrderCodeAndIsDeletedFalse(String orderCode);

    List<TestOrder> findByPatientCodeAndIsDeletedFalse(String patientCode);

    boolean existsByOrderCodeAndIsDeletedFalse(String orderCode);

    List<TestOrder> findTop10ByIsDeletedFalseOrderByCreatedAtDesc();

    boolean existsByMedicalRecordCodeAndStatusInAndIsDeletedFalse(String medicalRecordCode, List<String> statuses);

    long countByStatusAndIsDeletedFalse(String status);

    
    long countByIsDeletedFalse();


    long countByCreatedAtBetweenAndIsDeletedFalse(Date start, Date end);
}