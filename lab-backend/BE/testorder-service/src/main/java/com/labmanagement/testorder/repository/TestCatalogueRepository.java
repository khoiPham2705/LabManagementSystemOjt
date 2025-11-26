package com.labmanagement.testorder.repository;

import com.labmanagement.testorder.model.TestCatalogue;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TestCatalogueRepository extends MongoRepository<TestCatalogue, String> {

    
    List<TestCatalogue> findAllByActiveTrue();

    
    Optional<TestCatalogue> findByTestCodeAndActiveTrue(String testCode);
    
    
    Optional<TestCatalogue> findByFullNameAndActiveTrue(String fullName); 

  
    Optional<TestCatalogue> findTopByOrderByTestCodeDesc();

    Optional<TestCatalogue> findByAbbreviationAndActiveTrue(String abbreviation);

}