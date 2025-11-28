package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.FlaggingRule;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface FlaggingRuleRepository extends MongoRepository<FlaggingRule, String> {

    
    Optional<FlaggingRule> findByTestTypeAndActiveTrue(String testType);
    
    Optional<FlaggingRule> findByTestCatalogueIdAndGenderAndActiveTrue(String testCatalogueId, String gender);
   
    List<FlaggingRule> findAllByActiveTrue();

    Optional<FlaggingRule> findByTestCatalogueIdAndGenderIsNullAndActiveTrue(String testCatalogueId);
}