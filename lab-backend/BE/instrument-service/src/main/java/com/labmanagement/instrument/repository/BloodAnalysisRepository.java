package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.BloodAnalysis;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

public interface BloodAnalysisRepository extends MongoRepository<BloodAnalysis, String>{
    
}
