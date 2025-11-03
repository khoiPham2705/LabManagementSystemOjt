package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.LotNumber;


import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LotNumberRepository extends MongoRepository <LotNumber, String> {
    List<LotNumber> findAll();
}
