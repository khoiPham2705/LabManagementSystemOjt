package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.CatalogNumber;


import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CatalogNumberRepository extends MongoRepository<CatalogNumber, String>{
    List<CatalogNumber> findAll();
}
