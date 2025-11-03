package com.labmanagement.instrument.repository;

import com.labmanagement.instrument.model.Manufacturer;


import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ManufacturerRepository extends MongoRepository <Manufacturer, String>{
    
 List<Manufacturer> findAll();

}
