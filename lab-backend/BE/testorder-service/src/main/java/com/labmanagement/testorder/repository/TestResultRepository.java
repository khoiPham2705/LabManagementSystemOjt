package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.TestResult;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;


@Repository
public interface TestResultRepository extends MongoRepository<TestResult, String> {

    List<TestResult> findByOrderCodeAndIsDeletedFalse(String orderCode);

    
    Optional<TestResult> findTopByOrderByResultCodeDesc(); 

    Optional<TestResult> findByOrderCodeAndTestTypeAndIsDeletedFalse(String orderCode, String testType);

    long count();

    long countByFlagNot(String flag);
}
    

